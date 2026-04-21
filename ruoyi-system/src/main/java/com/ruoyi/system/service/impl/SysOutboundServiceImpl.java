package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysOutbound;
import com.ruoyi.system.domain.SysOutboundLog;
import com.ruoyi.system.mapper.SysOutboundMapper;
import com.ruoyi.system.service.ISysOutboundService;

/**
 * 出库审核业务实现
 */
@Service
public class SysOutboundServiceImpl implements ISysOutboundService
{
    private static final int REASON_MAX = 160;

    @Autowired private SysOutboundMapper outboundMapper;

    @Override
    public List<SysOutbound> selectOutboundList(SysOutbound query) {
        return outboundMapper.selectOutboundList(query);
    }

    @Override
    public SysOutbound selectOutboundById(Long outboundId) {
        SysOutbound doc = outboundMapper.selectOutboundById(outboundId);
        if (doc == null) return null;
        doc.setItems(outboundMapper.selectItemsByOutboundId(outboundId));
        doc.setLogs(outboundMapper.selectLogsByOutboundId(outboundId));
        return doc;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long outboundId, boolean approved, String reason) {
        if (outboundId == null) {
            throw new ServiceException("出库单据不存在。");
        }
        SysOutbound db = outboundMapper.selectOutboundById(outboundId);
        if (db == null) {
            throw new ServiceException("出库单据不存在。");
        }
        if (!"1".equals(db.getStatus())) {
            throw new ServiceException("仅待审核的单据可进行审核。");
        }
        if (!approved) {
            if (StringUtils.isBlank(reason)) {
                throw new ServiceException("拒绝原因必填，请重新输入。");
            }
            if (reason.length() > REASON_MAX) {
                throw new ServiceException("拒绝原因输入有误，请重新输入。");
            }
        }

        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String username = login.getUsername();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), username) : username;
        Date now = new Date();

        SysOutbound upd = new SysOutbound();
        upd.setOutboundId(outboundId);
        upd.setStatus(approved ? "2" : "3");
        upd.setAuditBy(username);
        upd.setAuditByName(nickName);
        upd.setAuditTime(now);
        upd.setUpdateBy(username);
        upd.setUpdateTime(now);
        outboundMapper.updateOutbound(upd);

        SysOutboundLog log = new SysOutboundLog();
        log.setOutboundId(outboundId);
        log.setAction(approved ? "approve" : "reject");
        log.setActionText(approved ? "审核通过" : "审核拒绝");
        log.setReason(approved ? null : reason);
        log.setOperator(username);
        log.setOperatorName(nickName);
        log.setCreateTime(now);
        outboundMapper.insertLog(log);

        return 1;
    }

    @Override
    public Long selectKeeperWarehouseId(Long userId) {
        if (userId == null) return null;
        List<Long> ids = outboundMapper.selectWarehouseIdsByKeeperUserId(userId);
        return (ids == null || ids.isEmpty()) ? null : ids.get(0);
    }
}
