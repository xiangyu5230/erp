package com.ruoyi.web.controller.basic;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.SysPaymentSettle;
import com.ruoyi.system.service.ISysPaymentSettleService;

/**
 * 支出结算管理
 */
@RestController
@RequestMapping("/basic/paymentsettle")
public class SysPaymentSettleController extends BaseController
{
    @Autowired
    private ISysPaymentSettleService paymentSettleService;

    @PreAuthorize("@ss.hasPermi('settlement:paymentsettle:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysPaymentSettle query)
    {
        // 全部数据均可查看，此处不做 createBy 过滤
        startPage();
        List<SysPaymentSettle> list = paymentSettleService.selectPaymentSettleList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('settlement:paymentsettle:query')")
    @GetMapping("/{settleId}")
    public AjaxResult getInfo(@PathVariable Long settleId)
    {
        return success(paymentSettleService.selectPaymentSettleById(settleId));
    }
}
