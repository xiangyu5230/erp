package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysPurchaseIn;
import com.ruoyi.system.domain.SysPurchaseInItem;
import com.ruoyi.system.domain.SysPurchaseReturn;
import com.ruoyi.system.domain.SysPurchaseReturnItem;
import com.ruoyi.system.domain.SysPurchaseReturnLog;
import com.ruoyi.system.mapper.SysPurchaseInMapper;
import com.ruoyi.system.mapper.SysPurchaseReturnMapper;
import com.ruoyi.system.service.ISysIncomeSettlementService;
import com.ruoyi.system.service.ISysPurchaseReturnService;

/**
 * 采购退货单业务实现
 */
@Service
public class SysPurchaseReturnServiceImpl implements ISysPurchaseReturnService
{
    /** 金额/数量最大值 */
    private static final BigDecimal VALUE_MAX = new BigDecimal("99999999");

    @Autowired private SysPurchaseReturnMapper returnMapper;
    @Autowired private SysPurchaseInMapper purchaseInMapper;
    @Autowired private ISysIncomeSettlementService incomeSettlementService;
    @Autowired private com.ruoyi.system.service.ISysAuditMessageService auditMessageService;

    @Override
    public List<SysPurchaseReturn> selectPurchaseReturnList(SysPurchaseReturn query) {
        return returnMapper.selectPurchaseReturnList(query);
    }

    @Override
    public SysPurchaseReturn selectPurchaseReturnById(Long returnId) {
        SysPurchaseReturn doc = returnMapper.selectPurchaseReturnById(returnId);
        if (doc == null) return null;
        List<SysPurchaseReturnItem> items = returnMapper.selectItemsByReturnId(returnId);
        // 回填展示字段
        for (SysPurchaseReturnItem it : items) {
            BigDecimal returned = nz(returnMapper.sumReturnedByInItem(it.getInItemId(), returnId));
            BigDecimal inbound = it.getInQty() != null ? it.getInQty() : BigDecimal.ZERO;
            // 可退数量 = 入库qty - 其它非拒绝单据占用
            it.setReturnableQty(inbound.subtract(returned).max(BigDecimal.ZERO));
            // 可用库存 = 审核通过入库 - 审核通过退货（排除自身审核通过的占用，以便和 可退数量 独立）
            BigDecimal whIn = nz(returnMapper.sumInboundApprovedByWhProd(doc.getWarehouseId(), it.getProductId()));
            BigDecimal whOut = nz(returnMapper.sumReturnedApprovedByWhProd(doc.getWarehouseId(), it.getProductId(), returnId));
            it.setAvailableQty(whIn.subtract(whOut).max(BigDecimal.ZERO));
        }
        doc.setItems(items);
        doc.setLogs(returnMapper.selectLogsByReturnId(returnId));
        return doc;
    }

    @Override
    public SysPurchaseReturn findInboundForReturn(String inNo, Long excludeReturnId) {
        if (StringUtils.isBlank(inNo)) {
            throw new ServiceException("关联采购入库必填，请重新输入。");
        }
        SysPurchaseIn in = findPurchaseInByNo(inNo);
        // 存在 / 审核通过 / 发起人为当前用户
        if (in == null
                || !"2".equals(in.getStatus())
                || !SecurityUtils.getUsername().equals(in.getCreateBy())) {
            throw new ServiceException("关联采购入库单号异常，请重新输入。");
        }
        List<SysPurchaseInItem> inItems = purchaseInMapper.selectItemsByInId(in.getInId());
        if (inItems == null || inItems.isEmpty()) {
            throw new ServiceException("关联采购入库单已采退完毕，请重新关联。");
        }
        // 构造返回结构：以入库单快照 + 可退商品列表（已过滤已退完）
        SysPurchaseReturn snapshot = new SysPurchaseReturn();
        snapshot.setInId(in.getInId());
        snapshot.setInNo(in.getInNo());
        snapshot.setWarehouseId(in.getWarehouseId());
        snapshot.setWarehouseNo(in.getWarehouseNo());
        snapshot.setWarehouseName(in.getWarehouseName());
        snapshot.setSupplierId(in.getSupplierId());
        snapshot.setSupplierNo(in.getSupplierNo());
        snapshot.setSupplierName(in.getSupplierName());

        List<SysPurchaseReturnItem> out = new ArrayList<>();
        int sort = 0;
        for (SysPurchaseInItem ii : inItems) {
            BigDecimal returned = nz(returnMapper.sumReturnedByInItem(ii.getItemId(), excludeReturnId));
            BigDecimal returnable = ii.getQty().subtract(returned);
            if (returnable.signum() <= 0) continue;
            BigDecimal whIn = nz(returnMapper.sumInboundApprovedByWhProd(in.getWarehouseId(), ii.getProductId()));
            BigDecimal whOut = nz(returnMapper.sumReturnedApprovedByWhProd(in.getWarehouseId(), ii.getProductId(), excludeReturnId));
            BigDecimal available = whIn.subtract(whOut).max(BigDecimal.ZERO);

            SysPurchaseReturnItem row = new SysPurchaseReturnItem();
            row.setInItemId(ii.getItemId());
            row.setProductId(ii.getProductId());
            row.setProductNo(ii.getProductNo());
            row.setProductName(ii.getProductName());
            row.setCategoryName(ii.getCategoryName());
            row.setBrandName(ii.getBrandName());
            row.setUnitName(ii.getUnitName());
            row.setInQty(ii.getQty());
            row.setActualPrice(ii.getActualPrice());
            row.setPurchaseAmount(ii.getAmount());
            row.setReturnableQty(returnable);
            row.setAvailableQty(available);
            row.setSort(++sort);
            out.add(row);
        }
        if (out.isEmpty()) {
            throw new ServiceException("关联采购入库单已采退完毕，请重新关联。");
        }
        snapshot.setItems(out);
        return snapshot;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPurchaseReturn(SysPurchaseReturn purchaseReturn) {
        validateAndFill(purchaseReturn, null);

        // 生成单号：CT + YYYYMMDDHHMMSS + 4 位顺序号
        String now = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String prefix = "CT" + now;
        String maxNo = returnMapper.selectMaxReturnNoByDatePrefix(prefix);
        int seq = 1;
        if (StringUtils.isNotEmpty(maxNo) && maxNo.length() >= prefix.length() + 4) {
            try {
                seq = Integer.parseInt(maxNo.substring(prefix.length(), prefix.length() + 4)) + 1;
            } catch (NumberFormatException ignore) { }
        }
        purchaseReturn.setReturnNo(prefix + String.format("%04d", seq));

        purchaseReturn.setStatus("0");
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        purchaseReturn.setCreateBy(login.getUsername());
        purchaseReturn.setCreateByName(nickName);

        returnMapper.insertPurchaseReturn(purchaseReturn);
        persistItems(purchaseReturn);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePurchaseReturn(SysPurchaseReturn purchaseReturn) {
        if (purchaseReturn.getReturnId() == null) {
            throw new ServiceException("采购退货单不存在。");
        }
        SysPurchaseReturn db = returnMapper.selectPurchaseReturnById(purchaseReturn.getReturnId());
        if (db == null) {
            throw new ServiceException("采购退货单不存在。");
        }
        // 仅 待提交/审核拒绝 可修改；必须本人
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许修改。");
        }
        ensureOwnerOrThrow(db);

        validateAndFill(purchaseReturn, purchaseReturn.getReturnId());

        // 保持单号/发起人/状态/审核字段不变
        purchaseReturn.setReturnNo(null);
        purchaseReturn.setStatus(null);
        purchaseReturn.setAuditBy(null);
        purchaseReturn.setAuditByName(null);
        purchaseReturn.setAuditTime(null);
        purchaseReturn.setUpdateBy(SecurityUtils.getUsername());

        returnMapper.updatePurchaseReturn(purchaseReturn);
        returnMapper.deleteItemsByReturnId(purchaseReturn.getReturnId());
        persistItems(purchaseReturn);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deletePurchaseReturnById(Long returnId) {
        SysPurchaseReturn db = returnMapper.selectPurchaseReturnById(returnId);
        if (db == null) {
            throw new ServiceException("采购退货单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许删除。");
        }
        ensureOwnerOrThrow(db);
        returnMapper.deleteItemsByReturnId(returnId);
        returnMapper.deletePurchaseReturnById(returnId);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submit(Long returnId) {
        SysPurchaseReturn db = returnMapper.selectPurchaseReturnById(returnId);
        if (db == null) {
            throw new ServiceException("采购退货单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许提交。");
        }
        ensureOwnerOrThrow(db);

        SysPurchaseReturn upd = new SysPurchaseReturn();
        upd.setReturnId(returnId);
        upd.setStatus("1");
        upd.setUpdateBy(SecurityUtils.getUsername());
        returnMapper.updatePurchaseReturn(upd);

        insertLog(returnId, "submit", "提交", null);

        // 推送"出库审核"消息给仓库专员
        auditMessageService.pushOutboundAuditMessage(db.getWarehouseId(), "4", "purchase_return", returnId, db.getReturnNo());
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long returnId, boolean approved, String reason) {
        SysPurchaseReturn db = returnMapper.selectPurchaseReturnById(returnId);
        if (db == null) {
            throw new ServiceException("采购退货单不存在。");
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

        SysPurchaseReturn upd = new SysPurchaseReturn();
        upd.setReturnId(returnId);
        upd.setStatus(approved ? "2" : "3");
        upd.setAuditBy(login.getUsername());
        upd.setAuditByName(nickName);
        upd.setAuditTime(new Date());
        upd.setUpdateBy(login.getUsername());
        returnMapper.updatePurchaseReturn(upd);

        if (approved) {
            incomeSettlementService.createFromPurchaseReturn(
                    db.getReturnId(), db.getTotalReturnAmount(), db.getReturnNo());
        }

        insertLog(returnId, approved ? "approve" : "reject",
                approved ? "审核通过" : "审核拒绝",
                approved ? null : reason);
        return 1;
    }

    // ================= 辅助 =================

    /**
     * 校验并回填主单与明细。
     * @param excludeReturnId 修改时排除自身占用（新增为 null）
     */
    private void validateAndFill(SysPurchaseReturn purchaseReturn, Long excludeReturnId) {
        if (StringUtils.isBlank(purchaseReturn.getInNo())) {
            throw new ServiceException("关联采购入库必填，请重新输入。");
        }
        SysPurchaseIn in = findPurchaseInByNo(purchaseReturn.getInNo());
        if (in == null
                || !"2".equals(in.getStatus())
                || !SecurityUtils.getUsername().equals(in.getCreateBy())) {
            throw new ServiceException("关联采购入库单号异常，请重新输入。");
        }
        purchaseReturn.setInId(in.getInId());
        purchaseReturn.setInNo(in.getInNo());
        purchaseReturn.setWarehouseId(in.getWarehouseId());
        purchaseReturn.setWarehouseNo(in.getWarehouseNo());
        purchaseReturn.setWarehouseName(in.getWarehouseName());
        purchaseReturn.setSupplierId(in.getSupplierId());
        purchaseReturn.setSupplierNo(in.getSupplierNo());
        purchaseReturn.setSupplierName(in.getSupplierName());

        List<SysPurchaseReturnItem> items = purchaseReturn.getItems();
        if (items == null || items.isEmpty()) {
            throw new ServiceException("商品列表至少存在一行，请重新关联。");
        }

        // 构造 inItemId -> SysPurchaseInItem 索引
        List<SysPurchaseInItem> inItems = purchaseInMapper.selectItemsByInId(in.getInId());
        Map<Long, SysPurchaseInItem> inItemMap = new HashMap<>();
        for (SysPurchaseInItem ii : inItems) inItemMap.put(ii.getItemId(), ii);

        Set<Long> dedupe = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        int sort = 0;
        for (SysPurchaseReturnItem row : items) {
            sort++;
            if (row.getInItemId() == null || !inItemMap.containsKey(row.getInItemId())) {
                throw new ServiceException("关联采购入库单号异常，请重新输入。");
            }
            if (!dedupe.add(row.getInItemId())) {
                throw new ServiceException("商品重复，请重新选择。");
            }
            SysPurchaseInItem src = inItemMap.get(row.getInItemId());

            // 可退数量（排除自身占用）
            BigDecimal returned = nz(returnMapper.sumReturnedByInItem(src.getItemId(), excludeReturnId));
            BigDecimal returnable = src.getQty().subtract(returned).max(BigDecimal.ZERO);
            // 可用库存
            BigDecimal whIn = nz(returnMapper.sumInboundApprovedByWhProd(in.getWarehouseId(), src.getProductId()));
            BigDecimal whOut = nz(returnMapper.sumReturnedApprovedByWhProd(in.getWarehouseId(), src.getProductId(), excludeReturnId));
            BigDecimal available = whIn.subtract(whOut).max(BigDecimal.ZERO);
            BigDecimal limit = returnable.min(available);

            if (row.getReturnQty() == null) {
                throw new ServiceException("采退数量必填，请重新输入。");
            }
            if (!isValidValue(row.getReturnQty()) || row.getReturnQty().compareTo(limit) > 0) {
                throw new ServiceException("采退数量输入有误，请重新输入。");
            }

            // 回填商品快照
            row.setProductId(src.getProductId());
            row.setProductNo(src.getProductNo());
            row.setProductName(src.getProductName());
            row.setCategoryName(src.getCategoryName());
            row.setBrandName(src.getBrandName());
            row.setUnitName(src.getUnitName());
            row.setInQty(src.getQty());
            row.setActualPrice(src.getActualPrice());
            row.setPurchaseAmount(src.getAmount());
            BigDecimal returnAmount = row.getReturnQty().multiply(src.getActualPrice()).setScale(2, java.math.RoundingMode.HALF_UP);
            row.setReturnAmount(returnAmount);
            row.setSort(sort);
            total = total.add(returnAmount);
        }
        purchaseReturn.setKindCount(items.size());
        purchaseReturn.setTotalReturnAmount(total.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    /** 按单号查询采购入库单（列表接口 filter by inNo） */
    private SysPurchaseIn findPurchaseInByNo(String inNo) {
        SysPurchaseIn q = new SysPurchaseIn();
        q.setInNo(inNo);
        List<SysPurchaseIn> list = purchaseInMapper.selectPurchaseInList(q);
        // 列表走 LIKE，需精确匹配
        for (SysPurchaseIn r : list) {
            if (inNo.equals(r.getInNo())) return r;
        }
        return null;
    }

    private boolean isValidValue(BigDecimal v) {
        if (v == null) return false;
        if (v.signum() <= 0) return false;
        if (v.compareTo(VALUE_MAX) > 0) return false;
        return v.scale() <= 2;
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private void persistItems(SysPurchaseReturn purchaseReturn) {
        List<SysPurchaseReturnItem> items = purchaseReturn.getItems();
        if (items == null || items.isEmpty()) return;
        List<SysPurchaseReturnItem> toInsert = new ArrayList<>(items.size());
        for (SysPurchaseReturnItem it : items) {
            it.setItemId(null);
            it.setReturnId(purchaseReturn.getReturnId());
            toInsert.add(it);
        }
        returnMapper.batchInsertItems(toInsert);
    }

    private void insertLog(Long returnId, String action, String actionText, String reason) {
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        SysPurchaseReturnLog log = new SysPurchaseReturnLog();
        log.setReturnId(returnId);
        log.setAction(action);
        log.setActionText(actionText);
        log.setReason(reason);
        log.setOperator(login.getUsername());
        log.setOperatorName(nickName);
        returnMapper.insertLog(log);
    }

    /** 数据级权限：非 viewAll 的用户，只能操作本人发起的数据 */
    private void ensureOwnerOrThrow(SysPurchaseReturn db) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:purchasereturn:viewAll")) {
            return;
        }
        String me = SecurityUtils.getUsername();
        if (!me.equals(db.getCreateBy())) {
            throw new ServiceException("无权操作该采购退货单。");
        }
    }
}
