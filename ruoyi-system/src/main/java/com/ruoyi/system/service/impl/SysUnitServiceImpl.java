package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysUnit;
import com.ruoyi.system.mapper.SysUnitMapper;
import com.ruoyi.system.service.ISysUnitService;

/**
 * 商品单位业务实现
 */
@Service
public class SysUnitServiceImpl implements ISysUnitService
{
    /** 允许汉字、英文、数字、特殊符号；长度 1-16（禁止空白字符） */
    private static final Pattern NAME_PATTERN = Pattern.compile("^\\S{1,16}$");

    @Autowired
    private SysUnitMapper unitMapper;

    @Override
    public List<SysUnit> selectUnitList(SysUnit unit) {
        return unitMapper.selectUnitList(unit);
    }

    @Override
    public SysUnit selectUnitById(Long unitId) {
        return unitMapper.selectUnitById(unitId);
    }

    @Override
    public int insertUnit(SysUnit unit) {
        validateName(unit.getUnitName(), null);
        if (StringUtils.isEmpty(unit.getStatus())) {
            unit.setStatus("0");
        }
        unit.setCreateBy(SecurityUtils.getUsername());
        return unitMapper.insertUnit(unit);
    }

    @Override
    public int updateUnit(SysUnit unit) {
        validateName(unit.getUnitName(), unit.getUnitId());
        unit.setUpdateBy(SecurityUtils.getUsername());
        unit.setStatus(null);
        return unitMapper.updateUnit(unit);
    }

    @Override
    public int changeStatus(SysUnit unit) {
        SysUnit db = unitMapper.selectUnitById(unit.getUnitId());
        if (db == null) {
            throw new ServiceException("商品单位不存在");
        }
        unit.setUpdateBy(SecurityUtils.getUsername());
        return unitMapper.updateUnit(unit);
    }

    private void validateName(String name, Long excludeId) {
        if (StringUtils.isBlank(name)) {
            throw new ServiceException("商品单位名称必填，请重新输入。");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new ServiceException("商品单位名称输入有误，请重新输入。");
        }
        SysUnit existed = unitMapper.selectUnitByName(name);
        if (existed != null && (excludeId == null || !existed.getUnitId().equals(excludeId))) {
            throw new ServiceException("商品单位名称重复，请重新输入。");
        }
    }
}
