package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysCustomer;
import com.ruoyi.system.domain.SysProduct;
import com.ruoyi.system.domain.SysSaleOut;
import com.ruoyi.system.domain.SysSaleOutItem;
import com.ruoyi.system.domain.SysSaleOutLog;
import com.ruoyi.system.domain.SysWarehouse;
import com.ruoyi.system.mapper.SysCustomerMapper;
import com.ruoyi.system.mapper.SysProductMapper;
import com.ruoyi.system.mapper.SysSaleOutMapper;
import com.ruoyi.system.mapper.SysWarehouseMapper;
import com.ruoyi.system.service.ISysIncomeSettlementService;
import com.ruoyi.system.service.ISysSaleOutService;

/**
 * 销售出库单业务实现
 */
@Service
public class SysSaleOutServiceImpl implements ISysSaleOutService
{
    /** 金额最大值 */
    private static final BigDecimal VALUE_MAX = new BigDecimal("99999999");

    @Autowired private SysSaleOutMapper saleOutMapper;
    @Autowired private SysWarehouseMapper warehouseMapper;
    @Autowired private SysCustomerMapper customerMapper;
    @Autowired private SysProductMapper productMapper;
    @Autowired private ISysIncomeSettlementService incomeSettlementService;
    @Autowired private com.ruoyi.system.service.ISysAuditMessageService auditMessageService;

    @Override
    public List<SysSaleOut> selectSaleOutList(SysSaleOut query) {
        return saleOutMapper.selectSaleOutList(query);
    }

    @Override
    public SysSaleOut selectSaleOutById(Long outId) {
        SysSaleOut doc = saleOutMapper.selectSaleOutById(outId);
        if (doc == null) return null;
        List<SysSaleOutItem> items = saleOutMapper.selectItemsByOutId(outId);
        for (SysSaleOutItem it : items) {
            it.setAvailableQty(calcAvailable(doc.getWarehouseId(), it.getProductId(), outId));
        }
        doc.setItems(items);
        doc.setLogs(saleOutMapper.selectLogsByOutId(outId));
        return doc;
    }

    @Override
    public List<SysSaleOutItem> selectStockProducts(Long warehouseId, String keyword,
                                                    Long categoryId, Long brandId, Long excludeOutId) {
        if (warehouseId == null) {
            throw new ServiceException("请先选择仓库。");
        }
        SysWarehouse wh = warehouseMapper.selectWarehouseById(warehouseId);
        if (wh == null || !"0".equals(wh.getStatus())) {
            throw new ServiceException("仓库不存在或已禁用。");
        }
        String kw = keyword == null ? null : keyword.trim();
        return saleOutMapper.selectStockProducts(warehouseId, kw, categoryId, brandId, excludeOutId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSaleOut(SysSaleOut saleOut) {
        validateAndFill(saleOut, null);

        // 生成单号：XC + YYYYMMDDHHMMSS + 4 位顺序号
        String now = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String prefix = "XC" + now;
        String maxNo = saleOutMapper.selectMaxOutNoByDatePrefix(prefix);
        int seq = 1;
        if (StringUtils.isNotEmpty(maxNo) && maxNo.length() >= prefix.length() + 4) {
            try {
                seq = Integer.parseInt(maxNo.substring(prefix.length(), prefix.length() + 4)) + 1;
            } catch (NumberFormatException ignore) {
            }
        }
        saleOut.setOutNo(prefix + String.format("%04d", seq));

        // 默认字段
        saleOut.setStatus("0"); // 待提交
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        saleOut.setCreateBy(login.getUsername());
        saleOut.setCreateByName(nickName);

        saleOutMapper.insertSaleOut(saleOut);
        persistItems(saleOut);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSaleOut(SysSaleOut saleOut) {
        if (saleOut.getOutId() == null) {
            throw new ServiceException("销售出库单不存在。");
        }
        SysSaleOut db = saleOutMapper.selectSaleOutById(saleOut.getOutId());
        if (db == null) {
            throw new ServiceException("销售出库单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许修改。");
        }
        ensureOwnerOrThrow(db);

        validateAndFill(saleOut, saleOut.getOutId());

        saleOut.setOutNo(null);
        saleOut.setStatus(null);
        saleOut.setAuditBy(null);
        saleOut.setAuditByName(null);
        saleOut.setAuditTime(null);
        saleOut.setUpdateBy(SecurityUtils.getUsername());

        saleOutMapper.updateSaleOut(saleOut);
        saleOutMapper.deleteItemsByOutId(saleOut.getOutId());
        persistItems(saleOut);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSaleOutById(Long outId) {
        SysSaleOut db = saleOutMapper.selectSaleOutById(outId);
        if (db == null) {
            throw new ServiceException("销售出库单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许删除。");
        }
        ensureOwnerOrThrow(db);
        saleOutMapper.deleteItemsByOutId(outId);
        saleOutMapper.deleteSaleOutById(outId);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submit(Long outId) {
        SysSaleOut db = saleOutMapper.selectSaleOutById(outId);
        if (db == null) {
            throw new ServiceException("销售出库单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许提交。");
        }
        ensureOwnerOrThrow(db);

        // 提交前再校验一次库存（可能别的单据已占用）
        List<SysSaleOutItem> items = saleOutMapper.selectItemsByOutId(outId);
        for (SysSaleOutItem it : items) {
            BigDecimal available = calcAvailable(db.getWarehouseId(), it.getProductId(), outId);
            if (it.getQty().compareTo(available) > 0) {
                throw new ServiceException("商品【" + it.getProductName() + "】可用库存不足，请修改后重新提交。");
            }
        }

        SysSaleOut upd = new SysSaleOut();
        upd.setOutId(outId);
        upd.setStatus("1");
        upd.setUpdateBy(SecurityUtils.getUsername());
        saleOutMapper.updateSaleOut(upd);

        insertLog(outId, "submit", "提交", null);

        // 推送"出库审核"消息给仓库专员
        auditMessageService.pushOutboundAuditMessage(db.getWarehouseId(), "5", "sale_out", outId, db.getOutNo());
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long outId, boolean approved, String reason) {
        SysSaleOut db = saleOutMapper.selectSaleOutById(outId);
        if (db == null) {
            throw new ServiceException("销售出库单不存在。");
        }
        if (!"1".equals(db.getStatus())) {
            throw new ServiceException("仅待审核的单据可进行审核。");
        }
        if (!approved && StringUtils.isBlank(reason)) {
            throw new ServiceException("审核拒绝原因必填，请重新输入。");
        }

        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();

        SysSaleOut upd = new SysSaleOut();
        upd.setOutId(outId);
        upd.setStatus(approved ? "2" : "3");
        upd.setAuditBy(login.getUsername());
        upd.setAuditByName(nickName);
        upd.setAuditTime(new Date());
        upd.setUpdateBy(login.getUsername());
        saleOutMapper.updateSaleOut(upd);

        insertLog(outId, approved ? "approve" : "reject",
                approved ? "审核通过" : "审核拒绝",
                approved ? null : reason);

        // 审核通过 → 自动生成一张"销出收入"结算单（IM 前缀）
        if (approved) {
            incomeSettlementService.createFromSalesOutbound(
                    db.getOutId(), db.getTotalAmount(), db.getOutNo());
        }
        return 1;
    }

    // ================= 辅助 =================

    /**
     * 校验并回填主单与明细。
     * @param excludeOutId 修改时排除自身占用（新增为 null）
     */
    private void validateAndFill(SysSaleOut saleOut, Long excludeOutId) {
        // 仓库
        if (saleOut.getWarehouseId() == null) {
            throw new ServiceException("仓库必填，请重新输入。");
        }
        SysWarehouse wh = warehouseMapper.selectWarehouseById(saleOut.getWarehouseId());
        if (wh == null) {
            throw new ServiceException("仓库不存在，请重新选择。");
        }
        if (!"0".equals(wh.getStatus())) {
            throw new ServiceException("仓库未启用，请重新选择。");
        }
        saleOut.setWarehouseNo(wh.getWarehouseNo());
        saleOut.setWarehouseName(wh.getWarehouseName());

        // 客户
        if (saleOut.getCustomerId() == null) {
            throw new ServiceException("客户必填，请重新输入。");
        }
        SysCustomer c = customerMapper.selectCustomerById(saleOut.getCustomerId());
        if (c == null) {
            throw new ServiceException("客户不存在，请重新选择。");
        }
        if (!"0".equals(c.getStatus())) {
            throw new ServiceException("客户未启用，请重新选择。");
        }
        saleOut.setCustomerNo(c.getCustomerNo());
        saleOut.setCustomerName(c.getCustomerName());

        // 商品明细
        List<SysSaleOutItem> items = saleOut.getItems();
        if (items == null || items.isEmpty()) {
            throw new ServiceException("商品列表至少存在一行，请新增行。");
        }
        Set<Long> productIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        int sort = 0;
        for (SysSaleOutItem it : items) {
            sort++;
            if (it.getProductId() == null) {
                throw new ServiceException("商品名称必填，请重新输入。");
            }
            if (!productIds.add(it.getProductId())) {
                throw new ServiceException("商品重复，请重新选择。");
            }
            SysProduct p = productMapper.selectProductById(it.getProductId());
            if (p == null) {
                throw new ServiceException("商品不存在，请重新选择。");
            }
            if (!"0".equals(p.getStatus())) {
                throw new ServiceException("商品【" + p.getProductName() + "】未启用，请重新选择。");
            }

            if (it.getQty() == null) {
                throw new ServiceException("销售出库数量必填，请重新输入。");
            }
            if (!isValidValue(it.getQty())) {
                throw new ServiceException("销售出库数量输入有误，请重新输入。");
            }
            // 库存校验：销售出库数量 ≤ 可用库存数量
            BigDecimal available = calcAvailable(saleOut.getWarehouseId(), it.getProductId(), excludeOutId);
            if (it.getQty().compareTo(available) > 0) {
                throw new ServiceException("销售出库数量输入有误，请重新输入。");
            }
            if (it.getActualPrice() == null) {
                throw new ServiceException("实际销售价（元）必填，请重新输入。");
            }
            if (!isValidValue(it.getActualPrice())) {
                throw new ServiceException("实际销售价（元）输入有误，请重新输入。");
            }

            it.setProductNo(p.getProductNo());
            it.setProductName(p.getProductName());
            it.setCategoryName(p.getCategoryName());
            it.setBrandName(p.getBrandName());
            it.setUnitName(p.getUnitName());
            it.setSalePrice(p.getSalePrice());
            BigDecimal amount = it.getQty().multiply(it.getActualPrice()).setScale(2, java.math.RoundingMode.HALF_UP);
            it.setAmount(amount);
            it.setSort(sort);
            total = total.add(amount);
        }
        saleOut.setKindCount(items.size());
        saleOut.setTotalAmount(total.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    /** 计算仓库×商品 可用库存 = 审核通过入库 - 审核通过采退 - 非拒绝销售出库（排除自身） */
    private BigDecimal calcAvailable(Long warehouseId, Long productId, Long excludeOutId) {
        BigDecimal inbound = nz(saleOutMapper.sumInboundApprovedByWhProd(warehouseId, productId));
        BigDecimal purchaseReturned = nz(saleOutMapper.sumPurchaseReturnApprovedByWhProd(warehouseId, productId));
        BigDecimal salesOccupied = nz(saleOutMapper.sumSaleOutOccupiedByWhProd(warehouseId, productId, excludeOutId));
        return inbound.subtract(purchaseReturned).subtract(salesOccupied).max(BigDecimal.ZERO);
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private boolean isValidValue(BigDecimal v) {
        if (v == null) return false;
        if (v.signum() <= 0) return false;
        if (v.compareTo(VALUE_MAX) > 0) return false;
        return v.scale() <= 2;
    }

    private void persistItems(SysSaleOut saleOut) {
        List<SysSaleOutItem> items = saleOut.getItems();
        if (items == null || items.isEmpty()) return;
        List<SysSaleOutItem> toInsert = new ArrayList<>(items.size());
        for (SysSaleOutItem it : items) {
            it.setItemId(null);
            it.setOutId(saleOut.getOutId());
            toInsert.add(it);
        }
        saleOutMapper.batchInsertItems(toInsert);
    }

    private void insertLog(Long outId, String action, String actionText, String reason) {
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        SysSaleOutLog log = new SysSaleOutLog();
        log.setOutId(outId);
        log.setAction(action);
        log.setActionText(actionText);
        log.setReason(reason);
        log.setOperator(login.getUsername());
        log.setOperatorName(nickName);
        saleOutMapper.insertLog(log);
    }

    /** 数据级权限：非 viewAll 的用户，只能操作本人发起的数据 */
    private void ensureOwnerOrThrow(SysSaleOut db) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:saleout:viewAll")) {
            return;
        }
        String me = SecurityUtils.getUsername();
        if (!me.equals(db.getCreateBy())) {
            throw new ServiceException("无权操作该销售出库单。");
        }
    }
}
