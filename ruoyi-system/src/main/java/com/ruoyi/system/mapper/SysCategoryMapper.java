package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysCategory;

public interface SysCategoryMapper
{
    List<SysCategory> selectCategoryList(SysCategory category);

    SysCategory selectCategoryById(Long categoryId);

    SysCategory selectCategoryByName(String categoryName);

    int insertCategory(SysCategory category);

    int updateCategory(SysCategory category);
}
