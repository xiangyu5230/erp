package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.SysWarehouse;

public interface SysWarehouseMapper
{
    List<SysWarehouse> selectWarehouseList(SysWarehouse warehouse);

    SysWarehouse selectWarehouseById(Long warehouseId);

    SysWarehouse selectWarehouseByName(String warehouseName);

    SysWarehouse selectWarehouseByKeeperUserId(Long keeperUserId);

    Integer selectMaxSeqNum();

    /** 查询可选仓库专员：启用状态且未被其他仓库占用 */
    List<SysUser> selectAvailableKeepers(Long excludeWarehouseId);

    int insertWarehouse(SysWarehouse warehouse);

    int updateWarehouse(SysWarehouse warehouse);
}
