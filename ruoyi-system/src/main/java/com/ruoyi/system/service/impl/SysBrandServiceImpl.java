package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysBrand;
import com.ruoyi.system.mapper.SysBrandMapper;
import com.ruoyi.system.service.ISysBrandService;

/**
 * 商品品牌业务实现
 */
@Service
public class SysBrandServiceImpl implements ISysBrandService
{
    /** 仅允许汉字、英文字母；长度 2-16 */
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5A-Za-z]{2,16}$");

    @Autowired
    private SysBrandMapper brandMapper;

    @Override
    public List<SysBrand> selectBrandList(SysBrand brand) {
        return brandMapper.selectBrandList(brand);
    }

    @Override
    public SysBrand selectBrandById(Long brandId) {
        return brandMapper.selectBrandById(brandId);
    }

    @Override
    public int insertBrand(SysBrand brand) {
        validateName(brand.getBrandName(), null);
        if (StringUtils.isEmpty(brand.getStatus())) {
            brand.setStatus("0");
        }
        brand.setCreateBy(SecurityUtils.getUsername());
        return brandMapper.insertBrand(brand);
    }

    @Override
    public int updateBrand(SysBrand brand) {
        validateName(brand.getBrandName(), brand.getBrandId());
        brand.setUpdateBy(SecurityUtils.getUsername());
        // 状态由 changeStatus 接口独立修改，这里不允许一起改
        brand.setStatus(null);
        return brandMapper.updateBrand(brand);
    }

    @Override
    public int changeStatus(SysBrand brand) {
        SysBrand db = brandMapper.selectBrandById(brand.getBrandId());
        if (db == null) {
            throw new ServiceException("商品品牌不存在");
        }
        brand.setUpdateBy(SecurityUtils.getUsername());
        return brandMapper.updateBrand(brand);
    }

    private void validateName(String name, Long excludeId) {
        if (StringUtils.isBlank(name)) {
            throw new ServiceException("商品品牌名称必填，请重新输入。");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new ServiceException("商品品牌名称输入有误，请重新输入。");
        }
        SysBrand existed = brandMapper.selectBrandByName(name);
        if (existed != null && (excludeId == null || !existed.getBrandId().equals(excludeId))) {
            throw new ServiceException("商品品牌名称重复，请重新输入。");
        }
    }
}
