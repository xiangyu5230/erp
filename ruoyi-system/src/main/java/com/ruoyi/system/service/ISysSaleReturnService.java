package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysSaleReturn;

public interface ISysSaleReturnService
{
    List<SysSaleReturn> selectSaleReturnList(SysSaleReturn query);

    /** 详情（含明细 + 操作记录），对每个明细回填 returnableQty 展示字段 */
    SysSaleReturn selectSaleReturnById(Long returnId);

    int insertSaleReturn(SysSaleReturn saleReturn);

    int updateSaleReturn(SysSaleReturn saleReturn);

    int deleteSaleReturnById(Long returnId);

    /** 提交：待提交/审核拒绝 -> 待审核 */
    int submit(Long returnId);

    /**
     * 审核：仅允许 待审核 -> 审核通过 / 审核拒绝
     * @param approved true 审核通过，false 审核拒绝（此时 reason 必填）
     */
    int audit(Long returnId, boolean approved, String reason);

    /**
     * 根据销售出库单号反查可用于发起销售退货的出库单。
     * 校验：存在 / 审核通过 / 发起人为当前登录用户；并返回过滤掉已退完的商品行。
     * 若全部行已销退完毕，抛业务异常。
     * @param outNo 销售出库单号
     * @param excludeReturnId 修改场景下排除自身单据
     */
    SysSaleReturn findOutboundForReturn(String outNo, Long excludeReturnId);
}
