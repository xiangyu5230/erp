package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.SysWarehouse;

public interface ISysWarehouseService
{
    List<SysWarehouse> selectWarehouseList(SysWarehouse warehouse);

    SysWarehouse selectWarehouseById(Long warehouseId);

    int insertWarehouse(SysWarehouse warehouse);

    int updateWarehouse(SysWarehouse warehouse);

    int changeStatus(SysWarehouse warehouse);

    /** 可选仓库专员：启用状态且未被其他仓库选择；传入 excludeWarehouseId 时包含该仓库当前专员 */
    List<SysUser> selectKeeperOptions(Long excludeWarehouseId);
}
