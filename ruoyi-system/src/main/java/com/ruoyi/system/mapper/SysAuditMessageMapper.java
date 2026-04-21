package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SysAuditMessage;

public interface SysAuditMessageMapper
{
    int insertAuditMessage(SysAuditMessage message);

    List<SysAuditMessage> selectTopByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);

    List<SysAuditMessage> selectAllByUserId(@Param("userId") Long userId);

    int countByUserId(@Param("userId") Long userId);

    int countUnreadByUserId(@Param("userId") Long userId);

    int markReadByIds(@Param("userId") Long userId, @Param("ids") Long[] ids);

    int markAllReadByUserId(@Param("userId") Long userId);
}
