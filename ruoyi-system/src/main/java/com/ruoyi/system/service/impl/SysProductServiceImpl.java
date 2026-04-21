package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.PinyinUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysBrand;
import com.ruoyi.system.domain.SysCategory;
import com.ruoyi.system.domain.SysProduct;
import com.ruoyi.system.domain.SysUnit;
import com.ruoyi.system.mapper.SysBrandMapper;
import com.ruoyi.system.mapper.SysCategoryMapper;
import com.ruoyi.system.mapper.SysProductMapper;
import com.ruoyi.system.mapper.SysUnitMapper;
import com.ruoyi.system.service.ISysProductService;

/**
 * 商品业务实现
 */
@Service
public class SysProductServiceImpl implements ISysProductService
{
    /** 商品名称：汉字/英文/数字/可打印字符，长度 1-16 */
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\s\\S]{1,16}$");

    /** 价格：0 < value <= 99999999，最多 2 位小数 */
    private static final BigDecimal PRICE_MAX = new BigDecimal("99999999");

    @Autowired
    private SysProductMapper productMapper;

    @Autowired
    private SysCategoryMapper categoryMapper;

    @Autowired
    private SysBrandMapper brandMapper;

    @Autowired
    private SysUnitMapper unitMapper;

    @Override
    public List<SysProduct> selectProductList(SysProduct product) {
        return productMapper.selectProductList(product);
    }

    @Override
    public SysProduct selectProductById(Long productId) {
        return productMapper.selectProductById(productId);
    }

    @Override
    public int insertProduct(SysProduct product) {
        validateFields(product, null);
        SysCategory category = requireCategory(product.getCategoryId());
        SysBrand brand = requireBrand(product.getBrandId());
        requireUnit(product.getUnitId());

        Integer maxSeq = productMapper.selectMaxSeqNum();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        product.setSeqNum(nextSeq);
        product.setProductNo(buildProductNo(category.getCategoryName(), brand.getBrandName(), nextSeq));
        if (StringUtils.isEmpty(product.getStatus())) {
            product.setStatus("0");
        }
        product.setCreateBy(SecurityUtils.getUsername());
        return productMapper.insertProduct(product);
    }

    @Override
    public int updateProduct(SysProduct product) {
        SysProduct db = productMapper.selectProductById(product.getProductId());
        if (db == null) {
            throw new ServiceException("商品不存在");
        }
        validateFields(product, product.getProductId());
        SysCategory category = requireCategory(product.getCategoryId());
        SysBrand brand = requireBrand(product.getBrandId());
        requireUnit(product.getUnitId());

        product.setSeqNum(null); // seq_num 保持不变
        product.setProductNo(buildProductNo(category.getCategoryName(), brand.getBrandName(), db.getSeqNum()));
        product.setStatus(null); // 状态由 changeStatus 独立修改
        product.setUpdateBy(SecurityUtils.getUsername());
        return productMapper.updateProduct(product);
    }

    @Override
    public int changeStatus(SysProduct product) {
        SysProduct db = productMapper.selectProductById(product.getProductId());
        if (db == null) {
            throw new ServiceException("商品不存在");
        }
        if ("1".equals(product.getStatus())) {
            if (hasStock(db.getProductId())) {
                throw new ServiceException("商品存在实际库存数量，无法禁用。");
            }
            if (hasInFlightDocument(db.getProductId())) {
                throw new ServiceException("商品关联单据流转中，无法禁用。");
            }
        }
        product.setUpdateBy(SecurityUtils.getUsername());
        SysProduct toUpdate = new SysProduct();
        toUpdate.setProductId(product.getProductId());
        toUpdate.setStatus(product.getStatus());
        toUpdate.setUpdateBy(SecurityUtils.getUsername());
        return productMapper.updateProduct(toUpdate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importProduct(List<SysProduct> productList) {
        if (productList == null || productList.isEmpty()) {
            throw new ServiceException("导入数据不能为空。");
        }
        List<String> errors = new ArrayList<>();
        List<SysProduct> resolved = new ArrayList<>();

        for (int i = 0; i < productList.size(); i++) {
            SysProduct row = productList.get(i);
            int rowNum = i + 2; // 第1行是表头，数据从第2行开始
            List<String> rowErrors = new ArrayList<>();

            // 名称
            if (StringUtils.isBlank(row.getProductName())) {
                rowErrors.add("商品名称必填");
            } else if (!NAME_PATTERN.matcher(row.getProductName()).matches()) {
                rowErrors.add("商品名称输入有误");
            } else if (productMapper.selectProductByName(row.getProductName()) != null) {
                rowErrors.add("商品名称已存在");
            }

            // 分类
            SysCategory category = null;
            if (StringUtils.isBlank(row.getCategoryName())) {
                rowErrors.add("商品分类必填");
            } else {
                category = categoryMapper.selectCategoryByName(row.getCategoryName());
                if (category == null) {
                    rowErrors.add("商品分类不存在");
                } else if (!"0".equals(category.getStatus())) {
                    rowErrors.add("商品分类未启用");
                }
            }

            // 品牌
            SysBrand brand = null;
            if (StringUtils.isBlank(row.getBrandName())) {
                rowErrors.add("商品品牌必填");
            } else {
                brand = brandMapper.selectBrandByName(row.getBrandName());
                if (brand == null) {
                    rowErrors.add("商品品牌不存在");
                } else if (!"0".equals(brand.getStatus())) {
                    rowErrors.add("商品品牌未启用");
                }
            }

            // 单位
            SysUnit unit = null;
            if (StringUtils.isBlank(row.getUnitName())) {
                rowErrors.add("商品单位必填");
            } else {
                unit = unitMapper.selectUnitByName(row.getUnitName());
                if (unit == null) {
                    rowErrors.add("商品单位不存在");
                } else if (!"0".equals(unit.getStatus())) {
                    rowErrors.add("商品单位未启用");
                }
            }

            // 价格
            if (row.getPurchasePrice() == null) {
                rowErrors.add("建议采购价（元）必填");
            } else if (!isValidPrice(row.getPurchasePrice())) {
                rowErrors.add("建议采购价（元）输入有误");
            }
            if (row.getSalePrice() == null) {
                rowErrors.add("建议销售价（元）必填");
            } else if (!isValidPrice(row.getSalePrice())) {
                rowErrors.add("建议销售价（元）输入有误");
            }

            if (!rowErrors.isEmpty()) {
                errors.add("第" + rowNum + "行：" + String.join("；", rowErrors));
            } else {
                row.setCategoryId(category.getCategoryId());
                row.setBrandId(brand.getBrandId());
                row.setUnitId(unit.getUnitId());
                resolved.add(row);
            }
        }

        if (!errors.isEmpty()) {
            throw new ServiceException("<br/>" + String.join("<br/>", errors));
        }

        String operator = SecurityUtils.getUsername();
        Integer maxSeq = productMapper.selectMaxSeqNum();
        int next = (maxSeq == null ? 0 : maxSeq);
        for (SysProduct row : resolved) {
            next++;
            row.setSeqNum(next);
            SysCategory cat = categoryMapper.selectCategoryById(row.getCategoryId());
            SysBrand br = brandMapper.selectBrandById(row.getBrandId());
            row.setProductNo(buildProductNo(cat.getCategoryName(), br.getBrandName(), next));
            row.setStatus("0");
            row.setCreateBy(operator);
            productMapper.insertProduct(row);
        }
        return resolved.size();
    }

    // ---------- 校验辅助 ----------

    private void validateFields(SysProduct product, Long excludeId) {
        // 商品名称
        if (StringUtils.isBlank(product.getProductName())) {
            throw new ServiceException("商品名称必填，请重新输入。");
        }
        if (!NAME_PATTERN.matcher(product.getProductName()).matches()) {
            throw new ServiceException("商品名称输入有误，请重新输入。");
        }
        SysProduct existed = productMapper.selectProductByName(product.getProductName());
        if (existed != null && (excludeId == null || !existed.getProductId().equals(excludeId))) {
            throw new ServiceException("商品名称已存在，请重新输入。");
        }
        // 分类/品牌/单位
        if (product.getCategoryId() == null) {
            throw new ServiceException("商品分类必填，请重新输入。");
        }
        if (product.getBrandId() == null) {
            throw new ServiceException("商品品牌必填，请重新输入。");
        }
        if (product.getUnitId() == null) {
            throw new ServiceException("商品单位必填，请重新输入。");
        }
        // 价格
        if (product.getPurchasePrice() == null) {
            throw new ServiceException("建议采购价（元）必填，请重新输入。");
        }
        if (!isValidPrice(product.getPurchasePrice())) {
            throw new ServiceException("建议采购价（元）输入有误，请重新输入。");
        }
        if (product.getSalePrice() == null) {
            throw new ServiceException("建议销售价（元）必填，请重新输入。");
        }
        if (!isValidPrice(product.getSalePrice())) {
            throw new ServiceException("建议销售价（元）输入有误，请重新输入。");
        }
    }

    private boolean isValidPrice(BigDecimal price) {
        if (price == null) return false;
        if (price.signum() <= 0) return false;
        if (price.compareTo(PRICE_MAX) > 0) return false;
        return price.scale() <= 2;
    }

    private SysCategory requireCategory(Long id) {
        SysCategory c = categoryMapper.selectCategoryById(id);
        if (c == null) {
            throw new ServiceException("商品分类不存在。");
        }
        if (!"0".equals(c.getStatus())) {
            throw new ServiceException("商品分类未启用，请重新选择。");
        }
        return c;
    }

    private SysBrand requireBrand(Long id) {
        SysBrand b = brandMapper.selectBrandById(id);
        if (b == null) {
            throw new ServiceException("商品品牌不存在。");
        }
        if (!"0".equals(b.getStatus())) {
            throw new ServiceException("商品品牌未启用，请重新选择。");
        }
        return b;
    }

    private SysUnit requireUnit(Long id) {
        SysUnit u = unitMapper.selectUnitById(id);
        if (u == null) {
            throw new ServiceException("商品单位不存在。");
        }
        if (!"0".equals(u.getStatus())) {
            throw new ServiceException("商品单位未启用，请重新选择。");
        }
        return u;
    }

    private String buildProductNo(String categoryName, String brandName, int seqNum) {
        String categoryCode = PinyinUtils.firstLetters(categoryName, 2);
        String brandCode = PinyinUtils.firstLetters(brandName, 2);
        return "SP" + categoryCode + brandCode + String.format("%04d", seqNum);
    }

    // ---------- 禁用前置校验占位 ----------

    // TODO: 待 sys_stock 表落地后实现：SELECT COALESCE(SUM(qty),0) > 0 FROM sys_stock WHERE product_id = ?
    private boolean hasStock(Long productId) {
        return false;
    }

    // TODO: 待采购入库/采购退货/库存调拨/销售出库/销售退货表落地后实现：
    //       OR 聚合 SELECT COUNT(*) FROM 各单据表 WHERE product_id = ? AND status != '审核通过'
    private boolean hasInFlightDocument(Long productId) {
        return false;
    }
}
