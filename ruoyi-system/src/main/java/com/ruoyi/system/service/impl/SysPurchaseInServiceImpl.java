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
import com.ruoyi.system.domain.SysProduct;
import com.ruoyi.system.domain.SysPurchaseIn;
import com.ruoyi.system.domain.SysPurchaseInItem;
import com.ruoyi.system.domain.SysPurchaseInLog;
import com.ruoyi.system.domain.SysSupplier;
import com.ruoyi.system.domain.SysWarehouse;
import com.ruoyi.system.mapper.SysProductMapper;
import com.ruoyi.system.mapper.SysPurchaseInMapper;
import com.ruoyi.system.mapper.SysSupplierMapper;
import com.ruoyi.system.mapper.SysWarehouseMapper;
import com.ruoyi.system.service.ISysPaymentSettleService;
import com.ruoyi.system.service.ISysPurchaseInService;

/**
 * 采购入库单业务实现
 */
@Service
public class SysPurchaseInServiceImpl implements ISysPurchaseInService
{
    /** 金额最大值 */
    private static final BigDecimal VALUE_MAX = new BigDecimal("99999999");

    @Autowired private SysPurchaseInMapper purchaseInMapper;
    @Autowired private SysWarehouseMapper warehouseMapper;
    @Autowired private SysSupplierMapper supplierMapper;
    @Autowired private SysProductMapper productMapper;
    @Autowired private ISysPaymentSettleService paymentSettleService;
    @Autowired private com.ruoyi.system.service.ISysAuditMessageService auditMessageService;

    @Override
    public List<SysPurchaseIn> selectPurchaseInList(SysPurchaseIn query) {
        return purchaseInMapper.selectPurchaseInList(query);
    }

    @Override
    public SysPurchaseIn selectPurchaseInById(Long inId) {
        SysPurchaseIn doc = purchaseInMapper.selectPurchaseInById(inId);
        if (doc == null) return null;
        doc.setItems(purchaseInMapper.selectItemsByInId(inId));
        doc.setLogs(purchaseInMapper.selectLogsByInId(inId));
        return doc;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPurchaseIn(SysPurchaseIn purchaseIn) {
        validateAndFill(purchaseIn, false);

        // 生成单号：CR + YYYYMMDDHHMMSS + 4 位顺序号
        String now = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String prefix = "CR" + now;
        String maxNo = purchaseInMapper.selectMaxInNoByDatePrefix(prefix);
        int seq = 1;
        if (StringUtils.isNotEmpty(maxNo) && maxNo.length() >= prefix.length() + 4) {
            try {
                seq = Integer.parseInt(maxNo.substring(prefix.length(), prefix.length() + 4)) + 1;
            } catch (NumberFormatException ignore) {
                // 不可解析则回退 1
            }
        }
        purchaseIn.setInNo(prefix + String.format("%04d", seq));

        // 默认字段
        purchaseIn.setStatus("0"); // 待提交
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        purchaseIn.setCreateBy(login.getUsername());
        purchaseIn.setCreateByName(nickName);

        purchaseInMapper.insertPurchaseIn(purchaseIn);
        persistItems(purchaseIn);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePurchaseIn(SysPurchaseIn purchaseIn) {
        if (purchaseIn.getInId() == null) {
            throw new ServiceException("采购入库单不存在。");
        }
        SysPurchaseIn db = purchaseInMapper.selectPurchaseInById(purchaseIn.getInId());
        if (db == null) {
            throw new ServiceException("采购入库单不存在。");
        }
        // 仅 待提交/审核拒绝 可修改；且必须是本人
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许修改。");
        }
        ensureOwnerOrThrow(db);

        validateAndFill(purchaseIn, true);

        // 保持单号、发起人、状态、审核相关字段不变
        purchaseIn.setInNo(null);
        purchaseIn.setStatus(null);
        purchaseIn.setAuditBy(null);
        purchaseIn.setAuditByName(null);
        purchaseIn.setAuditTime(null);
        purchaseIn.setUpdateBy(SecurityUtils.getUsername());

        purchaseInMapper.updatePurchaseIn(purchaseIn);
        purchaseInMapper.deleteItemsByInId(purchaseIn.getInId());
        persistItems(purchaseIn);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deletePurchaseInById(Long inId) {
        SysPurchaseIn db = purchaseInMapper.selectPurchaseInById(inId);
        if (db == null) {
            throw new ServiceException("采购入库单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许删除。");
        }
        ensureOwnerOrThrow(db);
        purchaseInMapper.deleteItemsByInId(inId);
        purchaseInMapper.deletePurchaseInById(inId);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submit(Long inId) {
        SysPurchaseIn db = purchaseInMapper.selectPurchaseInById(inId);
        if (db == null) {
            throw new ServiceException("采购入库单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许提交。");
        }
        ensureOwnerOrThrow(db);

        SysPurchaseIn upd = new SysPurchaseIn();
        upd.setInId(inId);
        upd.setStatus("1"); // 待审核
        upd.setUpdateBy(SecurityUtils.getUsername());
        purchaseInMapper.updatePurchaseIn(upd);

        insertLog(inId, "submit", "提交", null);

        // 推送"入库审核"消息给仓库专员
        auditMessageService.pushInboundAuditMessage(db.getWarehouseId(), "1", "purchase_in", inId, db.getInNo());
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long inId, boolean approved, String reason) {
        SysPurchaseIn db = purchaseInMapper.selectPurchaseInById(inId);
        if (db == null) {
            throw new ServiceException("采购入库单不存在。");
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

        SysPurchaseIn upd = new SysPurchaseIn();
        upd.setInId(inId);
        upd.setStatus(approved ? "2" : "3");
        upd.setAuditBy(login.getUsername());
        upd.setAuditByName(nickName);
        upd.setAuditTime(new Date());
        upd.setUpdateBy(login.getUsername());
        purchaseInMapper.updatePurchaseIn(upd);

        insertLog(inId, approved ? "approve" : "reject",
                approved ? "审核通过" : "审核拒绝",
                approved ? null : reason);

        // 审核通过 → 自动生成一张"采入支出"结算单（OM 前缀）
        if (approved) {
            paymentSettleService.generateForPurchaseIn(db);
        }
        return 1;
    }

    // ================= 辅助 =================

    private void validateAndFill(SysPurchaseIn purchaseIn, boolean isUpdate) {
        // 仓库
        if (purchaseIn.getWarehouseId() == null) {
            throw new ServiceException("仓库必填，请重新输入。");
        }
        SysWarehouse wh = warehouseMapper.selectWarehouseById(purchaseIn.getWarehouseId());
        if (wh == null) {
            throw new ServiceException("仓库不存在，请重新选择。");
        }
        if (!"0".equals(wh.getStatus())) {
            throw new ServiceException("仓库未启用，请重新选择。");
        }
        purchaseIn.setWarehouseNo(wh.getWarehouseNo());
        purchaseIn.setWarehouseName(wh.getWarehouseName());

        // 供应商
        if (purchaseIn.getSupplierId() == null) {
            throw new ServiceException("供应商必填，请重新输入。");
        }
        SysSupplier sup = supplierMapper.selectSupplierById(purchaseIn.getSupplierId());
        if (sup == null) {
            throw new ServiceException("供应商不存在，请重新选择。");
        }
        if (!"0".equals(sup.getStatus())) {
            throw new ServiceException("供应商未启用，请重新选择。");
        }
        purchaseIn.setSupplierNo(sup.getSupplierNo());
        purchaseIn.setSupplierName(sup.getSupplierName());

        // 商品明细
        List<SysPurchaseInItem> items = purchaseIn.getItems();
        if (items == null || items.isEmpty()) {
            throw new ServiceException("商品列表至少存在一行，请新增行。");
        }
        Set<Long> productIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        int sort = 0;
        for (SysPurchaseInItem it : items) {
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
                throw new ServiceException("采购入库数量必填，请重新输入。");
            }
            if (!isValidValue(it.getQty())) {
                throw new ServiceException("采购入库数量入库输入有误，请重新输入。");
            }
            if (it.getActualPrice() == null) {
                throw new ServiceException("实际采购价（元）必填，请重新输入。");
            }
            if (!isValidValue(it.getActualPrice())) {
                throw new ServiceException("实际采购价（元）输入有误，请重新输入。");
            }

            it.setProductNo(p.getProductNo());
            it.setProductName(p.getProductName());
            it.setCategoryName(p.getCategoryName());
            it.setBrandName(p.getBrandName());
            it.setUnitName(p.getUnitName());
            it.setPurchasePrice(p.getPurchasePrice());
            BigDecimal amount = it.getQty().multiply(it.getActualPrice()).setScale(2, java.math.RoundingMode.HALF_UP);
            it.setAmount(amount);
            it.setSort(sort);
            total = total.add(amount);
        }
        purchaseIn.setKindCount(items.size());
        purchaseIn.setTotalAmount(total.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    private boolean isValidValue(BigDecimal v) {
        if (v == null) return false;
        if (v.signum() <= 0) return false;
        if (v.compareTo(VALUE_MAX) > 0) return false;
        return v.scale() <= 2;
    }

    private void persistItems(SysPurchaseIn purchaseIn) {
        List<SysPurchaseInItem> items = purchaseIn.getItems();
        if (items == null || items.isEmpty()) return;
        List<SysPurchaseInItem> toInsert = new ArrayList<>(items.size());
        for (SysPurchaseInItem it : items) {
            it.setItemId(null);
            it.setInId(purchaseIn.getInId());
            toInsert.add(it);
        }
        purchaseInMapper.batchInsertItems(toInsert);
    }

    private void insertLog(Long inId, String action, String actionText, String reason) {
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        SysPurchaseInLog log = new SysPurchaseInLog();
        log.setInId(inId);
        log.setAction(action);
        log.setActionText(actionText);
        log.setReason(reason);
        log.setOperator(login.getUsername());
        log.setOperatorName(nickName);
        purchaseInMapper.insertLog(log);
    }

    /** 数据级权限：非 viewAll 的用户，只能操作本人发起的数据 */
    private void ensureOwnerOrThrow(SysPurchaseIn db) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:purchasein:viewAll")) {
            return;
        }
        String me = SecurityUtils.getUsername();
        if (!me.equals(db.getCreateBy())) {
            throw new ServiceException("无权操作该采购入库单。");
        }
    }
}
