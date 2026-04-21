package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysBrand;

public interface SysBrandMapper
{
    List<SysBrand> selectBrandList(SysBrand brand);

    SysBrand selectBrandById(Long brandId);

    SysBrand selectBrandByName(String brandName);

    int insertBrand(SysBrand brand);

    int updateBrand(SysBrand brand);
}
