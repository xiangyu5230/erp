package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysUnit;

public interface SysUnitMapper
{
    List<SysUnit> selectUnitList(SysUnit unit);

    SysUnit selectUnitById(Long unitId);

    SysUnit selectUnitByName(String unitName);

    int insertUnit(SysUnit unit);

    int updateUnit(SysUnit unit);
}
