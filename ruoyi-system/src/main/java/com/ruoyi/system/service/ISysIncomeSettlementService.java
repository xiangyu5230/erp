package com.ruoyi.system.service;

import java.math.BigDecimal;
import java.util.List;
import com.ruoyi.system.domain.SysIncomeSettlement;

/**
 * 收入结算业务接口
 */
public interface ISysIncomeSettlementService
{
    List<SysIncomeSettlement> selectIncomeSettlementList(SysIncomeSettlement query);

    SysIncomeSettlement selectIncomeSettlementById(Long settlementId);

    /**
     * 采购退货单审核通过时调用：生成一条「采退收入」结算单
     * @param returnId 采购退货单ID
     * @param amount   采退总金额
     * @param returnNo 采购退货单号
     */
    int createFromPurchaseReturn(Long returnId, BigDecimal amount, String returnNo);

    /**
     * 销售出库单审核通过时调用：生成一条「销出收入」结算单
     * TODO 销售出库模块落地后再接入调用方
     * @param outboundId 销售出库单ID
     * @param amount     销出总金额
     * @param outboundNo 销售出库单号
     */
    int createFromSalesOutbound(Long outboundId, BigDecimal amount, String outboundNo);
}
