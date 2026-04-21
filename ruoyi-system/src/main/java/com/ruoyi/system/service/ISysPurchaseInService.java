package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysPurchaseIn;

public interface ISysPurchaseInService
{
    List<SysPurchaseIn> selectPurchaseInList(SysPurchaseIn query);

    /** 详情（含明细 + 操作记录） */
    SysPurchaseIn selectPurchaseInById(Long inId);

    int insertPurchaseIn(SysPurchaseIn purchaseIn);

    int updatePurchaseIn(SysPurchaseIn purchaseIn);

    int deletePurchaseInById(Long inId);

    /** 提交：待提交/审核拒绝 -> 待审核 */
    int submit(Long inId);

    /**
     * 审核：仅允许 待审核 -> 审核通过 / 审核拒绝
     * @param approved true 审核通过，false 审核拒绝（此时 reason 必填）
     */
    int audit(Long inId, boolean approved, String reason);
}
