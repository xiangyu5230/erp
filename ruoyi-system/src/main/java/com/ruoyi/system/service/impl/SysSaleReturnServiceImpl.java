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
import com.ruoyi.system.domain.SysSaleOut;
import com.ruoyi.system.domain.SysSaleOutItem;
import com.ruoyi.system.domain.SysSaleReturn;
import com.ruoyi.system.domain.SysSaleReturnItem;
import com.ruoyi.system.domain.SysSaleReturnLog;
import com.ruoyi.system.mapper.SysSaleOutMapper;
import com.ruoyi.system.mapper.SysSaleReturnMapper;
import com.ruoyi.system.service.ISysPaymentSettleService;
import com.ruoyi.system.service.ISysSaleReturnService;

/**
 * 销售退货单业务实现
 */
@Service
public class SysSaleReturnServiceImpl implements ISysSaleReturnService
{
    /** 金额/数量最大值 */
    private static final BigDecimal VALUE_MAX = new BigDecimal("99999999");

    @Autowired private SysSaleReturnMapper returnMapper;
    @Autowired private SysSaleOutMapper saleOutMapper;
    @Autowired private ISysPaymentSettleService paymentSettleService;
    @Autowired private com.ruoyi.system.service.ISysAuditMessageService auditMessageService;

    @Override
    public List<SysSaleReturn> selectSaleReturnList(SysSaleReturn query) {
        return returnMapper.selectSaleReturnList(query);
    }

    @Override
    public SysSaleReturn selectSaleReturnById(Long returnId) {
        SysSaleReturn doc = returnMapper.selectSaleReturnById(returnId);
        if (doc == null) return null;
        List<SysSaleReturnItem> items = returnMapper.selectItemsByReturnId(returnId);
        // 回填可退数量展示字段
        for (SysSaleReturnItem it : items) {
            BigDecimal returned = nz(returnMapper.sumReturnedByOutItem(it.getOutItemId(), returnId));
            BigDecimal sold = it.getSaleQty() != null ? it.getSaleQty() : BigDecimal.ZERO;
            it.setReturnableQty(sold.subtract(returned).max(BigDecimal.ZERO));
        }
        doc.setItems(items);
        doc.setLogs(returnMapper.selectLogsByReturnId(returnId));
        return doc;
    }

    @Override
    public SysSaleReturn findOutboundForReturn(String outNo, Long excludeReturnId) {
        if (StringUtils.isBlank(outNo)) {
            throw new ServiceException("关联销售出库必填，请重新输入。");
        }
        SysSaleOut out = findSaleOutByNo(outNo);
        // 存在 / 审核通过 / 发起人为当前用户
        if (out == null
                || !"2".equals(out.getStatus())
                || !SecurityUtils.getUsername().equals(out.getCreateBy())) {
            throw new ServiceException("关联销售出库单号异常，请重新输入。");
        }
        List<SysSaleOutItem> outItems = saleOutMapper.selectItemsByOutId(out.getOutId());
        if (outItems == null || outItems.isEmpty()) {
            throw new ServiceException("关联销售出库单已销退完毕，请重新关联。");
        }
        // 构造返回结构：以销售出库单快照 + 可退商品列表（已过滤已退完）
        SysSaleReturn snapshot = new SysSaleReturn();
        snapshot.setOutId(out.getOutId());
        snapshot.setOutNo(out.getOutNo());
        snapshot.setWarehouseId(out.getWarehouseId());
        snapshot.setWarehouseNo(out.getWarehouseNo());
        snapshot.setWarehouseName(out.getWarehouseName());
        snapshot.setCustomerId(out.getCustomerId());
        snapshot.setCustomerNo(out.getCustomerNo());
        snapshot.setCustomerName(out.getCustomerName());

        List<SysSaleReturnItem> rows = new ArrayList<>();
        int sort = 0;
        for (SysSaleOutItem oi : outItems) {
            BigDecimal returned = nz(returnMapper.sumReturnedByOutItem(oi.getItemId(), excludeReturnId));
            BigDecimal returnable = oi.getQty().subtract(returned);
            if (returnable.signum() <= 0) continue;

            SysSaleReturnItem row = new SysSaleReturnItem();
            row.setOutItemId(oi.getItemId());
            row.setProductId(oi.getProductId());
            row.setProductNo(oi.getProductNo());
            row.setProductName(oi.getProductName());
            row.setCategoryName(oi.getCategoryName());
            row.setBrandName(oi.getBrandName());
            row.setUnitName(oi.getUnitName());
            row.setSaleQty(oi.getQty());
            row.setActualPrice(oi.getActualPrice());
            row.setSaleAmount(oi.getAmount());
            row.setReturnableQty(returnable);
            row.setSort(++sort);
            rows.add(row);
        }
        if (rows.isEmpty()) {
            throw new ServiceException("关联销售出库单已销退完毕，请重新关联。");
        }
        snapshot.setItems(rows);
        return snapshot;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSaleReturn(SysSaleReturn saleReturn) {
        validateAndFill(saleReturn, null);

        // 生成单号：XT + YYYYMMDDHHMMSS + 4 位顺序号
        String now = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String prefix = "XT" + now;
        String maxNo = returnMapper.selectMaxReturnNoByDatePrefix(prefix);
        int seq = 1;
        if (StringUtils.isNotEmpty(maxNo) && maxNo.length() >= prefix.length() + 4) {
            try {
                seq = Integer.parseInt(maxNo.substring(prefix.length(), prefix.length() + 4)) + 1;
            } catch (NumberFormatException ignore) { }
        }
        saleReturn.setReturnNo(prefix + String.format("%04d", seq));

        saleReturn.setStatus("0");
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        saleReturn.setCreateBy(login.getUsername());
        saleReturn.setCreateByName(nickName);

        returnMapper.insertSaleReturn(saleReturn);
        persistItems(saleReturn);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSaleReturn(SysSaleReturn saleReturn) {
        if (saleReturn.getReturnId() == null) {
            throw new ServiceException("销售退货单不存在。");
        }
        SysSaleReturn db = returnMapper.selectSaleReturnById(saleReturn.getReturnId());
        if (db == null) {
            throw new ServiceException("销售退货单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许修改。");
        }
        ensureOwnerOrThrow(db);

        validateAndFill(saleReturn, saleReturn.getReturnId());

        saleReturn.setReturnNo(null);
        saleReturn.setStatus(null);
        saleReturn.setAuditBy(null);
        saleReturn.setAuditByName(null);
        saleReturn.setAuditTime(null);
        saleReturn.setUpdateBy(SecurityUtils.getUsername());

        returnMapper.updateSaleReturn(saleReturn);
        returnMapper.deleteItemsByReturnId(saleReturn.getReturnId());
        persistItems(saleReturn);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSaleReturnById(Long returnId) {
        SysSaleReturn db = returnMapper.selectSaleReturnById(returnId);
        if (db == null) {
            throw new ServiceException("销售退货单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许删除。");
        }
        ensureOwnerOrThrow(db);
        returnMapper.deleteItemsByReturnId(returnId);
        returnMapper.deleteSaleReturnById(returnId);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submit(Long returnId) {
        SysSaleReturn db = returnMapper.selectSaleReturnById(returnId);
        if (db == null) {
            throw new ServiceException("销售退货单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许提交。");
        }
        ensureOwnerOrThrow(db);

        SysSaleReturn upd = new SysSaleReturn();
        upd.setReturnId(returnId);
        upd.setStatus("1");
        upd.setUpdateBy(SecurityUtils.getUsername());
        returnMapper.updateSaleReturn(upd);

        insertLog(returnId, "submit", "提交", null);

        // 推送"入库审核"消息给仓库专员
        auditMessageService.pushInboundAuditMessage(db.getWarehouseId(), "2", "sale_return", returnId, db.getReturnNo());
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long returnId, boolean approved, String reason) {
        SysSaleReturn db = returnMapper.selectSaleReturnById(returnId);
        if (db == null) {
            throw new ServiceException("销售退货单不存在。");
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

        SysSaleReturn upd = new SysSaleReturn();
        upd.setReturnId(returnId);
        upd.setStatus(approved ? "2" : "3");
        upd.setAuditBy(login.getUsername());
        upd.setAuditByName(nickName);
        upd.setAuditTime(new Date());
        upd.setUpdateBy(login.getUsername());
        returnMapper.updateSaleReturn(upd);

        insertLog(returnId, approved ? "approve" : "reject",
                approved ? "审核通过" : "审核拒绝",
                approved ? null : reason);

        // 审核通过 → 自动生成一张"销退支出"结算单（OM 前缀）
        if (approved) {
            paymentSettleService.generateForSaleReturn(
                    db.getReturnId(), db.getReturnNo(), db.getTotalReturnAmount());
        }
        return 1;
    }

    // ================= 辅助 =================

    /**
     * 校验并回填主单与明细。
     * @param excludeReturnId 修改时排除自身占用（新增为 null）
     */
    private void validateAndFill(SysSaleReturn saleReturn, Long excludeReturnId) {
        if (StringUtils.isBlank(saleReturn.getOutNo())) {
            throw new ServiceException("关联销售出库必填，请重新输入。");
        }
        SysSaleOut out = findSaleOutByNo(saleReturn.getOutNo());
        if (out == null
                || !"2".equals(out.getStatus())
                || !SecurityUtils.getUsername().equals(out.getCreateBy())) {
            throw new ServiceException("关联销售出库单号异常，请重新输入。");
        }
        saleReturn.setOutId(out.getOutId());
        saleReturn.setOutNo(out.getOutNo());
        saleReturn.setWarehouseId(out.getWarehouseId());
        saleReturn.setWarehouseNo(out.getWarehouseNo());
        saleReturn.setWarehouseName(out.getWarehouseName());
        saleReturn.setCustomerId(out.getCustomerId());
        saleReturn.setCustomerNo(out.getCustomerNo());
        saleReturn.setCustomerName(out.getCustomerName());

        List<SysSaleReturnItem> items = saleReturn.getItems();
        if (items == null || items.isEmpty()) {
            throw new ServiceException("商品列表至少存在一行，请重新关联。");
        }

        // 构造 outItemId -> SysSaleOutItem 索引
        List<SysSaleOutItem> outItems = saleOutMapper.selectItemsByOutId(out.getOutId());
        Map<Long, SysSaleOutItem> outItemMap = new HashMap<>();
        for (SysSaleOutItem oi : outItems) outItemMap.put(oi.getItemId(), oi);

        Set<Long> dedupe = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        int sort = 0;
        for (SysSaleReturnItem row : items) {
            sort++;
            if (row.getOutItemId() == null || !outItemMap.containsKey(row.getOutItemId())) {
                throw new ServiceException("关联销售出库单号异常，请重新输入。");
            }
            if (!dedupe.add(row.getOutItemId())) {
                throw new ServiceException("商品重复，请重新选择。");
            }
            SysSaleOutItem src = outItemMap.get(row.getOutItemId());

            // 可退数量（排除自身占用）
            BigDecimal returned = nz(returnMapper.sumReturnedByOutItem(src.getItemId(), excludeReturnId));
            BigDecimal returnable = src.getQty().subtract(returned).max(BigDecimal.ZERO);

            if (row.getReturnQty() == null) {
                throw new ServiceException("销退数量必填，请重新输入。");
            }
            if (!isValidValue(row.getReturnQty()) || row.getReturnQty().compareTo(returnable) > 0) {
                throw new ServiceException("销退数量输入有误，请重新输入。");
            }

            // 回填商品快照
            row.setProductId(src.getProductId());
            row.setProductNo(src.getProductNo());
            row.setProductName(src.getProductName());
            row.setCategoryName(src.getCategoryName());
            row.setBrandName(src.getBrandName());
            row.setUnitName(src.getUnitName());
            row.setSaleQty(src.getQty());
            row.setActualPrice(src.getActualPrice());
            row.setSaleAmount(src.getAmount());
            BigDecimal returnAmount = row.getReturnQty().multiply(src.getActualPrice()).setScale(2, java.math.RoundingMode.HALF_UP);
            row.setReturnAmount(returnAmount);
            row.setSort(sort);
            total = total.add(returnAmount);
        }
        saleReturn.setKindCount(items.size());
        saleReturn.setTotalReturnAmount(total.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    /** 按单号查询销售出库单（列表接口 filter by outNo） */
    private SysSaleOut findSaleOutByNo(String outNo) {
        SysSaleOut q = new SysSaleOut();
        q.setOutNo(outNo);
        List<SysSaleOut> list = saleOutMapper.selectSaleOutList(q);
        // 列表走 LIKE，需精确匹配
        for (SysSaleOut r : list) {
            if (outNo.equals(r.getOutNo())) return r;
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

    private void persistItems(SysSaleReturn saleReturn) {
        List<SysSaleReturnItem> items = saleReturn.getItems();
        if (items == null || items.isEmpty()) return;
        List<SysSaleReturnItem> toInsert = new ArrayList<>(items.size());
        for (SysSaleReturnItem it : items) {
            it.setItemId(null);
            it.setReturnId(saleReturn.getReturnId());
            toInsert.add(it);
        }
        returnMapper.batchInsertItems(toInsert);
    }

    private void insertLog(Long returnId, String action, String actionText, String reason) {
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        SysSaleReturnLog log = new SysSaleReturnLog();
        log.setReturnId(returnId);
        log.setAction(action);
        log.setActionText(actionText);
        log.setReason(reason);
        log.setOperator(login.getUsername());
        log.setOperatorName(nickName);
        returnMapper.insertLog(log);
    }

    /** 数据级权限：非 viewAll 的用户，只能操作本人发起的数据 */
    private void ensureOwnerOrThrow(SysSaleReturn db) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:salereturn:viewAll")) {
            return;
        }
        String me = SecurityUtils.getUsername();
        if (!me.equals(db.getCreateBy())) {
            throw new ServiceException("无权操作该销售退货单。");
        }
    }
}
