package com.ruoyi.system.mapper;

import java.util.List;
import java.math.BigDecimal;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SysSaleOut;
import com.ruoyi.system.domain.SysSaleOutItem;
import com.ruoyi.system.domain.SysSaleOutLog;

public interface SysSaleOutMapper
{
    List<SysSaleOut> selectSaleOutList(SysSaleOut query);

    SysSaleOut selectSaleOutById(Long outId);

    String selectMaxOutNoByDatePrefix(String datePrefix);

    int insertSaleOut(SysSaleOut saleOut);

    int updateSaleOut(SysSaleOut saleOut);

    int deleteSaleOutById(Long outId);

    // ---------- 明细 ----------
    List<SysSaleOutItem> selectItemsByOutId(Long outId);

    int batchInsertItems(List<SysSaleOutItem> items);

    int deleteItemsByOutId(Long outId);

    // ---------- 操作记录 ----------
    List<SysSaleOutLog> selectLogsByOutId(Long outId);

    int insertLog(SysSaleOutLog log);

    // ---------- 库存聚合 ----------
    /** 仓库×商品维度：审核通过采购入库合计（跨模块查询 sys_purchase_in） */
    BigDecimal sumInboundApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                          @Param("productId") Long productId);

    /** 仓库×商品维度：审核通过采购退货合计（跨模块查询 sys_purchase_return） */
    BigDecimal sumPurchaseReturnApprovedByWhProd(@Param("warehouseId") Long warehouseId,
                                                 @Param("productId") Long productId);

    /** 仓库×商品维度：非拒绝（0/1/2）销售出库合计，可排除某一个销售出库单 */
    BigDecimal sumSaleOutOccupiedByWhProd(@Param("warehouseId") Long warehouseId,
                                          @Param("productId") Long productId,
                                          @Param("excludeOutId") Long excludeOutId);

    /**
     * 商品选择弹窗：在给定仓库下，查询启用状态且可用库存 > 0 的商品。
     * 支持按商品编号/名称关键字、分类、品牌过滤。
     */
    List<SysSaleOutItem> selectStockProducts(@Param("warehouseId") Long warehouseId,
                                             @Param("keyword") String keyword,
                                             @Param("categoryId") Long categoryId,
                                             @Param("brandId") Long brandId,
                                             @Param("excludeOutId") Long excludeOutId);
}
