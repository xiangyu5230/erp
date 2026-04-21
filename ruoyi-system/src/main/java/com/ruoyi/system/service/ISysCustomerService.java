package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysCustomer;

public interface ISysCustomerService
{
    List<SysCustomer> selectCustomerList(SysCustomer customer);

    SysCustomer selectCustomerById(Long customerId);

    int insertCustomer(SysCustomer customer);

    int updateCustomer(SysCustomer customer);

    int changeStatus(SysCustomer customer);
}
