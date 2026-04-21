package com.ruoyi.system.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.SysStockDistribution;
import com.ruoyi.system.domain.SysStockWarehouseDetail;
import com.ruoyi.system.mapper.SysStockMapper;
import com.ruoyi.system.service.ISysStockService;

/**
 * 库存分布业务实现
 */
@Service
public class SysStockServiceImpl implements ISysStockService
{
    @Autowired
    private SysStockMapper stockMapper;

    @Override
    public List<SysStockDistribution> selectStockProductList(SysStockDistribution query) {
        return stockMapper.selectStockProductList(query);
    }

    @Override
    public List<SysStockWarehouseDetail> selectWarehouseStockByProduct(Long productId) {
        return stockMapper.selectWarehouseStockByProduct(productId);
    }

    @Override
    public Map<String, Object> selectFilterOptions() {
        Map<String, Object> result = new HashMap<>(2);
        result.put("categories", stockMapper.selectDistinctCategoriesInStock());
        result.put("brands", stockMapper.selectDistinctBrandsInStock());
        return result;
    }
}
