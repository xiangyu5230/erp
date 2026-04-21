package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.SysStockDistribution;
import com.ruoyi.system.domain.SysStockWarehouseDetail;
import org.apache.ibatis.annotations.Param;

/**
 * 库存分布 Mapper
 */
public interface SysStockMapper
{
    /** 商品维度：实际库存合计 > 0 的商品列表；支持按 商品编号/名称、分类、品牌 过滤。 */
    List<SysStockDistribution> selectStockProductList(SysStockDistribution query);

    /** 仓库维度：某商品在各仓库的实际库存与可用库存明细（仅返回 actual_qty > 0 的仓库）。 */
    List<SysStockWarehouseDetail> selectWarehouseStockByProduct(@Param("productId") Long productId);

    /** 列表中存在数据所对应的全部商品分类（不受查询条件过滤，含所有状态）。 */
    List<Map<String, Object>> selectDistinctCategoriesInStock();

    /** 列表中存在数据所对应的全部商品品牌（不受查询条件过滤，含所有状态）。 */
    List<Map<String, Object>> selectDistinctBrandsInStock();
}
