package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysPaymentSettle;
import com.ruoyi.system.domain.SysPurchaseIn;

/**
 * 支出结算单业务接口
 */
public interface ISysPaymentSettleService
{
    List<SysPaymentSettle> selectPaymentSettleList(SysPaymentSettle query);

    SysPaymentSettle selectPaymentSettleById(Long settleId);

    /**
     * 采购入库单审核通过时调用，自动生成一张"采入支出"结算单
     */
    int generateForPurchaseIn(SysPurchaseIn purchaseIn);

    /**
     * 销售退货单审核通过时调用，自动生成一张"销退支出"结算单
     * TODO: 待销售退货模块落地后启用
     */
    int generateForSaleReturn(Long returnId, String returnNo, java.math.BigDecimal amount);
}
