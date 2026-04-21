<template>
  <div class="app-container">
    <!-- ========== 查询区 ========== -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="88px">
      <el-form-item label="单号" prop="settleNo">
        <el-input v-model="queryParams.settleNo" placeholder="请输入支出结算单号查询" clearable style="width: 220px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="单据类型" prop="docType">
        <el-select v-model="queryParams.docType" placeholder="请选择" clearable style="width: 160px">
          <el-option v-for="it in docTypeOptions" :key="it.value" :label="it.label" :value="it.value" />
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
      <el-table-column label="支出结算单号" align="center" prop="settleNo" width="220" />
      <el-table-column label="单据类型" align="center" prop="docType" width="120">
        <template slot-scope="scope">
          <el-tag :type="docTypeTagType(scope.row.docType)">{{ docTypeLabel(scope.row.docType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="金额（元）" align="right" prop="amount" width="160">
        <template slot-scope="scope">{{ formatMoney(scope.row.amount) }}</template>
      </el-table-column>
      <el-table-column label="关联单据号" align="center" prop="sourceDocNo" min-width="200" />
      <el-table-column label="操作" align="center" width="140" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)" v-hasPermi="['settlement:paymentsettle:query']">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- ========== 查看支出结算单 ========== -->
    <el-dialog title="查看支出结算单" :visible.sync="viewOpen" width="720px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="viewData">
        <el-descriptions-item label="支出结算单号">{{ viewData.settleNo }}</el-descriptions-item>
        <el-descriptions-item label="单据类型">
          <el-tag :type="docTypeTagType(viewData.docType)">{{ docTypeLabel(viewData.docType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="涉及金额（元）">{{ formatMoney(viewData.amount) }}</el-descriptions-item>
        <el-descriptions-item label="关联单据号">
          <span style="margin-right: 8px;">{{ viewData.sourceDocNo || '-' }}</span>
          <el-button v-if="canViewSource(viewData)" size="mini" type="text" icon="el-icon-view" @click="handleViewSource(viewData)">查看详情</el-button>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- ========== 查看采购入库单（只读） ========== -->
    <el-dialog title="查看采购入库单" :visible.sync="purchaseInViewOpen" width="960px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="purchaseInData">
        <el-descriptions-item label="采购入库单号">{{ purchaseInData.inNo }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag type="success">审核通过</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="仓库名称">{{ purchaseInData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="供应商名称">{{ purchaseInData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="发起人">{{ purchaseInData.createByName || purchaseInData.createBy }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ parseTime(purchaseInData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ purchaseInData.auditByName || purchaseInData.auditBy }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ parseTime(purchaseInData.auditTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">商品明细</el-divider>
      <el-table :data="(purchaseInData && purchaseInData.items) || []" size="mini" border>
        <el-table-column label="序号" type="index" width="56" align="center" />
        <el-table-column label="商品编号" prop="productNo" width="120" />
        <el-table-column label="商品名称" prop="productName" min-width="160" />
        <el-table-column label="商品分类" prop="categoryName" width="110" />
        <el-table-column label="商品品牌" prop="brandName" width="110" />
        <el-table-column label="采购入库数量" prop="qty" align="right" width="130" />
        <el-table-column label="商品单位" prop="unitName" width="90" />
        <el-table-column label="建议采购价（元）" align="right" width="140">
          <template slot-scope="scope">{{ formatMoney(scope.row.purchasePrice) }}</template>
        </el-table-column>
        <el-table-column label="实际采购价（元）" align="right" width="140">
          <template slot-scope="scope">{{ formatMoney(scope.row.actualPrice) }}</template>
        </el-table-column>
        <el-table-column label="采购结算金额（元）" align="right" width="150">
          <template slot-scope="scope">{{ formatMoney(scope.row.amount) }}</template>
        </el-table-column>
      </el-table>
      <div style="text-align: right; padding: 8px 12px; font-weight: 600;">
        合计：{{ formatMoney(purchaseInData && purchaseInData.totalAmount) }}
      </div>
      <template v-if="purchaseInData && (purchaseInData.logs || []).length">
        <el-divider content-position="left">操作记录</el-divider>
        <el-timeline>
          <el-timeline-item v-for="lg in purchaseInData.logs" :key="lg.logId" :timestamp="parseTime(lg.createTime)" placement="top">
            <div><b>{{ lg.actionText }}</b>（{{ lg.operatorName || lg.operator }}）</div>
            <div v-if="lg.reason" style="color: #f56c6c; margin-top: 4px;">拒绝原因：{{ lg.reason }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { listPaymentSettle, getPaymentSettle } from "@/api/settlement/paymentsettle"
import { getPurchaseIn } from "@/api/purchase/purchasein"

export default {
  name: "PaymentSettle",
  data() {
    return {
      loading: false,
      total: 0,
      dataList: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleNo: undefined,
        docType: undefined
      },
      docTypeOptions: [
        { value: '0', label: '采入支出' },
        { value: '1', label: '销退支出' },
        { value: '2', label: '其他支出' }
      ],
      viewOpen: false,
      viewData: null,
      purchaseInViewOpen: false,
      purchaseInData: null
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listPaymentSettle(this.queryParams).then(res => {
        this.dataList = res.rows || []
        this.total = res.total || 0
        this.loading = false
      }).catch(() => { this.loading = false })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.$refs.queryForm && this.$refs.queryForm.resetFields()
      this.queryParams.settleNo = undefined
      this.queryParams.docType = undefined
      this.handleQuery()
    },
    handleView(row) {
      getPaymentSettle(row.settleId).then(res => {
        this.viewData = res.data || row
        this.viewOpen = true
      })
    },
    canViewSource(row) {
      if (!row) return false
      // 目前仅"采入支出"有源单查看入口；销退/其他支出暂无来源页
      return row.docType === '0' && row.sourceDocId
    },
    handleViewSource(row) {
      if (!row) return
      if (row.docType === '0') {
        getPurchaseIn(row.sourceDocId).then(res => {
          this.purchaseInData = res.data
          this.purchaseInViewOpen = true
        })
      } else {
        this.$message.info('该单据类型暂无来源单据可查看。')
      }
    },
    docTypeLabel(v) {
      const it = this.docTypeOptions.find(o => o.value === v)
      return it ? it.label : '-'
    },
    docTypeTagType(v) {
      if (v === '0') return 'primary'
      if (v === '1') return 'warning'
      return 'info'
    },
    formatMoney(v) {
      if (v === null || v === undefined || v === '') return '-'
      const n = Number(v)
      if (isNaN(n)) return v
      return n.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
    }
  }
}
</script>
