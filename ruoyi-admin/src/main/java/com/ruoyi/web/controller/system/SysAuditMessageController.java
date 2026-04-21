package com.ruoyi.web.controller.system;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysAuditMessage;
import com.ruoyi.system.service.ISysAuditMessageService;

/**
 * 系统消息（待审核通知）
 */
@RestController
@RequestMapping("/system/auditMessage")
public class SysAuditMessageController extends BaseController
{
    /** 弹窗最大显示条数（超出则显示"展开全部消息"按钮） */
    private static final int POPOVER_LIMIT = 10;

    @Autowired
    private ISysAuditMessageService messageService;

    /** 顶部消息（最多10条 + 未读数 + 总数） */
    @GetMapping("/top")
    public AjaxResult top()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysAuditMessage> list = messageService.selectTop(userId, POPOVER_LIMIT);
        int total = messageService.countTotal(userId);
        int unread = messageService.countUnread(userId);
        AjaxResult r = AjaxResult.success(list);
        r.put("total", total);
        r.put("unreadCount", unread);
        r.put("limit", POPOVER_LIMIT);
        r.put("hasMore", total > POPOVER_LIMIT);
        return r;
    }

    /** 全部消息（展开全部消息时调用） */
    @GetMapping("/all")
    public AjaxResult all()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysAuditMessage> list = messageService.selectAll(userId);
        return AjaxResult.success(list);
    }

    /** 标记已读（单条或多条，逗号分隔） */
    @PostMapping("/markRead")
    public AjaxResult markRead(@RequestParam(required = false) String ids)
    {
        Long userId = SecurityUtils.getUserId();
        Long[] messageIds = Convert.toLongArray(ids);
        return toAjax(messageService.markRead(userId, messageIds));
    }

    /** 全部标记已读 */
    @PostMapping("/markAllRead")
    public AjaxResult markAllRead()
    {
        Long userId = SecurityUtils.getUserId();
        return toAjax(messageService.markAllRead(userId));
    }
}
