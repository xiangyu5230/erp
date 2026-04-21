package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysPurchaseReturn;

public interface ISysPurchaseReturnService
{
    List<SysPurchaseReturn> selectPurchaseReturnList(SysPurchaseReturn query);

    /** 详情（含明细 + 操作记录），对每个明细回填 availableQty/returnableQty 展示字段 */
    SysPurchaseReturn selectPurchaseReturnById(Long returnId);

    int insertPurchaseReturn(SysPurchaseReturn purchaseReturn);

    int updatePurchaseReturn(SysPurchaseReturn purchaseReturn);

    int deletePurchaseReturnById(Long returnId);

    /** 提交：待提交/审核拒绝 -> 待审核 */
    int submit(Long returnId);

    /**
     * 审核：仅允许 待审核 -> 审核通过 / 审核拒绝
     * @param approved true 审核通过，false 审核拒绝（此时 reason 必填）
     */
    int audit(Long returnId, boolean approved, String reason);

    /**
     * 根据采购入库单号反查可用于发起采购退货的入库单。
     * 校验：存在 / 审核通过 / 发起人为当前登录用户；并返回过滤掉已退完的商品行。
     * 若全部行已采退完毕，抛业务异常。
     * @param inNo 采购入库单号
     * @param excludeReturnId 修改场景下排除自身单据
     */
    SysPurchaseReturn findInboundForReturn(String inNo, Long excludeReturnId);
}
