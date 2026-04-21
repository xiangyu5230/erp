<template>
  <div class="app-container">
    <!-- ========== 查询区 ========== -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="100px">
      <el-form-item label="调拨单号" prop="transferNo">
        <el-input v-model="queryParams.transferNo" placeholder="请输入调拨单号查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="调出仓库" prop="outWarehouseName">
        <el-input v-model="queryParams.outWarehouseName" placeholder="请输入调出仓库编号/名称" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="调入仓库" prop="inWarehouseName">
        <el-input v-model="queryParams.inWarehouseName" placeholder="请输入调入仓库编号/名称" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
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
        <el-button type="primary" plain size="mini" @click="handleAdd" v-hasPermi="['basic:stocktransfer:add']">新增</el-button>
      </el-col>
    </el-row>

    <!-- ========== 列表 ========== -->
    <el-table v-loading="loading" :data="dataList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="库存调拨单号" align="center" prop="transferNo" width="200" />
      <el-table-column label="调出仓库编号" align="center" prop="outWarehouseNo" width="110" />
      <el-table-column label="调出仓库名称" align="center" prop="outWarehouseName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="调入仓库编号" align="center" prop="inWarehouseNo" width="110" />
      <el-table-column label="调入仓库名称" align="center" prop="inWarehouseName" :show-overflow-tooltip="true" min-width="140" />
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
      <el-table-column label="审核人" align="center" prop="auditByName" width="140" :show-overflow-tooltip="true" />
      <el-table-column label="审核时间" align="center" prop="auditTime" width="160">
        <template slot-scope="scope"><span>{{ parseTime(scope.row.auditTime) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="240" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)" v-hasPermi="['basic:stocktransfer:query']">查看</el-button>
          <el-button v-if="canEdit(scope.row)" size="mini" type="text" @click="handleUpdate(scope.row)" v-hasPermi="['basic:stocktransfer:edit']">修改</el-button>
          <el-button v-if="canSubmit(scope.row)" size="mini" type="text" @click="handleSubmit(scope.row)" v-hasPermi="['basic:stocktransfer:submit']">提交</el-button>
          <el-button v-if="scope.row.status === '1'" size="mini" type="text" @click="handleAudit(scope.row)" v-hasPermi="['basic:stocktransfer:audit']">审核</el-button>
          <el-button v-if="canEdit(scope.row)" size="mini" type="text" @click="handleDelete(scope.row)" v-hasPermi="['basic:stocktransfer:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- ========== 新增 / 修改 对话框 ========== -->
    <el-dialog :title="title" :visible.sync="open" width="1100px" append-to-body :close-on-click-modal="false" @close="cancel">
      <el-form ref="form" :model="form" label-width="100px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="调出仓库" required>
              <el-select v-model="form.outWarehouseId" placeholder="请选择调出仓库" clearable filterable style="width: 100%" @change="handleOutWarehouseChange">
                <el-option v-for="w in warehouseOptions" :key="w.warehouseId"
                           :label="w.warehouseNo + ' / ' + w.warehouseName"
                           :value="w.warehouseId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="调入仓库" required>
              <el-select v-model="form.inWarehouseId" placeholder="请选择调入仓库" clearable filterable style="width: 100%">
                <el-option v-for="w in warehouseOptions" :key="w.warehouseId"
                           :label="w.warehouseNo + ' / ' + w.warehouseName"
                           :value="w.warehouseId"
                           :disabled="form.outWarehouseId === w.warehouseId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">商品明细</el-divider>
        <div style="margin-bottom: 8px;">
          <el-button size="mini" type="primary" plain icon="el-icon-plus" @click="openProductPicker">添加商品</el-button>
          <el-button size="mini" type="danger" plain icon="el-icon-delete" @click="handleRemoveItems">删除行</el-button>
        </div>
        <el-table :data="form.items" ref="itemTable" border @selection-change="selectedItemIdx = $event.map(r => form.items.indexOf(r))" size="mini">
          <el-table-column type="selection" width="40" align="center" />
          <el-table-column label="序号" type="index" width="56" align="center" />
          <el-table-column label="商品编号" prop="productNo" width="120" />
          <el-table-column label="商品名称" prop="productName" min-width="160" :show-overflow-tooltip="true" />
          <el-table-column label="商品分类" prop="categoryName" width="110" />
          <el-table-column label="商品品牌" prop="brandName" width="110" />
          <el-table-column label="商品单位" prop="unitName" width="80" />
          <el-table-column label="可用库存数量" prop="availableQty" align="right" width="120" />
          <el-table-column label="调出数量" width="140">
            <template slot-scope="scope">
              <el-input v-model="scope.row.outQty" size="mini" placeholder="调出数量" clearable />
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="140">
            <template slot-scope="scope">
              <el-input v-model="scope.row.remark" size="mini" placeholder="备注" clearable maxlength="200" />
            </template>
          </el-table-column>
        </el-table>

        <!-- 操作记录（修改时显示） -->
        <template v-if="form.transferId && (form.logs || []).length">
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

    <!-- ========== 商品选择 ========== -->
    <el-dialog title="选择商品" :visible.sync="pickerOpen" width="900px" append-to-body :close-on-click-modal="false">
      <el-form :inline="true" size="small" label-width="80px">
        <el-form-item label="商品">
          <el-input v-model="pickerParams.productKeyword" placeholder="商品编号/名称" clearable style="width: 180px" @keyup.enter.native="loadStockProducts" />
        </el-form-item>
        <el-form-item label="商品分类">
          <el-input v-model="pickerParams.categoryName" placeholder="分类名称" clearable style="width: 160px" @keyup.enter.native="loadStockProducts" />
        </el-form-item>
        <el-form-item label="商品品牌">
          <el-input v-model="pickerParams.brandName" placeholder="品牌名称" clearable style="width: 160px" @keyup.enter.native="loadStockProducts" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="mini" icon="el-icon-search" @click="loadStockProducts">查询</el-button>
          <el-button size="mini" icon="el-icon-refresh" @click="resetPicker">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="pickerRows" size="mini" border height="380" @selection-change="pickerSelected = $event">
        <el-table-column type="selection" width="40" align="center" />
        <el-table-column label="商品编号" prop="productNo" width="130" />
        <el-table-column label="商品名称" prop="productName" min-width="150" :show-overflow-tooltip="true" />
        <el-table-column label="商品分类" prop="categoryName" width="110" />
        <el-table-column label="商品品牌" prop="brandName" width="110" />
        <el-table-column label="商品单位" prop="unitName" width="80" />
        <el-table-column label="可用库存数量" prop="availableQty" align="right" width="120" />
      </el-table>
      <div slot="footer">
        <el-button type="primary" @click="confirmPicker" :disabled="!pickerSelected.length">确 定</el-button>
        <el-button @click="pickerOpen = false">取 消</el-button>
      </div>
    </el-dialog>

    <!-- ========== 查看 ========== -->
    <el-dialog title="查看库存调拨单" :visible.sync="viewOpen" width="1100px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="viewData">
        <el-descriptions-item label="库存调拨单号">{{ viewData.transferNo }}</el-descriptions-item>
        <el-descriptions-item label="商品种类数">{{ viewData.kindCount }}</el-descriptions-item>
        <el-descriptions-item label="调出仓库">{{ viewData.outWarehouseNo }} / {{ viewData.outWarehouseName }}</el-descriptions-item>
        <el-descriptions-item label="调入仓库">{{ viewData.inWarehouseNo }} / {{ viewData.inWarehouseName }}</el-descriptions-item>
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
        <el-table-column label="商品单位" prop="unitName" width="80" />
        <el-table-column v-if="viewData && viewData.status !== '2'" label="可用库存数量" prop="availableQty" align="right" width="120" />
        <el-table-column label="调出数量" prop="outQty" align="right" width="100" />
        <el-table-column label="调入数量" prop="inQty" align="right" width="100" />
        <el-table-column label="备注" prop="remark" min-width="140" :show-overflow-tooltip="true" />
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
    </el-dialog>

    <!-- ========== 审核 ========== -->
    <el-dialog title="审核库存调拨单" :visible.sync="auditOpen" width="520px" append-to-body :close-on-click-modal="false">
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
  listStockTransfer, getStockTransfer, listStockProducts,
  addStockTransfer, updateStockTransfer, delStockTransfer,
  submitStockTransfer, auditStockTransfer
} from "@/api/stock/stocktransfer"
import { listWarehouse } from "@/api/basic/warehouse"

const VALUE_PATTERN = /^(?:0?\.\d{1,2}|[1-9]\d{0,7}(?:\.\d{1,2})?)$/

export default {
  name: "StockTransfer",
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
      pickerOpen: false,
      viewData: null,
      createTimeRange: [],
      auditTimeRange: [],
      selectedItemIdx: [],
      warehouseOptions: [],
      pickerRows: [],
      pickerSelected: [],
      pickerParams: { productKeyword: "", categoryName: "", brandName: "" },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        transferNo: undefined,
        outWarehouseName: undefined,
        inWarehouseName: undefined,
        status: undefined,
        createByName: undefined,
        auditByName: undefined
      },
      statusOptions: [
        { label: "未调拨",   value: "0" },
        { label: "待调拨",   value: "1" },
        { label: "已调拨",   value: "2" },
        { label: "无法调拨", value: "3" }
      ],
      form: this.emptyForm(),
      auditForm: { transferId: null, approved: true, reason: "" }
    }
  },
  created() {
    this.getList()
    this.loadWarehouses()
  },
  methods: {
    emptyForm() {
      return {
        transferId: undefined,
        outWarehouseId: null, outWarehouseNo: "", outWarehouseName: "",
        inWarehouseId: null, inWarehouseNo: "", inWarehouseName: "",
        items: [],
        logs: []
      }
    },
    loadWarehouses() {
      listWarehouse({ pageNum: 1, pageSize: 999, status: "0" }).then(resp => {
        this.warehouseOptions = resp.rows || []
      })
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
      if (params.auditByName) {
        params.params.auditByName = params.auditByName
        delete params.auditByName
      }
      listStockTransfer(params).then(resp => {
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
    canEdit(row) { return row && (row.status === "0" || row.status === "3") },
    canSubmit(row) { return row && (row.status === "0" || row.status === "3") },

    // ========== 新增 / 修改 ==========
    handleAdd() {
      this.form = this.emptyForm()
      this.title = "新增库存调拨单"
      this.open = true
    },
    handleUpdate(row) {
      getStockTransfer(row.transferId).then(resp => {
        const d = resp.data || {}
        this.form = {
          transferId: d.transferId,
          outWarehouseId: d.outWarehouseId, outWarehouseNo: d.outWarehouseNo, outWarehouseName: d.outWarehouseName,
          inWarehouseId: d.inWarehouseId, inWarehouseNo: d.inWarehouseNo, inWarehouseName: d.inWarehouseName,
          items: (d.items || []).map(it => ({ ...it })),
          logs: d.logs || []
        }
        this.title = "修改库存调拨单"
        this.open = true
      })
    },
    handleView(row) {
      getStockTransfer(row.transferId).then(resp => {
        this.viewData = resp.data || null
        this.viewOpen = true
      })
    },
    cancel() { this.open = false; this.form = this.emptyForm() },

    handleOutWarehouseChange() {
      // 切换调出仓库会使商品行的"可用库存"失真，直接清空
      if (this.form.items.length > 0) {
        this.form.items = []
        this.$modal.msgWarning("已切换调出仓库，请重新添加商品")
      }
    },

    // ========== 商品选择 ==========
    openProductPicker() {
      if (!this.form.outWarehouseId) {
        this.$modal.msgWarning("请先选择调出仓库")
        return
      }
      this.pickerParams = { productKeyword: "", categoryName: "", brandName: "" }
      this.pickerSelected = []
      this.pickerOpen = true
      this.loadStockProducts()
    },
    loadStockProducts() {
      listStockProducts({
        warehouseId: this.form.outWarehouseId,
        excludeTransferId: this.form.transferId,
        productKeyword: this.pickerParams.productKeyword,
        categoryName: this.pickerParams.categoryName,
        brandName: this.pickerParams.brandName
      }).then(resp => {
        const existIds = new Set((this.form.items || []).map(r => r.productId))
        this.pickerRows = (resp.data || []).filter(r => !existIds.has(r.productId))
      })
    },
    resetPicker() {
      this.pickerParams = { productKeyword: "", categoryName: "", brandName: "" }
      this.loadStockProducts()
    },
    confirmPicker() {
      const add = this.pickerSelected.map(r => ({
        productId: r.productId,
        productNo: r.productNo,
        productName: r.productName,
        categoryName: r.categoryName,
        brandName: r.brandName,
        unitName: r.unitName,
        availableQty: r.availableQty,
        outQty: null,
        remark: ""
      }))
      this.form.items = [...(this.form.items || []), ...add]
      this.pickerOpen = false
    },

    handleRemoveItems() {
      if (!this.selectedItemIdx.length) { this.$modal.msgWarning("请选择要删除的商品行"); return }
      const keep = this.form.items.filter((_, idx) => !this.selectedItemIdx.includes(idx))
      this.form.items = keep
      this.selectedItemIdx = []
    },

    validateForm() {
      if (!this.form.outWarehouseId) { this.$modal.msgError("调出仓库必填，请重新选择。"); return false }
      if (!this.form.inWarehouseId) { this.$modal.msgError("调入仓库必填，请重新选择。"); return false }
      if (this.form.outWarehouseId === this.form.inWarehouseId) {
        this.$modal.msgError("调入仓库不能与调出仓库相同，请重新选择。"); return false
      }
      if (!this.form.items.length) { this.$modal.msgError("商品列表至少存在一行，请重新选择。"); return false }
      for (const it of this.form.items) {
        if (it.outQty === null || it.outQty === "" || it.outQty === undefined) {
          this.$modal.msgError("调出数量必填，请重新输入。"); return false
        }
        if (!VALUE_PATTERN.test(String(it.outQty))) {
          this.$modal.msgError("调出数量输入有误，请重新输入。"); return false
        }
        const qty = Number(it.outQty)
        const avail = Number(it.availableQty) || 0
        if (qty > avail) {
          this.$modal.msgError(`商品【${it.productName}】调出数量超过可用库存，请重新输入。`); return false
        }
      }
      return true
    },
    submitForm() {
      if (!this.validateForm()) return
      const payload = {
        transferId: this.form.transferId,
        outWarehouseId: this.form.outWarehouseId,
        inWarehouseId: this.form.inWarehouseId,
        items: this.form.items.map(it => ({
          productId: it.productId,
          productNo: it.productNo,
          productName: it.productName,
          categoryName: it.categoryName,
          brandName: it.brandName,
          unitName: it.unitName,
          outQty: it.outQty,
          remark: it.remark
        }))
      }
      this.submitting = true
      const p = this.form.transferId ? updateStockTransfer(payload) : addStockTransfer(payload)
      p.then(() => {
        this.$modal.msgSuccess(this.form.transferId ? "修改成功" : "新增成功")
        this.open = false
        this.getList()
      }).finally(() => { this.submitting = false })
    },

    // ========== 删除 / 提交 / 审核 ==========
    handleDelete(row) {
      this.$modal.confirm(`确认删除库存调拨单【${row.transferNo}】吗？`).then(() => delStockTransfer(row.transferId))
        .then(() => { this.$modal.msgSuccess("删除成功"); this.getList() })
        .catch(() => {})
    },
    handleSubmit(row) {
      this.$modal.confirm(`确认提交库存调拨单【${row.transferNo}】吗？`).then(() => submitStockTransfer(row.transferId))
        .then(() => { this.$modal.msgSuccess("提交成功"); this.getList() })
        .catch(() => {})
    },
    handleAudit(row) {
      this.auditForm = { transferId: row.transferId, approved: true, reason: "" }
      this.auditOpen = true
    },
    submitAudit() {
      if (this.auditForm.approved === false && !(this.auditForm.reason || "").trim()) {
        this.$modal.msgError("审核拒绝原因必填，请重新输入。"); return
      }
      this.submitting = true
      auditStockTransfer(this.auditForm).then(() => {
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
