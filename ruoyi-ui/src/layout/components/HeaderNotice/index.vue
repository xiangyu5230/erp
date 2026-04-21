<template>
  <div>
    <el-popover ref="noticePopover" placement="bottom-end" width="380" trigger="manual" :value="noticeVisible" popper-class="notice-popover">
      <div class="notice-header">
        <span class="notice-title">系统消息</span>
      </div>

      <!-- 系统消息 -->
      <div>
        <div v-if="auditLoading" class="notice-loading"><i class="el-icon-loading"></i> 加载中...</div>
        <div v-else-if="auditList.length === 0" class="notice-empty">暂无消息内容</div>
        <div v-else>
          <div v-for="it in auditList" :key="it.messageId" class="audit-item" :class="{ 'is-read': it.isRead === '1' }" @click="onClickAuditItem(it)">
            <span class="audit-tag" :class="'audit-tag-' + it.auditType">{{ it.auditType === '1' ? '入库审核' : '出库审核' }}</span>
            <span class="audit-body">
              <span class="audit-docno">单据号：{{ it.docNo }}</span>
              <span class="audit-status">待审核</span>
              <span class="audit-time">{{ parseTime(it.createTime) }}</span>
            </span>
          </div>
          <div v-if="auditHasMore" class="expand-all" @click="openAuditAll">展开全部消息</div>
        </div>
      </div>
    </el-popover>

    <div v-popover:noticePopover class="right-menu-item hover-effect notice-trigger" @mouseenter="onNoticeEnter" @mouseleave="onNoticeLeave">
      <svg-icon icon-class="bell" />
      <span v-if="totalUnread > 0" class="notice-badge">{{ totalUnread }}</span>
    </div>

    <!-- 全部消息（滚动视图） -->
    <el-dialog title="系统消息" :visible.sync="auditAllOpen" width="640px" append-to-body :close-on-click-modal="false" custom-class="audit-all-dialog">
      <div v-if="auditAllLoading" style="padding:40px;text-align:center;color:#bbb;"><i class="el-icon-loading"></i> 加载中...</div>
      <div v-else-if="auditAllList.length === 0" style="padding:60px;text-align:center;color:#bbb;">暂无消息内容</div>
      <div v-else class="audit-all-list">
        <div v-for="it in auditAllList" :key="it.messageId" class="audit-item" :class="{ 'is-read': it.isRead === '1' }" @click="onClickAuditItem(it)">
          <span class="audit-tag" :class="'audit-tag-' + it.auditType">{{ it.auditType === '1' ? '入库审核' : '出库审核' }}</span>
          <span class="audit-body">
            <span class="audit-docno">单据号：{{ it.docNo }}</span>
            <span class="audit-status">待审核</span>
            <span class="audit-time">{{ parseTime(it.createTime) }}</span>
          </span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listAuditMessageTop, listAuditMessageAll, markAuditMessageRead } from '@/api/system/auditMessage'

export default {
  name: 'HeaderNotice',
  data() {
    return {
      // 系统消息（待审核）
      auditList: [],
      auditUnread: 0,
      auditTotal: 0,
      auditHasMore: false,
      auditLoading: false,

      // 弹层显示
      noticeVisible: false,
      noticeLeaveTimer: null,

      // 全部消息对话框
      auditAllOpen: false,
      auditAllList: [],
      auditAllLoading: false
    }
  },
  computed: {
    totalUnread() {
      return this.auditUnread || 0
    }
  },
  mounted() {
    this.loadAuditTop()
  },
  methods: {
    onNoticeEnter() {
      clearTimeout(this.noticeLeaveTimer)
      this.noticeVisible = true
      this.$nextTick(() => {
        const popper = this.$refs.noticePopover.$refs.popper
        if (popper && !popper._noticeBound) {
          popper._noticeBound = true
          popper.addEventListener('mouseenter', () => clearTimeout(this.noticeLeaveTimer))
          popper.addEventListener('mouseleave', () => {
            this.noticeLeaveTimer = setTimeout(() => { this.noticeVisible = false }, 100)
          })
        }
      })
    },
    onNoticeLeave() {
      this.noticeLeaveTimer = setTimeout(() => { this.noticeVisible = false }, 150)
    },

    // ========== 系统消息 ==========
    loadAuditTop() {
      this.auditLoading = true
      listAuditMessageTop().then(res => {
        this.auditList = res.data || []
        this.auditUnread = res.unreadCount || 0
        this.auditTotal = res.total || 0
        this.auditHasMore = !!res.hasMore
      }).finally(() => { this.auditLoading = false })
    },
    onClickAuditItem(it) {
      if (it.isRead !== '1') {
        markAuditMessageRead(it.messageId).catch(() => {})
        this.$set(it, 'isRead', '1')
        this.auditUnread = Math.max(0, this.auditUnread - 1)
      }
      // 路由到对应审核页
      const route = it.auditType === '1' ? '/inventory/inboundaudit' : '/inventory/outaudit'
      if (this.$route.path !== route) {
        this.$router.push(route).catch(() => {})
      }
      this.noticeVisible = false
      this.auditAllOpen = false
    },
    openAuditAll() {
      this.auditAllOpen = true
      this.auditAllLoading = true
      listAuditMessageAll().then(res => {
        this.auditAllList = res.data || []
      }).finally(() => { this.auditAllLoading = false })
    }
  }
}
</script>

<style lang="scss" scoped>
.notice-trigger {
  position: relative;
  transform: translateX(-6px);
  .svg-icon { width: 1.2em; height: 1.2em; vertical-align: -0.2em; }
  .notice-badge {
    position: absolute;
    top: 7px;
    right: -3px;
    background: #f56c6c;
    color: #fff;
    border-radius: 10px;
    font-size: 10px;
    height: 16px;
    line-height: 16px;
    padding: 0 4px;
    min-width: 16px;
    text-align: center;
    white-space: nowrap;
    pointer-events: none;
  }
}
.notice-popover {
  padding: 0 !important;
}
.notice-popover .notice-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  background: #f7f9fb;
  border-bottom: 1px solid #eee;
  font-size: 13px;
  font-weight: 600;
  color: #333;
}

.notice-popover .notice-loading,
.notice-popover .notice-empty {
  padding: 32px 24px;
  text-align: center;
  color: #bbb;
  font-size: 13px;
  line-height: 1.8;
}

.notice-popover .audit-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.15s;
  font-size: 12px;
}
.notice-popover .audit-item:last-child { border-bottom: none; }
.notice-popover .audit-item:hover { background: #f7f9fb; }
.notice-popover .audit-item.is-read { opacity: 0.55; }
.notice-popover .audit-tag {
  flex-shrink: 0;
  display: inline-block;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
}
.notice-popover .audit-tag-1 { background: #67c23a; }
.notice-popover .audit-tag-2 { background: #e6a23c; }
.notice-popover .audit-body {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
}
.notice-popover .audit-docno {
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.notice-popover .audit-status { color: #f56c6c; flex-shrink: 0; }
.notice-popover .audit-time { color: #bbb; flex-shrink: 0; font-size: 11px; margin-left: auto; }
.notice-popover .expand-all {
  padding: 10px 0;
  text-align: center;
  color: #409EFF;
  font-size: 12px;
  cursor: pointer;
  border-top: 1px solid #f5f5f5;
}
.notice-popover .expand-all:hover { background: #f7f9fb; color: #2b7cc1; }
</style>

<style>
.audit-all-dialog .el-dialog__body { padding: 0; }
.audit-all-dialog .audit-all-list { max-height: 500px; overflow-y: auto; }
.audit-all-dialog .audit-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  font-size: 13px;
}
.audit-all-dialog .audit-item:hover { background: #f7f9fb; }
.audit-all-dialog .audit-item.is-read { opacity: 0.55; }
.audit-all-dialog .audit-tag {
  flex-shrink: 0;
  display: inline-block;
  padding: 3px 8px;
  border-radius: 3px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}
.audit-all-dialog .audit-tag-1 { background: #67c23a; }
.audit-all-dialog .audit-tag-2 { background: #e6a23c; }
.audit-all-dialog .audit-body {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  overflow: hidden;
}
.audit-all-dialog .audit-docno { color: #333; }
.audit-all-dialog .audit-status { color: #f56c6c; }
.audit-all-dialog .audit-time { color: #bbb; margin-left: auto; font-size: 12px; }
</style>
