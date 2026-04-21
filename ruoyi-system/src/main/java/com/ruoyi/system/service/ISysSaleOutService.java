package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysSaleOut;
import com.ruoyi.system.domain.SysSaleOutItem;

public interface ISysSaleOutService
{
    List<SysSaleOut> selectSaleOutList(SysSaleOut query);

    /** 详情（含明细 + 操作记录），对每个明细回填 availableQty 展示字段 */
    SysSaleOut selectSaleOutById(Long outId);

    int insertSaleOut(SysSaleOut saleOut);

    int updateSaleOut(SysSaleOut saleOut);

    int deleteSaleOutById(Long outId);

    /** 提交：待提交/审核拒绝 -> 待审核 */
    int submit(Long outId);

    /**
     * 审核：仅允许 待审核 -> 审核通过 / 审核拒绝
     * @param approved true 审核通过，false 审核拒绝（此时 reason 必填）
     */
    int audit(Long outId, boolean approved, String reason);

    /**
     * 商品选择弹窗：给定仓库下查询启用商品且可用库存 > 0 的行。
     * @param excludeOutId 修改场景下排除自身占用
     */
    List<SysSaleOutItem> selectStockProducts(Long warehouseId, String keyword,
                                             Long categoryId, Long brandId, Long excludeOutId);
}
