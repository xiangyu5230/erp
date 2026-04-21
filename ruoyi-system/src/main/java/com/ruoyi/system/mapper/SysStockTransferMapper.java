package com.ruoyi.system.mapper;

import java.util.List;
import java.math.BigDecimal;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SysStockTransfer;
import com.ruoyi.system.domain.SysStockTransferItem;
import com.ruoyi.system.domain.SysStockTransferLog;

public interface SysStockTransferMapper
{
    List<SysStockTransfer> selectStockTransferList(SysStockTransfer query);

    SysStockTransfer selectStockTransferById(Long transferId);

    String selectMaxTransferNoByDatePrefix(String datePrefix);

    int insertStockTransfer(SysStockTransfer stockTransfer);

    int updateStockTransfer(SysStockTransfer stockTransfer);

    int deleteStockTransferById(Long transferId);

    // ---------- 明细 ----------
    List<SysStockTransferItem> selectItemsByTransferId(Long transferId);

    int batchInsertItems(List<SysStockTransferItem> items);

    int deleteItemsByTransferId(Long transferId);

    // ---------- 操作记录 ----------
    List<SysStockTransferLog> selectLogsByTransferId(Long transferId);

    int insertLog(SysStockTransferLog log);

    // ---------- 聚合：可用库存 ----------
    /** 仓库×商品维度：审核通过的采购入库合计（查 sys_purchase_in） */
    BigDecimal sumInboundApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                          @Param("productId") Long productId);

    /** 仓库×商品维度：审核通过的采购退货合计（查 sys_purchase_return） */
    BigDecimal sumPurchaseReturnedApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                                   @Param("productId") Long productId);

    /** 仓库×商品维度：已调拨的调出合计（可排除一个单） */
    BigDecimal sumTransferOutApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                              @Param("productId") Long productId,
                                              @Param("excludeTransferId") Long excludeTransferId);

    /** 仓库×商品维度：已调拨的调入合计（可排除一个单） */
    BigDecimal sumTransferInApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                             @Param("productId") Long productId,
                                             @Param("excludeTransferId") Long excludeTransferId);

    /** 按调出仓库可用库存 > 0 筛选的商品列表（供新增/修改对话框选择商品）。复用 Item 作为行载体。 */
    List<SysStockTransferItem> listStockProducts(@Param("warehouseId") Long warehouseId,
                                                 @Param("excludeTransferId") Long excludeTransferId,
                                                 @Param("productKeyword") String productKeyword,
                                                 @Param("categoryName") String categoryName,
                                                 @Param("brandName") String brandName);
}
