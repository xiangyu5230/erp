package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysBrand;

public interface ISysBrandService
{
    List<SysBrand> selectBrandList(SysBrand brand);

    SysBrand selectBrandById(Long brandId);

    int insertBrand(SysBrand brand);

    int updateBrand(SysBrand brand);

    int changeStatus(SysBrand brand);
}
