package com.ruoyi.web.controller.basic;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SysCustomer;
import com.ruoyi.system.service.ISysCustomerService;

/**
 * 客户信息
 */
@RestController
@RequestMapping("/basic/customer")
public class SysCustomerController extends BaseController
{
    @Autowired
    private ISysCustomerService customerService;

    @PreAuthorize("@ss.hasPermi('basic:customer:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysCustomer customer)
    {
        startPage();
        List<SysCustomer> list = customerService.selectCustomerList(customer);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('basic:customer:query')")
    @GetMapping("/{customerId}")
    public AjaxResult getInfo(@PathVariable Long customerId)
    {
        return success(customerService.selectCustomerById(customerId));
    }

    @PreAuthorize("@ss.hasPermi('basic:customer:add')")
    @Log(title = "客户信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysCustomer customer)
    {
        return toAjax(customerService.insertCustomer(customer));
    }

    @PreAuthorize("@ss.hasPermi('basic:customer:edit')")
    @Log(title = "客户信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysCustomer customer)
    {
        return toAjax(customerService.updateCustomer(customer));
    }

    @PreAuthorize("@ss.hasPermi('basic:customer:changeStatus')")
    @Log(title = "客户信息", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysCustomer customer)
    {
        return toAjax(customerService.changeStatus(customer));
    }
}
