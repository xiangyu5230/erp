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
import com.ruoyi.system.domain.SysIncomeSettlement;
import com.ruoyi.system.service.ISysIncomeSettlementService;

/**
 * 收入结算管理（只读：列表 + 查看）
 */
@RestController
@RequestMapping("/basic/income")
public class SysIncomeSettlementController extends BaseController
{
    @Autowired
    private ISysIncomeSettlementService settlementService;

    @PreAuthorize("@ss.hasPermi('settlement:income:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysIncomeSettlement query)
    {
        startPage();
        List<SysIncomeSettlement> list = settlementService.selectIncomeSettlementList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('settlement:income:query')")
    @GetMapping("/{settlementId}")
    public AjaxResult getInfo(@PathVariable Long settlementId)
    {
        return success(settlementService.selectIncomeSettlementById(settlementId));
    }
}
