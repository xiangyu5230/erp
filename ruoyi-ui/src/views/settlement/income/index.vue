<template>
  <div class="app-container">
    <!-- ========== 查询区 ========== -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="110px">
      <el-form-item label="收入结算单号" prop="settlementNo">
        <el-input v-model="queryParams.settlementNo" placeholder="请输入收入结算单号查询" clearable style="width: 220px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="单据类型" prop="billType">
        <el-select v-model="queryParams.billType" placeholder="请选择" clearable style="width: 160px">
          <el-option v-for="it in billTypeOptions" :key="it.value" :label="it.label" :value="it.value" />
        </el-select>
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
      <el-table-column label="收入结算单号" align="center" prop="settlementNo" width="220" />
      <el-table-column label="单据类型" align="center" prop="billType" width="120">
        <template slot-scope="scope">{{ billTypeLabel(scope.row.billType) }}</template>
      </el-table-column>
      <el-table-column label="金额（元）" align="right" prop="amount" width="160">
        <template slot-scope="scope">{{ formatMoney(scope.row.amount) }}</template>
      </el-table-column>
      <el-table-column label="关联单据号" align="center" prop="relatedBillNo" min-width="200" />
      <el-table-column label="操作" align="center" width="120" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)" v-hasPermi="['settlement:income:query']">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- ========== 查看 收入结算单 ========== -->
    <el-dialog title="查看收入结算单" :visible.sync="viewOpen" width="720px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="viewData">
        <el-descriptions-item label="收入结算单号">{{ viewData.settlementNo }}</el-descriptions-item>
        <el-descriptions-item label="单据类型">{{ billTypeLabel(viewData.billType) }}</el-descriptions-item>
        <el-descriptions-item label="涉及金额（元）">{{ formatMoney(viewData.amount) }}</el-descriptions-item>
        <el-descriptions-item label="关联单据号">
          <span>{{ viewData.relatedBillNo }}</span>
          <el-button type="text" size="mini" style="margin-left: 8px;" @click="handleViewRelated">查看详情</el-button>
        </el-descriptions-item>
      </el-descriptions>
      <div slot="footer">
        <el-button @click="viewOpen = false">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- ========== 嵌套：查看采购退货单 ========== -->
    <el-dialog title="查看采购退货单" :visible.sync="returnViewOpen" width="1100px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="returnViewData">
        <el-descriptions-item label="采购退货单号">{{ returnViewData.returnNo }}</el-descriptions-item>
        <el-descriptions-item label="关联采购入库单号">{{ returnViewData.inNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库名称">{{ returnViewData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="供应商名称">{{ returnViewData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="returnStatusTagType(returnViewData.status)">{{ returnStatusLabel(returnViewData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发起人">{{ returnViewData.createByName || returnViewData.createBy }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ parseTime(returnViewData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ returnViewData.auditByName || returnViewData.auditBy }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ parseTime(returnViewData.auditTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">商品明细</el-divider>
      <el-table :data="(returnViewData && returnViewData.items) || []" size="mini" border>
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
        <el-table-column label="采退数量" prop="returnQty" align="right" width="100" />
        <el-table-column label="采退金额（元）" align="right" width="140">
          <template slot-scope="scope">{{ formatMoney(scope.row.returnAmount) }}</template>
        </el-table-column>
      </el-table>
      <div style="text-align: right; padding: 8px 12px; font-weight: 600;" v-if="returnViewData">
        合计：采购结算金额 {{ formatMoney(returnPurchaseTotal) }}　采退金额 {{ formatMoney(returnViewData.totalReturnAmount) }}
      </div>
      <template v-if="returnViewData && (returnViewData.logs || []).length">
        <el-divider content-position="left">操作记录</el-divider>
        <el-timeline>
          <el-timeline-item v-for="lg in returnViewData.logs" :key="lg.logId" :timestamp="parseTime(lg.createTime)" placement="top">
            <div><b>{{ lg.actionText }}</b>（{{ lg.operatorName || lg.operator }}）</div>
            <div v-if="lg.reason" style="color: #f56c6c; margin-top: 4px;">拒绝原因：{{ lg.reason }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
      <div slot="footer">
        <el-button @click="returnViewOpen = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listIncomeSettlement, getIncomeSettlement } from "@/api/settlement/income"
import { getPurchaseReturn } from "@/api/purchase/purchasereturn"

export default {
  name: "IncomeSettlement",
  data() {
    return {
      loading: false,
      total: 0,
      dataList: [],
      viewOpen: false,
      viewData: null,
      returnViewOpen: false,
      returnViewData: null,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settlementNo: undefined,
        billType: undefined
      },
      billTypeOptions: [
        { label: "销出收入", value: "sales_out" },
        { label: "采退收入", value: "purchase_return" }
      ]
    }
  },
  computed: {
    returnPurchaseTotal() {
      return (this.returnViewData && this.returnViewData.items || []).reduce((acc, it) => acc + (Number(it.purchaseAmount) || 0), 0)
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listIncomeSettlement(this.queryParams).then(res => {
        this.dataList = res.rows || []
        this.total = res.total || 0
      }).finally(() => { this.loading = false })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.$refs.queryForm && this.$refs.queryForm.resetFields()
      this.queryParams.settlementNo = undefined
      this.queryParams.billType = undefined
      this.handleQuery()
    },
    billTypeLabel(t) {
      const it = this.billTypeOptions.find(x => x.value === t)
      return it ? it.label : (t || "")
    },
    formatMoney(v) {
      if (v === null || v === undefined || v === "") return ""
      const n = Number(v); if (Number.isNaN(n)) return v
      return n.toFixed(2)
    },
    returnStatusLabel(s) {
      const map = { "0": "待提交", "1": "待审核", "2": "审核通过", "3": "审核拒绝" }
      return map[s] || s
    },
    returnStatusTagType(s) {
      return s === "0" ? "info" : s === "1" ? "warning" : s === "2" ? "success" : "danger"
    },

    handleView(row) {
      getIncomeSettlement(row.settlementId).then(res => {
        this.viewData = res.data
        this.viewOpen = true
      })
    },
    handleViewRelated() {
      if (!this.viewData) return
      if (this.viewData.billType === "purchase_return") {
        getPurchaseReturn(this.viewData.relatedBillId).then(res => {
          this.returnViewData = res.data
          this.returnViewOpen = true
        })
      } else if (this.viewData.billType === "sales_out") {
        this.$modal.msgInfo("销售出库模块待上线")
      }
    }
  }
}
</script>
