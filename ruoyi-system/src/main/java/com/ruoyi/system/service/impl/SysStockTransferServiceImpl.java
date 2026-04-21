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
import com.ruoyi.system.domain.SysStockTransfer;
import com.ruoyi.system.domain.SysStockTransferItem;
import com.ruoyi.system.domain.SysStockTransferLog;
import com.ruoyi.system.domain.SysWarehouse;
import com.ruoyi.system.mapper.SysStockTransferMapper;
import com.ruoyi.system.mapper.SysWarehouseMapper;
import com.ruoyi.system.service.ISysStockTransferService;

/**
 * 库存调拨单业务实现
 */
@Service
public class SysStockTransferServiceImpl implements ISysStockTransferService
{
    private static final BigDecimal VALUE_MAX = new BigDecimal("99999999");

    @Autowired private SysStockTransferMapper transferMapper;
    @Autowired private SysWarehouseMapper warehouseMapper;
    @Autowired private com.ruoyi.system.service.ISysAuditMessageService auditMessageService;

    @Override
    public List<SysStockTransfer> selectStockTransferList(SysStockTransfer query) {
        return transferMapper.selectStockTransferList(query);
    }

    @Override
    public SysStockTransfer selectStockTransferById(Long transferId) {
        SysStockTransfer doc = transferMapper.selectStockTransferById(transferId);
        if (doc == null) return null;
        List<SysStockTransferItem> items = transferMapper.selectItemsByTransferId(transferId);
        for (SysStockTransferItem it : items) {
            it.setAvailableQty(computeAvailableQty(doc.getOutWarehouseId(), it.getProductId(), transferId));
        }
        doc.setItems(items);
        doc.setLogs(transferMapper.selectLogsByTransferId(transferId));
        return doc;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertStockTransfer(SysStockTransfer stockTransfer) {
        validateAndFill(stockTransfer, null);

        String now = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String prefix = "KD" + now;
        String maxNo = transferMapper.selectMaxTransferNoByDatePrefix(prefix);
        int seq = 1;
        if (StringUtils.isNotEmpty(maxNo) && maxNo.length() >= prefix.length() + 4) {
            try {
                seq = Integer.parseInt(maxNo.substring(prefix.length(), prefix.length() + 4)) + 1;
            } catch (NumberFormatException ignore) { }
        }
        stockTransfer.setTransferNo(prefix + String.format("%04d", seq));

        stockTransfer.setStatus("0");
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        stockTransfer.setCreateBy(login.getUsername());
        stockTransfer.setCreateByName(nickName);

        transferMapper.insertStockTransfer(stockTransfer);
        persistItems(stockTransfer);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStockTransfer(SysStockTransfer stockTransfer) {
        if (stockTransfer.getTransferId() == null) {
            throw new ServiceException("库存调拨单不存在。");
        }
        SysStockTransfer db = transferMapper.selectStockTransferById(stockTransfer.getTransferId());
        if (db == null) {
            throw new ServiceException("库存调拨单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许修改。");
        }
        ensureOwnerOrThrow(db);

        validateAndFill(stockTransfer, stockTransfer.getTransferId());

        stockTransfer.setTransferNo(null);
        stockTransfer.setStatus(null);
        stockTransfer.setAuditBy(null);
        stockTransfer.setAuditByName(null);
        stockTransfer.setAuditTime(null);
        stockTransfer.setUpdateBy(SecurityUtils.getUsername());

        transferMapper.updateStockTransfer(stockTransfer);
        transferMapper.deleteItemsByTransferId(stockTransfer.getTransferId());
        persistItems(stockTransfer);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteStockTransferById(Long transferId) {
        SysStockTransfer db = transferMapper.selectStockTransferById(transferId);
        if (db == null) {
            throw new ServiceException("库存调拨单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许删除。");
        }
        ensureOwnerOrThrow(db);
        transferMapper.deleteItemsByTransferId(transferId);
        transferMapper.deleteStockTransferById(transferId);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submit(Long transferId) {
        SysStockTransfer db = transferMapper.selectStockTransferById(transferId);
        if (db == null) {
            throw new ServiceException("库存调拨单不存在。");
        }
        if (!"0".equals(db.getStatus()) && !"3".equals(db.getStatus())) {
            throw new ServiceException("当前状态不允许提交。");
        }
        ensureOwnerOrThrow(db);

        // 提交前再校验一次可用库存（可能被其它单据占用）
        List<SysStockTransferItem> items = transferMapper.selectItemsByTransferId(transferId);
        for (SysStockTransferItem it : items) {
            BigDecimal available = computeAvailableQty(db.getOutWarehouseId(), it.getProductId(), transferId);
            if (it.getOutQty() == null || it.getOutQty().compareTo(available) > 0) {
                throw new ServiceException("商品【" + it.getProductName() + "】调出数量超过可用库存，请修改后再提交。");
            }
        }

        SysStockTransfer upd = new SysStockTransfer();
        upd.setTransferId(transferId);
        upd.setStatus("1");
        upd.setUpdateBy(SecurityUtils.getUsername());
        transferMapper.updateStockTransfer(upd);

        insertLog(transferId, "submit", "提交", null);

        // 调拨：调出仓仓库专员收到"出库审核"消息，调入仓仓库专员收到"入库审核"消息
        auditMessageService.pushOutboundAuditMessage(db.getOutWarehouseId(), "6", "stock_transfer_out", transferId, db.getTransferNo());
        auditMessageService.pushInboundAuditMessage(db.getInWarehouseId(), "3", "stock_transfer_in", transferId, db.getTransferNo());
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long transferId, boolean approved, String reason) {
        SysStockTransfer db = transferMapper.selectStockTransferById(transferId);
        if (db == null) {
            throw new ServiceException("库存调拨单不存在。");
        }
        if (!"1".equals(db.getStatus())) {
            throw new ServiceException("仅待调拨的单据可进行审核。");
        }
        if (!approved && StringUtils.isBlank(reason)) {
            throw new ServiceException("审核拒绝原因必填，请重新输入。");
        }
        ensureAuditorOrThrow(db);

        if (approved) {
            // 审核通过前，再次复核可用库存
            List<SysStockTransferItem> items = transferMapper.selectItemsByTransferId(transferId);
            for (SysStockTransferItem it : items) {
                BigDecimal available = computeAvailableQty(db.getOutWarehouseId(), it.getProductId(), transferId);
                if (it.getOutQty() == null || it.getOutQty().compareTo(available) > 0) {
                    throw new ServiceException("商品【" + it.getProductName() + "】调出数量超过可用库存，无法审核通过。");
                }
            }
        }

        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();

        SysStockTransfer upd = new SysStockTransfer();
        upd.setTransferId(transferId);
        upd.setStatus(approved ? "2" : "3");
        upd.setAuditBy(login.getUsername());
        upd.setAuditByName(nickName);
        upd.setAuditTime(new Date());
        upd.setUpdateBy(login.getUsername());
        transferMapper.updateStockTransfer(upd);

        insertLog(transferId, approved ? "approve" : "reject",
                approved ? "审核通过" : "审核拒绝",
                approved ? null : reason);
        return 1;
    }

    @Override
    public List<SysStockTransferItem> listStockProducts(Long warehouseId, Long excludeTransferId,
                                                       String productKeyword, String categoryName, String brandName) {
        if (warehouseId == null) {
            throw new ServiceException("请先选择调出仓库。");
        }
        return transferMapper.listStockProducts(warehouseId, excludeTransferId, productKeyword, categoryName, brandName);
    }

    // ================= 辅助 =================

    /** 校验并回填主单与明细。 */
    private void validateAndFill(SysStockTransfer stockTransfer, Long excludeTransferId) {
        if (stockTransfer.getOutWarehouseId() == null) {
            throw new ServiceException("调出仓库必填，请重新选择。");
        }
        if (stockTransfer.getInWarehouseId() == null) {
            throw new ServiceException("调入仓库必填，请重新选择。");
        }
        if (stockTransfer.getOutWarehouseId().equals(stockTransfer.getInWarehouseId())) {
            throw new ServiceException("调入仓库不能与调出仓库相同，请重新选择。");
        }

        SysWarehouse outWh = warehouseMapper.selectWarehouseById(stockTransfer.getOutWarehouseId());
        SysWarehouse inWh = warehouseMapper.selectWarehouseById(stockTransfer.getInWarehouseId());
        if (outWh == null || !"0".equals(outWh.getStatus())) {
            throw new ServiceException("调出仓库不存在或已禁用，请重新选择。");
        }
        if (inWh == null || !"0".equals(inWh.getStatus())) {
            throw new ServiceException("调入仓库不存在或已禁用，请重新选择。");
        }
        stockTransfer.setOutWarehouseNo(outWh.getWarehouseNo());
        stockTransfer.setOutWarehouseName(outWh.getWarehouseName());
        stockTransfer.setInWarehouseNo(inWh.getWarehouseNo());
        stockTransfer.setInWarehouseName(inWh.getWarehouseName());

        List<SysStockTransferItem> items = stockTransfer.getItems();
        if (items == null || items.isEmpty()) {
            throw new ServiceException("商品列表至少存在一行，请重新选择。");
        }

        Set<Long> dedupe = new HashSet<>();
        int sort = 0;
        for (SysStockTransferItem row : items) {
            sort++;
            if (row.getProductId() == null) {
                throw new ServiceException("商品不存在，请重新选择。");
            }
            if (!dedupe.add(row.getProductId())) {
                throw new ServiceException("商品重复，请重新选择。");
            }
            if (row.getOutQty() == null) {
                throw new ServiceException("调出数量必填，请重新输入。");
            }
            if (!isValidValue(row.getOutQty())) {
                throw new ServiceException("调出数量输入有误，请重新输入。");
            }
            BigDecimal available = computeAvailableQty(stockTransfer.getOutWarehouseId(), row.getProductId(), excludeTransferId);
            if (row.getOutQty().compareTo(available) > 0) {
                throw new ServiceException("商品【" + StringUtils.defaultString(row.getProductName(), "") + "】调出数量超过可用库存，请重新输入。");
            }
            row.setInQty(row.getOutQty());
            row.setSort(sort);
        }
        stockTransfer.setKindCount(items.size());
    }

    /** 计算仓库×商品维度的可用库存 */
    private BigDecimal computeAvailableQty(Long warehouseId, Long productId, Long excludeTransferId) {
        BigDecimal in = nz(transferMapper.sumInboundApprovedByWhProd(warehouseId, productId));
        BigDecimal pr = nz(transferMapper.sumPurchaseReturnedApprovedByWhProd(warehouseId, productId));
        BigDecimal to = nz(transferMapper.sumTransferOutApprovedByWhProd(warehouseId, productId, excludeTransferId));
        BigDecimal ti = nz(transferMapper.sumTransferInApprovedByWhProd(warehouseId, productId, excludeTransferId));
        return in.subtract(pr).subtract(to).add(ti).max(BigDecimal.ZERO);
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

    private void persistItems(SysStockTransfer stockTransfer) {
        List<SysStockTransferItem> items = stockTransfer.getItems();
        if (items == null || items.isEmpty()) return;
        List<SysStockTransferItem> toInsert = new ArrayList<>(items.size());
        for (SysStockTransferItem it : items) {
            it.setItemId(null);
            it.setTransferId(stockTransfer.getTransferId());
            toInsert.add(it);
        }
        transferMapper.batchInsertItems(toInsert);
    }

    private void insertLog(Long transferId, String action, String actionText, String reason) {
        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        SysStockTransferLog log = new SysStockTransferLog();
        log.setTransferId(transferId);
        log.setAction(action);
        log.setActionText(actionText);
        log.setReason(reason);
        log.setOperator(login.getUsername());
        log.setOperatorName(nickName);
        transferMapper.insertLog(log);
    }

    /** 数据级权限：非 viewAll/admin 的用户，只能操作本人发起的数据 */
    private void ensureOwnerOrThrow(SysStockTransfer db) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:stocktransfer:viewAll")) {
            return;
        }
        String me = SecurityUtils.getUsername();
        if (!me.equals(db.getCreateBy())) {
            throw new ServiceException("无权操作该库存调拨单。");
        }
    }

    /** 审核权限：管理员、viewAll、或调出/调入仓库的仓库专员。 */
    private void ensureAuditorOrThrow(SysStockTransfer db) {
        if (SecurityUtils.isAdmin() || SecurityUtils.hasPermi("basic:stocktransfer:viewAll")) {
            return;
        }
        Long meId = SecurityUtils.getUserId();
        if (meId == null) {
            throw new ServiceException("无权审核该库存调拨单。");
        }
        SysWarehouse outWh = warehouseMapper.selectWarehouseById(db.getOutWarehouseId());
        SysWarehouse inWh = warehouseMapper.selectWarehouseById(db.getInWarehouseId());
        boolean outKeeper = outWh != null && meId.equals(outWh.getKeeperUserId());
        boolean inKeeper = inWh != null && meId.equals(inWh.getKeeperUserId());
        if (!outKeeper && !inKeeper) {
            throw new ServiceException("无权审核该库存调拨单。");
        }
    }
}
