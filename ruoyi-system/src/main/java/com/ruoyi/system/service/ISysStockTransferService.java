package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysStockTransfer;
import com.ruoyi.system.domain.SysStockTransferItem;

public interface ISysStockTransferService
{
    List<SysStockTransfer> selectStockTransferList(SysStockTransfer query);

    /** 详情（含明细 + 操作记录），对每个明细回填 availableQty 展示字段 */
    SysStockTransfer selectStockTransferById(Long transferId);

    int insertStockTransfer(SysStockTransfer stockTransfer);

    int updateStockTransfer(SysStockTransfer stockTransfer);

    int deleteStockTransferById(Long transferId);

    /** 提交：未调拨/无法调拨 -> 待调拨 */
    int submit(Long transferId);

    /**
     * 审核：仅允许 待调拨 -> 已调拨 / 无法调拨
     * 权限：管理员、拥有 viewAll 的用户、或调出/调入仓库的仓库专员
     */
    int audit(Long transferId, boolean approved, String reason);

    /** 按调出仓库可用库存 > 0 列出商品（商品选择弹窗使用） */
    List<SysStockTransferItem> listStockProducts(Long warehouseId, Long excludeTransferId,
                                                 String productKeyword, String categoryName, String brandName);
}
