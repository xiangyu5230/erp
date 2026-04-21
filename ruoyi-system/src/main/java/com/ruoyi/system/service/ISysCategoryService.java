package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysCategory;

public interface ISysCategoryService
{
    List<SysCategory> selectCategoryList(SysCategory category);

    SysCategory selectCategoryById(Long categoryId);

    int insertCategory(SysCategory category);

    int updateCategory(SysCategory category);

    int changeStatus(SysCategory category);
}
