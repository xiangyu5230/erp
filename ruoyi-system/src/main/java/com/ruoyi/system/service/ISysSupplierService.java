package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysSupplier;

public interface ISysSupplierService
{
    List<SysSupplier> selectSupplierList(SysSupplier supplier);

    SysSupplier selectSupplierById(Long supplierId);

    int insertSupplier(SysSupplier supplier);

    int updateSupplier(SysSupplier supplier);

    int changeStatus(SysSupplier supplier);
}
