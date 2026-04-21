package com.ruoyi.system.mapper;

import java.util.List;
import java.math.BigDecimal;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SysSaleReturn;
import com.ruoyi.system.domain.SysSaleReturnItem;
import com.ruoyi.system.domain.SysSaleReturnLog;

public interface SysSaleReturnMapper
{
    List<SysSaleReturn> selectSaleReturnList(SysSaleReturn query);

    SysSaleReturn selectSaleReturnById(Long returnId);

    String selectMaxReturnNoByDatePrefix(String datePrefix);

    int insertSaleReturn(SysSaleReturn saleReturn);

    int updateSaleReturn(SysSaleReturn saleReturn);

    int deleteSaleReturnById(Long returnId);

    // ---------- 明细 ----------
    List<SysSaleReturnItem> selectItemsByReturnId(Long returnId);

    int batchInsertItems(List<SysSaleReturnItem> items);

    int deleteItemsByReturnId(Long returnId);

    // ---------- 操作记录 ----------
    List<SysSaleReturnLog> selectLogsByReturnId(Long returnId);

    int insertLog(SysSaleReturnLog log);

    // ---------- 聚合 ----------
    /** 某销售出库 item 已被（非审核拒绝）销售退货占用的数量合计，可排除某一个销售退货单 */
    BigDecimal sumReturnedByOutItem(@Param("outItemId") Long outItemId,
                                    @Param("excludeReturnId") Long excludeReturnId);
}
