package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysCustomer;

public interface SysCustomerMapper
{
    List<SysCustomer> selectCustomerList(SysCustomer customer);

    SysCustomer selectCustomerById(Long customerId);

    Integer selectMaxSeqNum();

    int insertCustomer(SysCustomer customer);

    int updateCustomer(SysCustomer customer);
}
