package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysSupplier;

public interface SysSupplierMapper
{
    List<SysSupplier> selectSupplierList(SysSupplier supplier);

    SysSupplier selectSupplierById(Long supplierId);

    SysSupplier selectSupplierByName(String supplierName);

    Integer selectMaxSeqNum();

    int insertSupplier(SysSupplier supplier);

    int updateSupplier(SysSupplier supplier);
}
