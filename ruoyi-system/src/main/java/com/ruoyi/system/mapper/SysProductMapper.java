package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysProduct;

public interface SysProductMapper
{
    List<SysProduct> selectProductList(SysProduct product);

    SysProduct selectProductById(Long productId);

    SysProduct selectProductByName(String productName);

    Integer selectMaxSeqNum();

    int insertProduct(SysProduct product);

    int updateProduct(SysProduct product);
}
