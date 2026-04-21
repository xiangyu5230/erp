<template>
  <div class="app-container">
    <!-- ========== 查询区 ========== -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="110px">
      <el-form-item label="采购退货单号" prop="returnNo">
        <el-input v-model="queryParams.returnNo" placeholder="请输入采购退货单号查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="关联采购入库单号" prop="inNo">
        <el-input v-model="queryParams.inNo" placeholder="请输入关联采购入库单号查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="仓库" prop="warehouseName">
        <el-input v-model="queryParams.warehouseName" placeholder="请输入仓库编号/名称查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="供应商" prop="supplierName">
        <el-input v-model="queryParams.supplierName" placeholder="请输入供应商编号/名称查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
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
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" @click="handleAdd" v-hasPermi="['basic:purchasereturn:add']">新增</el-button>
      </el-col>
    </el-row>

    <!-- ========== 列表 ========== -->
    <el-table v-loading="loading" :data="dataList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="采购退货单号" align="center" prop="returnNo" width="200" />
      <el-table-column label="仓库编号" align="center" prop="warehouseNo" width="110" />
      <el-table-column label="仓库名称" align="center" prop="warehouseName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="供应商编号" align="center" prop="supplierNo" width="110" />
      <el-table-column label="供应商名称" align="center" prop="supplierName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="商品种类数" align="right" prop="kindCount" width="100" />
      <el-table-column label="采退总金额" align="right" prop="totalReturnAmount" width="130">
        <template slot-scope="scope">{{ formatMoney(scope.row.totalReturnAmount) }}</template>
      </el-table-column>
      <el-table-column label="关联采购入库单号" align="center" prop="inNo" width="200" />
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
      <el-table-column label="操作" align="center" width="240" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)" v-hasPermi="['basic:purchasereturn:query']">查看</el-button>
          <el-button v-if="canEdit(scope.row)" size="mini" type="text" @click="handleUpdate(scope.row)" v-hasPermi="['basic:purchasereturn:edit']">修改</el-button>
          <el-button v-if="canSubmit(scope.row)" size="mini" type="text" @click="handleSubmit(scope.row)" v-hasPermi="['basic:purchasereturn:submit']">提交</el-button>
          <el-button v-if="scope.row.status === '1'" size="mini" type="text" @click="handleAudit(scope.row)" v-hasPermi="['basic:purchasereturn:audit']">审核</el-button>
          <el-button v-if="canEdit(scope.row)" size="mini" type="text" @click="handleDelete(scope.row)" v-hasPermi="['basic:purchasereturn:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- ========== 新增 / 修改 对话框 ========== -->
    <el-dialog :title="title" :visible.sync="open" width="1100px" append-to-body :close-on-click-modal="false" @close="cancel">
      <el-form ref="form" :model="form" label-width="140px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="关联采购入库单号" required>
              <el-input v-model="form.inNo" placeholder="请输入关联采购入库单号" clearable
                        @change="fetchInbound" @keyup.enter.native="fetchInbound" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仓库名称">
              <el-input v-model="form.warehouseName" readonly placeholder="关联后自动带入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商名称">
              <el-input v-model="form.supplierName" readonly placeholder="关联后自动带入" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">商品明细</el-divider>
        <div style="margin-bottom: 8px;">
          <el-button size="mini" type="danger" plain icon="el-icon-delete" @click="handleRemoveItems">删除行</el-button>
        </div>
        <el-table :data="form.items" ref="itemTable" border @selection-change="selectedItemIdx = $event.map(r => form.items.indexOf(r))" size="mini">
          <el-table-column type="selection" width="40" align="center" />
          <el-table-column label="序号" type="index" width="56" align="center" />
          <el-table-column label="商品编号" prop="productNo" width="120" />
          <el-table-column label="商品名称" prop="productName" min-width="160" :show-overflow-tooltip="true" />
          <el-table-column label="商品分类" prop="categoryName" width="110" />
          <el-table-column label="商品品牌" prop="brandName" width="110" />
          <el-table-column label="采购入库数量" prop="inQty" align="right" width="120" />
          <el-table-column label="商品单位" prop="unitName" width="80" />
          <el-table-column label="实际采购价（元）" align="right" width="140">
            <template slot-scope="scope">{{ formatMoney(scope.row.actualPrice) }}</template>
          </el-table-column>
          <el-table-column label="采购结算金额（元）" align="right" width="150">
            <template slot-scope="scope">{{ formatMoney(scope.row.purchaseAmount) }}</template>
          </el-table-column>
          <el-table-column label="可用库存数量" prop="availableQty" align="right" width="120" />
          <el-table-column label="可退数量" prop="returnableQty" align="right" width="100" />
          <el-table-column label="采退数量" width="130">
            <template slot-scope="scope">
              <el-input v-model="scope.row.returnQty" size="mini" placeholder="采退数量" clearable @input="recomputeAmount(scope.$index)" />
            </template>
          </el-table-column>
          <el-table-column label="采退金额（元）" align="right" width="140">
            <template slot-scope="scope">{{ formatMoney(scope.row.returnAmount) }}</template>
          </el-table-column>
        </el-table>
        <div style="text-align: right; padding: 8px 12px; font-weight: 600;">
          合计：采购结算金额 {{ formatMoney(sumPurchaseAmount) }}　采退金额 {{ formatMoney(sumReturnAmount) }}
        </div>

        <!-- 操作记录（修改时显示） -->
        <template v-if="form.returnId && (form.logs || []).length">
          <el-divider content-position="left">操作记录</el-divider>
          <el-timeline>
            <el-timeline-item v-for="lg in form.logs" :key="lg.logId" :timestamp="parseTime(lg.createTime)" placement="top">
              <div><b>{{ lg.actionText }}</b>（{{ lg.operatorName || lg.operator }}）</div>
              <div v-if="lg.reason" style="color: #f56c6c; margin-top: 4px;">拒绝原因：{{ lg.reason }}</div>
            </el-timeline-item>
          </el-timeline>
        </template>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" :loading="submitting">保 存</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- ========== 查看 ========== -->
    <el-dialog title="查看采购退货单" :visible.sync="viewOpen" width="1100px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="viewData">
        <el-descriptions-item label="采购退货单号">{{ viewData.returnNo }}</el-descriptions-item>
        <el-descriptions-item label="关联采购入库单号">{{ viewData.inNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库名称">{{ viewData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="供应商名称">{{ viewData.supplierName }}</el-descriptions-item>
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
        <el-table-column label="商品名称" prop="productName" min-width="160" :show-overflow-tooltip="true" />
        <el-table-column label="商品分类" prop="categoryName" width="110" />
        <el-table-column label="商品品牌" prop="brandName" width="110" />
        <el-table-column label="采购入库数量" prop="inQty" align="right" width="120" />
        <el-table-column label="商品单位" prop="unitName" width="80" />
        <el-table-column label="实际采购价（元）" align="right" width="140">
          <template slot-scope="scope">{{ formatMoney(scope.row.actualPrice) }}</template>
        </el-table-column>
        <el-table-column label="采购结算金额（元）" align="right" width="150">
          <template slot-scope="scope">{{ formatMoney(scope.row.purchaseAmount) }}</template>
        </el-table-column>
        <el-table-column v-if="viewData && viewData.status !== '2'" label="可用库存数量" prop="availableQty" align="right" width="120" />
        <el-table-column v-if="viewData && viewData.status !== '2'" label="可退数量" prop="returnableQty" align="right" width="100" />
        <el-table-column label="采退数量" prop="returnQty" align="right" width="100" />
        <el-table-column label="采退金额（元）" align="right" width="140">
          <template slot-scope="scope">{{ formatMoney(scope.row.returnAmount) }}</template>
        </el-table-column>
      </el-table>
      <div style="text-align: right; padding: 8px 12px; font-weight: 600;" v-if="viewData">
        合计：采购结算金额 {{ formatMoney(viewPurchaseTotal) }}　采退金额 {{ formatMoney(viewData.totalReturnAmount) }}
      </div>
      <template v-if="viewData && (viewData.logs || []).length">
        <el-divider content-position="left">操作记录</el-divider>
        <el-timeline>
          <el-timeline-item v-for="lg in viewData.logs" :key="lg.logId" :timestamp="parseTime(lg.createTime)" placement="top">
            <div><b>{{ lg.actionText }}</b>（{{ lg.operatorName || lg.operator }}）</div>
            <div v-if="lg.reason" style="color: #f56c6c; margin-top: 4px;">拒绝原因：{{ lg.reason }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
    </el-dialog>

    <!-- ========== 审核 ========== -->
    <el-dialog title="审核采购退货单" :visible.sync="auditOpen" width="520px" append-to-body :close-on-click-modal="false">
      <el-form :model="auditForm" label-width="100px" size="small">
        <el-form-item label="审核结果" required>
          <el-radio-group v-model="auditForm.approved">
            <el-radio :label="true">审核通过</el-radio>
            <el-radio :label="false">审核拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="auditForm.approved === false" label="拒绝原因" required>
          <el-input v-model="auditForm.reason" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button type="primary" @click="submitAudit" :loading="submitting">确 定</el-button>
        <el-button @click="auditOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listPurchaseReturn, getPurchaseReturn, findInboundForReturn,
  addPurchaseReturn, updatePurchaseReturn, delPurchaseReturn,
  submitPurchaseReturn, auditPurchaseReturn
} from "@/api/purchase/purchasereturn"

const VALUE_PATTERN = /^(?:0?\.\d{1,2}|[1-9]\d{0,7}(?:\.\d{1,2})?)$/

export default {
  name: "PurchaseReturn",
  data() {
    return {
      loading: false,
      submitting: false,
      total: 0,
      dataList: [],
      title: "",
      open: false,
      viewOpen: false,
      auditOpen: false,
      viewData: null,
      createTimeRange: [],
      auditTimeRange: [],
      selectedItemIdx: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        returnNo: undefined,
        inNo: undefined,
        warehouseName: undefined,
        supplierName: undefined,
        status: undefined,
        createByName: undefined,
        auditByName: undefined
      },
      statusOptions: [
        { label: "待提交",   value: "0" },
        { label: "待审核",   value: "1" },
        { label: "审核通过", value: "2" },
        { label: "审核拒绝", value: "3" }
      ],
      form: this.emptyForm(),
      auditForm: { returnId: null, approved: true, reason: "" }
    }
  },
  computed: {
    sumPurchaseAmount() {
      return (this.form.items || []).reduce((acc, it) => acc + (Number(it.purchaseAmount) || 0), 0)
    },
    sumReturnAmount() {
      return (this.form.items || []).reduce((acc, it) => acc + (Number(it.returnAmount) || 0), 0)
    },
    viewPurchaseTotal() {
      return (this.viewData && this.viewData.items || []).reduce((acc, it) => acc + (Number(it.purchaseAmount) || 0), 0)
    }
  },
  created() {
    this.getList()
  },
  methods: {
    emptyForm() {
      return {
        returnId: undefined,
        inId: null, inNo: "",
        warehouseId: null, warehouseNo: "", warehouseName: "",
        supplierId: null, supplierNo: "", supplierName: "",
        items: [],
        logs: []
      }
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
      listPurchaseReturn(params).then(resp => {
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
    statusTagType(s) { return s === "0" ? "info" : s === "1" ? "warning" : s === "2" ? "success" : "danger" },
    formatMoney(v) {
      if (v === null || v === undefined || v === "") return ""
      const n = Number(v); if (Number.isNaN(n)) return v
      return n.toFixed(2)
    },
    canEdit(row) { return row && (row.status === "0" || row.status === "3") },
    canSubmit(row) { return row && (row.status === "0" || row.status === "3") },

    // ========== 新增 / 修改 ==========
    handleAdd() {
      this.form = this.emptyForm()
      this.title = "新增采购退货单"
      this.open = true
    },
    handleUpdate(row) {
      getPurchaseReturn(row.returnId).then(resp => {
        const d = resp.data || {}
        this.form = {
          returnId: d.returnId,
          inId: d.inId, inNo: d.inNo,
          warehouseId: d.warehouseId, warehouseNo: d.warehouseNo, warehouseName: d.warehouseName,
          supplierId: d.supplierId, supplierNo: d.supplierNo, supplierName: d.supplierName,
          items: (d.items || []).map(it => ({ ...it })),
          logs: d.logs || []
        }
        this.title = "修改采购退货单"
        this.open = true
      })
    },
    handleView(row) {
      getPurchaseReturn(row.returnId).then(resp => {
        this.viewData = resp.data || null
        this.viewOpen = true
      })
    },
    cancel() { this.open = false; this.form = this.emptyForm() },

    fetchInbound() {
      const inNo = (this.form.inNo || "").trim()
      if (!inNo) {
        this.form.inId = null
        this.form.warehouseId = null
        this.form.warehouseNo = ""
        this.form.warehouseName = ""
        this.form.supplierId = null
        this.form.supplierNo = ""
        this.form.supplierName = ""
        this.form.items = []
        return
      }
      findInboundForReturn(inNo, this.form.returnId).then(resp => {
        const d = resp.data || {}
        this.form.inId          = d.inId
        this.form.inNo          = d.inNo
        this.form.warehouseId   = d.warehouseId
        this.form.warehouseNo   = d.warehouseNo
        this.form.warehouseName = d.warehouseName
        this.form.supplierId    = d.supplierId
        this.form.supplierNo    = d.supplierNo
        this.form.supplierName  = d.supplierName
        this.form.items = (d.items || []).map(it => ({
          ...it,
          returnQty: null,
          returnAmount: null
        }))
      }).catch(() => {
        // 后端已回传业务错误消息，这里仅清空回退状态
        this.form.inId = null
        this.form.warehouseId = null
        this.form.warehouseNo = ""
        this.form.warehouseName = ""
        this.form.supplierId = null
        this.form.supplierNo = ""
        this.form.supplierName = ""
        this.form.items = []
      })
    },
    handleRemoveItems() {
      if (!this.selectedItemIdx.length) { this.$modal.msgWarning("请选择要删除的商品行"); return }
      const keep = this.form.items.filter((_, idx) => !this.selectedItemIdx.includes(idx))
      this.form.items = keep
      this.selectedItemIdx = []
    },
    recomputeAmount(idx) {
      const it = this.form.items[idx]
      const qty = Number(it.returnQty), price = Number(it.actualPrice)
      if (qty > 0 && price > 0) {
        it.returnAmount = Math.round(qty * price * 100) / 100
      } else {
        it.returnAmount = null
      }
      this.$set(this.form.items, idx, { ...it })
    },

    validateForm() {
      if (!this.form.inNo) { this.$modal.msgError("关联采购入库必填，请重新输入。"); return false }
      if (!this.form.items.length) { this.$modal.msgError("商品列表至少存在一行，请重新关联。"); return false }
      for (const it of this.form.items) {
        if (it.returnQty === null || it.returnQty === "" || it.returnQty === undefined) {
          this.$modal.msgError("采退数量必填，请重新输入。"); return false
        }
        if (!VALUE_PATTERN.test(String(it.returnQty))) {
          this.$modal.msgError("采退数量输入有误，请重新输入。"); return false
        }
        const qty = Number(it.returnQty)
        const limit = Math.min(Number(it.returnableQty) || 0, Number(it.availableQty) || 0)
        if (qty > limit) {
          this.$modal.msgError("采退数量输入有误，请重新输入。"); return false
        }
      }
      return true
    },
    submitForm() {
      if (!this.validateForm()) return
      const payload = {
        returnId: this.form.returnId,
        inNo: this.form.inNo,
        items: this.form.items.map(it => ({
          inItemId: it.inItemId,
          returnQty: it.returnQty
        }))
      }
      this.submitting = true
      const p = this.form.returnId ? updatePurchaseReturn(payload) : addPurchaseReturn(payload)
      p.then(() => {
        this.$modal.msgSuccess(this.form.returnId ? "修改成功" : "新增成功")
        this.open = false
        this.getList()
      }).finally(() => { this.submitting = false })
    },

    // ========== 删除 / 提交 / 审核 ==========
    handleDelete(row) {
      this.$modal.confirm(`确认删除采购退货单【${row.returnNo}】吗？`).then(() => delPurchaseReturn(row.returnId))
        .then(() => { this.$modal.msgSuccess("删除成功"); this.getList() })
        .catch(() => {})
    },
    handleSubmit(row) {
      this.$modal.confirm(`确认提交采购退货单【${row.returnNo}】吗？`).then(() => submitPurchaseReturn(row.returnId))
        .then(() => { this.$modal.msgSuccess("提交成功"); this.getList() })
        .catch(() => {})
    },
    handleAudit(row) {
      this.auditForm = { returnId: row.returnId, approved: true, reason: "" }
      this.auditOpen = true
    },
    submitAudit() {
      if (this.auditForm.approved === false && !(this.auditForm.reason || "").trim()) {
        this.$modal.msgError("审核拒绝原因必填，请重新输入。"); return
      }
      this.submitting = true
      auditPurchaseReturn(this.auditForm).then(() => {
        this.$modal.msgSuccess("审核成功")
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
