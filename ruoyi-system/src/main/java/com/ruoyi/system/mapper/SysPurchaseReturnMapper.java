package com.ruoyi.system.mapper;

import java.util.List;
import java.math.BigDecimal;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SysPurchaseReturn;
import com.ruoyi.system.domain.SysPurchaseReturnItem;
import com.ruoyi.system.domain.SysPurchaseReturnLog;

public interface SysPurchaseReturnMapper
{
    List<SysPurchaseReturn> selectPurchaseReturnList(SysPurchaseReturn query);

    SysPurchaseReturn selectPurchaseReturnById(Long returnId);

    String selectMaxReturnNoByDatePrefix(String datePrefix);

    int insertPurchaseReturn(SysPurchaseReturn purchaseReturn);

    int updatePurchaseReturn(SysPurchaseReturn purchaseReturn);

    int deletePurchaseReturnById(Long returnId);

    // ---------- 明细 ----------
    List<SysPurchaseReturnItem> selectItemsByReturnId(Long returnId);

    int batchInsertItems(List<SysPurchaseReturnItem> items);

    int deleteItemsByReturnId(Long returnId);

    // ---------- 操作记录 ----------
    List<SysPurchaseReturnLog> selectLogsByReturnId(Long returnId);

    int insertLog(SysPurchaseReturnLog log);

    // ---------- 聚合 ----------
    /** 某入库 item 已被（非审核拒绝）采购退货占用的数量合计，可排除某一个采购退货单 */
    BigDecimal sumReturnedByInItem(@Param("inItemId") Long inItemId,
                                   @Param("excludeReturnId") Long excludeReturnId);

    /** 仓库×商品维度：审核通过采购退货合计，可排除某一个采购退货单 */
    BigDecimal sumReturnedApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                           @Param("productId") Long productId,
                                           @Param("excludeReturnId") Long excludeReturnId);

    /** 仓库×商品维度：审核通过采购入库合计（跨模块查询 sys_purchase_in 表） */
    BigDecimal sumInboundApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                          @Param("productId") Long productId);
}
