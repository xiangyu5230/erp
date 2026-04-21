package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysIncomeSettlement;

public interface SysIncomeSettlementMapper
{
    List<SysIncomeSettlement> selectIncomeSettlementList(SysIncomeSettlement query);

    SysIncomeSettlement selectIncomeSettlementById(Long settlementId);

    String selectMaxSettlementNoByDatePrefix(String datePrefix);

    int insertIncomeSettlement(SysIncomeSettlement settlement);
}
