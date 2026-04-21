package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysUnit;

public interface ISysUnitService
{
    List<SysUnit> selectUnitList(SysUnit unit);

    SysUnit selectUnitById(Long unitId);

    int insertUnit(SysUnit unit);

    int updateUnit(SysUnit unit);

    int changeStatus(SysUnit unit);
}
