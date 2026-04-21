package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.SysStockDistribution;
import com.ruoyi.system.domain.SysStockWarehouseDetail;

/**
 * 库存分布 Service
 */
public interface ISysStockService
{
    List<SysStockDistribution> selectStockProductList(SysStockDistribution query);

    List<SysStockWarehouseDetail> selectWarehouseStockByProduct(Long productId);

    /** 查询条件下拉项：列表中存在数据所对应的分类/品牌（不受查询条件影响） */
    Map<String, Object> selectFilterOptions();
}
