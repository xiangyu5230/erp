package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysPaymentSettle;

public interface SysPaymentSettleMapper
{
    List<SysPaymentSettle> selectPaymentSettleList(SysPaymentSettle query);

    SysPaymentSettle selectPaymentSettleById(Long settleId);

    String selectMaxSettleNoByDatePrefix(String datePrefix);

    int insertPaymentSettle(SysPaymentSettle paymentSettle);
}
