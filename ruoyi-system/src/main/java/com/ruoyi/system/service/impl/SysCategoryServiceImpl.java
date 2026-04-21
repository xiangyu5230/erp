package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysCategory;
import com.ruoyi.system.mapper.SysCategoryMapper;
import com.ruoyi.system.service.ISysCategoryService;

/**
 * 商品分类业务实现
 */
@Service
public class SysCategoryServiceImpl implements ISysCategoryService
{
    /** 仅允许汉字、英文字母；长度 2-16 */
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5A-Za-z]{2,16}$");

    @Autowired
    private SysCategoryMapper categoryMapper;

    @Override
    public List<SysCategory> selectCategoryList(SysCategory category) {
        return categoryMapper.selectCategoryList(category);
    }

    @Override
    public SysCategory selectCategoryById(Long categoryId) {
        return categoryMapper.selectCategoryById(categoryId);
    }

    @Override
    public int insertCategory(SysCategory category) {
        validateName(category.getCategoryName(), null);
        if (StringUtils.isEmpty(category.getStatus())) {
            category.setStatus("0");
        }
        category.setCreateBy(SecurityUtils.getUsername());
        return categoryMapper.insertCategory(category);
    }

    @Override
    public int updateCategory(SysCategory category) {
        validateName(category.getCategoryName(), category.getCategoryId());
        category.setUpdateBy(SecurityUtils.getUsername());
        // 状态由 changeStatus 接口独立修改，这里不允许一起改
        category.setStatus(null);
        return categoryMapper.updateCategory(category);
    }

    @Override
    public int changeStatus(SysCategory category) {
        SysCategory db = categoryMapper.selectCategoryById(category.getCategoryId());
        if (db == null) {
            throw new ServiceException("商品分类不存在");
        }
        category.setUpdateBy(SecurityUtils.getUsername());
        return categoryMapper.updateCategory(category);
    }

    private void validateName(String name, Long excludeId) {
        if (StringUtils.isBlank(name)) {
            throw new ServiceException("商品分类名称必填，请重新输入。");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new ServiceException("商品分类名称输入有误，请重新输入。");
        }
        SysCategory existed = categoryMapper.selectCategoryByName(name);
        if (existed != null && (excludeId == null || !existed.getCategoryId().equals(excludeId))) {
            throw new ServiceException("商品分类名称重复，请重新输入。");
        }
    }
}
