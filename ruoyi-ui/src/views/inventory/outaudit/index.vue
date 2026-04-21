<template>
  <div class="app-container">
    <!-- ========== 查询区 ========== -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="88px">
      <el-form-item label="单据号" prop="outboundNo">
        <el-input v-model="queryParams.outboundNo" placeholder="请输入单据号查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="出库仓库" prop="warehouseName">
        <el-input v-model="queryParams.warehouseName" :placeholder="warehousePlaceholder" :disabled="!scope.viewAll" clearable style="width: 220px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="业务类型" prop="bizType">
        <el-select v-model="queryParams.bizType" placeholder="请选择" clearable style="width: 140px">
          <el-option v-for="it in bizTypeOptions" :key="it.value" :label="it.label" :value="it.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 140px">
          <el-option v-for="it in statusOptions" :key="it.value" :label="it.label" :value="it.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="发起人" prop="createByName">
        <el-input v-model="queryParams.createByName" placeholder="请输入发起人查询" clearable style="width: 160px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="审核人" prop="auditByName">
        <el-input v-model="queryParams.auditByName" placeholder="请输入审核人查询" clearable style="width: 160px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="操作时间">
        <el-date-picker v-model="createTimeRange" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd" clearable style="width: 240px" />
      </el-form-item>
      <el-form-item label="审核时间">
        <el-date-picker v-model="auditTimeRange" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd" clearable style="width: 240px" />
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" size="mini" @click="handleQuery">查询</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button size="mini" @click="resetQuery">重置</el-button>
      </el-col>
    </el-row>

    <!-- ========== 列表 ========== -->
    <el-table v-loading="loading" :data="dataList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="单据号" align="center" prop="outboundNo" width="200" />
      <el-table-column label="仓库编号" align="center" prop="warehouseNo" width="110" />
      <el-table-column label="仓库名称" align="center" prop="warehouseName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="业务类型" align="center" prop="bizType" width="110">
        <template slot-scope="scope">{{ bizTypeLabel(scope.row.bizType) }}</template>
      </el-table-column>
      <el-table-column label="商品种类数" align="right" prop="kindCount" width="100" />
      <el-table-column label="审核状态" align="center" prop="status" width="100">
        <template slot-scope="scope">
          <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发起人" align="center" prop="createByName" width="100" />
      <el-table-column label="操作时间" align="center" prop="createTime" width="160">
        <template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="auditByName" width="100" />
      <el-table-column label="审核时间" align="center" prop="auditTime" width="160">
        <template slot-scope="scope"><span>{{ parseTime(scope.row.auditTime) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)" v-hasPermi="['basic:outbound:query']">查看</el-button>
          <el-button v-if="scope.row.status === '1'" size="mini" type="text" @click="handleAudit(scope.row)" v-hasPermi="['basic:outbound:audit']">审核</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- ========== 查看出库单据 ========== -->
    <el-dialog title="查看出库单据" :visible.sync="viewOpen" width="960px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="viewData">
        <el-descriptions-item label="单据号">{{ viewData.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="statusTagType(viewData.status)">{{ statusLabel(viewData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发起人">{{ viewData.createByName || viewData.createBy }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ parseTime(viewData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ viewData.auditByName || viewData.auditBy }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ parseTime(viewData.auditTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">商品明细</el-divider>
      <el-table :data="(viewData && viewData.items) || []" size="mini" border>
        <el-table-column label="序号" type="index" width="56" align="center" />
        <el-table-column label="商品编号" prop="productNo" width="120" />
        <el-table-column label="商品名称" prop="productName" min-width="160" />
        <el-table-column label="商品分类" prop="categoryName" width="110" />
        <el-table-column label="商品品牌" prop="brandName" width="110" />
        <!-- 可用库存数量：仅 待审核(1) / 审核拒绝(3) 显示，审核通过(2) 隐藏 -->
        <el-table-column v-if="viewData && viewData.status !== '2'" label="可用库存数量" prop="availableQty" align="right" width="120" />
        <el-table-column label="出库数量" prop="outQty" align="right" width="120" />
        <el-table-column label="商品单位" prop="unitName" width="90" />
        <!-- 调拨出库(biz_type=3) 才有备注列 -->
        <el-table-column v-if="currentBizType === '3'" label="备注" prop="remark" min-width="140" :show-overflow-tooltip="true" />
      </el-table>
      <template v-if="viewData && (viewData.logs || []).length">
        <el-divider content-position="left">操作记录</el-divider>
        <el-timeline>
          <el-timeline-item v-for="lg in viewData.logs" :key="lg.logId" :timestamp="parseTime(lg.createTime)" placement="top">
            <div><b>{{ lg.actionText }}</b>（{{ lg.operatorName || lg.operator }}）</div>
            <div v-if="lg.reason" style="color: #f56c6c; margin-top: 4px;">拒绝原因：{{ lg.reason }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
      <div slot="footer">
        <el-button @click="viewOpen = false">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- ========== 审核出库单据 ========== -->
    <el-dialog title="审核出库单据" :visible.sync="auditOpen" width="960px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="viewData">
        <el-descriptions-item label="单据号">{{ viewData.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="发起人">{{ viewData.createByName || viewData.createBy }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">商品明细</el-divider>
      <el-table :data="(viewData && viewData.items) || []" size="mini" border>
        <el-table-column label="序号" type="index" width="56" align="center" />
        <el-table-column label="商品编号" prop="productNo" width="120" />
        <el-table-column label="商品名称" prop="productName" min-width="160" />
        <el-table-column label="商品分类" prop="categoryName" width="110" />
        <el-table-column label="商品品牌" prop="brandName" width="110" />
        <el-table-column label="可用库存数量" prop="availableQty" align="right" width="120" />
        <el-table-column label="出库数量" prop="outQty" align="right" width="120" />
        <el-table-column label="商品单位" prop="unitName" width="90" />
        <el-table-column v-if="currentBizType === '3'" label="备注" prop="remark" min-width="140" :show-overflow-tooltip="true" />
      </el-table>
      <template v-if="viewData && (viewData.logs || []).length">
        <el-divider content-position="left">操作记录</el-divider>
        <el-timeline>
          <el-timeline-item v-for="lg in viewData.logs" :key="lg.logId" :timestamp="parseTime(lg.createTime)" placement="top">
            <div><b>{{ lg.actionText }}</b>（{{ lg.operatorName || lg.operator }}）</div>
            <div v-if="lg.reason" style="color: #f56c6c; margin-top: 4px;">拒绝原因：{{ lg.reason }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
      <div slot="footer">
        <el-button type="success" @click="confirmApprove" :loading="submitting">审核通过</el-button>
        <el-button type="danger" @click="openReject">审核拒绝</el-button>
        <el-button @click="auditOpen = false">取 消</el-button>
      </div>
    </el-dialog>

    <!-- ========== 审核拒绝原因 ========== -->
    <el-dialog title="审核拒绝原因" :visible.sync="rejectOpen" width="520px" append-to-body :close-on-click-modal="false" @close="rejectReason = ''">
      <el-form size="small" label-width="96px">
        <el-form-item label="拒绝原因" required>
          <el-input v-model="rejectReason" type="textarea" :rows="4" maxlength="160" show-word-limit placeholder="请输入拒绝原因（≤160字符）" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button type="primary" @click="confirmReject" :loading="submitting">确定拒绝</el-button>
        <el-button @click="rejectOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listOutboundAudit, getOutboundAudit, auditOutboundAudit, getOutboundAuditScope } from "@/api/inventory/outaudit"

// 拒绝原因：允许汉字、数字、特殊符号；≤160
const REASON_PATTERN = /^[\s\S]{1,160}$/

export default {
  name: "OutboundAudit",
  data() {
    return {
      loading: false,
      submitting: false,
      total: 0,
      dataList: [],
      viewOpen: false,
      auditOpen: false,
      rejectOpen: false,
      viewData: null,
      currentBizType: null,
      currentOutboundId: null,
      rejectReason: "",
      createTimeRange: [],
      auditTimeRange: [],
      scope: { viewAll: true, warehouseId: null },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        outboundNo: undefined,
        warehouseName: undefined,
        bizType: undefined,
        status: undefined,
        createByName: undefined,
        auditByName: undefined
      },
      bizTypeOptions: [
        { label: "采购退货", value: "1" },
        { label: "销售出库", value: "2" },
        { label: "调拨出库", value: "3" }
      ],
      statusOptions: [
        { label: "待审核",   value: "1" },
        { label: "审核通过", value: "2" },
        { label: "审核拒绝", value: "3" }
      ]
    }
  },
  computed: {
    warehousePlaceholder() {
      return this.scope.viewAll ? "请输入仓库编号/名称查询" : "登录账号对应仓库"
    }
  },
  created() {
    this.loadScope().finally(() => this.getList())
  },
  methods: {
    loadScope() {
      return getOutboundAuditScope().then(resp => {
        const d = resp.data || {}
        this.scope = { viewAll: !!d.viewAll, warehouseId: d.warehouseId || null }
      }).catch(() => {})
    },
    getList() {
      this.loading = true
      const params = { ...this.queryParams, params: {} }
      if (this.createTimeRange && this.createTimeRange.length === 2) {
        params.params.beginCreateTime = this.createTimeRange[0] + " 00:00:00"
        params.params.endCreateTime   = this.createTimeRange[1] + " 23:59:59"
      }
      if (this.auditTimeRange && this.auditTimeRange.length === 2) {
        params.params.beginAuditTime = this.auditTimeRange[0] + " 00:00:00"
        params.params.endAuditTime   = this.auditTimeRange[1] + " 23:59:59"
      }
      listOutboundAudit(params).then(resp => {
        this.dataList = resp.rows || []
        this.total = resp.total || 0
      }).finally(() => { this.loading = false })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() {
      this.resetForm("queryForm")
      this.createTimeRange = []
      this.auditTimeRange = []
      this.handleQuery()
    },
    statusLabel(s) { const it = this.statusOptions.find(x => x.value === s); return it ? it.label : s },
    statusTagType(s) { return s === "1" ? "warning" : s === "2" ? "success" : s === "3" ? "danger" : "info" },
    bizTypeLabel(t) { const it = this.bizTypeOptions.find(x => x.value === t); return it ? it.label : t },

    // ========== 查看 / 审核 ==========
    handleView(row) {
      this.currentBizType = row.bizType
      this.currentOutboundId = row.outboundId
      getOutboundAudit(row.outboundId).then(resp => {
        this.viewData = resp.data || null
        this.viewOpen = true
      })
    },
    handleAudit(row) {
      this.currentBizType = row.bizType
      this.currentOutboundId = row.outboundId
      getOutboundAudit(row.outboundId).then(resp => {
        this.viewData = resp.data || null
        this.auditOpen = true
      })
    },
    confirmApprove() {
      if (!this.currentOutboundId) return
      this.submitting = true
      auditOutboundAudit({ outboundId: this.currentOutboundId, approved: true }).then(() => {
        this.$modal.msgSuccess("审核成功")
        this.auditOpen = false
        this.getList()
      }).finally(() => { this.submitting = false })
    },
    openReject() {
      this.rejectReason = ""
      this.rejectOpen = true
    },
    confirmReject() {
      const reason = (this.rejectReason || "").trim()
      if (!reason) {
        this.$modal.msgError("拒绝原因必填，请重新输入。"); return
      }
      if (!REASON_PATTERN.test(reason)) {
        this.$modal.msgError("拒绝原因输入有误，请重新输入。"); return
      }
      this.submitting = true
      auditOutboundAudit({ outboundId: this.currentOutboundId, approved: false, reason }).then(() => {
        this.$modal.msgSuccess("审核成功")
        this.rejectOpen = false
        this.auditOpen = false
        this.getList()
      }).finally(() => { this.submitting = false })
    }
  }
}
</script>

<style scoped>
.el-divider--horizontal { margin: 14px 0; }
</style>
