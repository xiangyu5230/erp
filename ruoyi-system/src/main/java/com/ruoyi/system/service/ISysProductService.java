package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysProduct;

public interface ISysProductService
{
    List<SysProduct> selectProductList(SysProduct product);

    SysProduct selectProductById(Long productId);

    int insertProduct(SysProduct product);

    int updateProduct(SysProduct product);

    int changeStatus(SysProduct product);

    /**
     * 批量导入商品。若任意一行校验失败则抛 ServiceException，携带所有错误行信息。
     * @return 成功导入条数
     */
    int importProduct(List<SysProduct> productList);
}
