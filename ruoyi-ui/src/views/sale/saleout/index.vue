<template>
  <div class="app-container">
    <!-- ========== 查询区 ========== -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="110px">
      <el-form-item label="销售出库单号" prop="outNo">
        <el-input v-model="queryParams.outNo" placeholder="请输入销售出库单号查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="仓库" prop="warehouseName">
        <el-input v-model="queryParams.warehouseName" placeholder="请输入仓库编号/名称查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="客户" prop="customerName">
        <el-input v-model="queryParams.customerName" placeholder="请输入客户编号/名称查询" clearable style="width: 200px" @keyup.enter.native="handleQuery" />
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
        <el-button type="primary" plain size="mini" @click="handleAdd" v-hasPermi="['basic:saleout:add']">新增</el-button>
      </el-col>
    </el-row>

    <!-- ========== 列表 ========== -->
    <el-table v-loading="loading" :data="dataList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="销售出库单号" align="center" prop="outNo" width="200" />
      <el-table-column label="仓库编号" align="center" prop="warehouseNo" width="110" />
      <el-table-column label="仓库名称" align="center" prop="warehouseName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="客户编号" align="center" prop="customerNo" width="110" />
      <el-table-column label="客户名称" align="center" prop="customerName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="商品种类数" align="right" prop="kindCount" width="100" />
      <el-table-column label="销售结算总金额" align="right" prop="totalAmount" width="140">
        <template slot-scope="scope">{{ formatMoney(scope.row.totalAmount) }}</template>
      </el-table-column>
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
      <el-table-column label="操作" align="center" width="260" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)" v-hasPermi="['basic:saleout:query']">查看</el-button>
          <el-button v-if="canEdit(scope.row)" size="mini" type="text" @click="handleUpdate(scope.row)" v-hasPermi="['basic:saleout:edit']">修改</el-button>
          <el-button v-if="canSubmit(scope.row)" size="mini" type="text" @click="handleSubmit(scope.row)" v-hasPermi="['basic:saleout:submit']">提交</el-button>
          <el-button v-if="scope.row.status === '1'" size="mini" type="text" @click="handleAudit(scope.row)" v-hasPermi="['basic:saleout:audit']">审核</el-button>
          <el-button v-if="canEdit(scope.row)" size="mini" type="text" @click="handleDelete(scope.row)" v-hasPermi="['basic:saleout:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- ========== 新增 / 修改 对话框 ========== -->
    <el-dialog :title="title" :visible.sync="open" width="1100px" append-to-body :close-on-click-modal="false" @close="cancel">
      <el-form ref="form" :model="form" label-width="140px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="仓库名称" required>
              <el-input v-model="form.warehouseName" readonly placeholder="请选择仓库" @focus="openWarehousePicker" style="cursor: pointer">
                <el-button slot="append" icon="el-icon-search" @click="openWarehousePicker"></el-button>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户名称" required>
              <el-input v-model="form.customerName" readonly placeholder="请选择客户" @focus="openCustomerPicker" style="cursor: pointer">
                <el-button slot="append" icon="el-icon-search" @click="openCustomerPicker"></el-button>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">商品明细</el-divider>
        <div style="margin-bottom: 8px;">
          <el-button size="mini" type="primary" plain icon="el-icon-plus" :disabled="!form.warehouseId" @click="openProductPicker">新增</el-button>
          <el-button size="mini" type="danger" plain icon="el-icon-delete" :disabled="!form.warehouseId" @click="handleRemoveItems">删除</el-button>
          <span v-if="!form.warehouseId" style="margin-left:12px;color:#909399;">请先选择仓库</span>
        </div>
        <el-table :data="form.items" ref="itemTable" border @selection-change="selectedItemIdx = $event.map(r => form.items.indexOf(r))" size="mini"
                  :empty-text="'暂无数据'">
          <el-table-column type="selection" width="40" align="center" />
          <el-table-column label="序号" type="index" width="56" align="center" />
          <el-table-column label="商品编号" prop="productNo" width="120" />
          <el-table-column label="商品名称" prop="productName" min-width="160" :show-overflow-tooltip="true" />
          <el-table-column label="商品分类" prop="categoryName" width="110" />
          <el-table-column label="商品品牌" prop="brandName" width="110" />
          <el-table-column label="可用库存数量" prop="availableQty" align="right" width="120" />
          <el-table-column label="销售出库数量" width="130">
            <template slot-scope="scope">
              <el-input v-model="scope.row.qty" size="mini" placeholder="数量" clearable @input="recomputeAmount(scope.$index)" />
            </template>
          </el-table-column>
          <el-table-column label="商品单位" prop="unitName" width="90" />
          <el-table-column label="建议销售价（元）" align="right" width="140">
            <template slot-scope="scope">{{ formatMoney(scope.row.salePrice) }}</template>
          </el-table-column>
          <el-table-column label="实际销售价（元）" width="150">
            <template slot-scope="scope">
              <el-input v-model="scope.row.actualPrice" size="mini" placeholder="实际销售价" clearable @input="recomputeAmount(scope.$index)" />
            </template>
          </el-table-column>
          <el-table-column label="销售结算金额（元）" align="right" width="150">
            <template slot-scope="scope">{{ formatMoney(scope.row.amount) }}</template>
          </el-table-column>
        </el-table>
        <div style="text-align: right; padding: 8px 12px; font-weight: 600;">
          合计：{{ formatMoney(totalAmount) }}
        </div>

        <!-- 操作记录（修改时显示） -->
        <template v-if="form.outId && (form.logs || []).length">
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

    <!-- ========== 仓库选择 ========== -->
    <el-dialog title="选择仓库" :visible.sync="warehousePicker.visible" width="720px" append-to-body :close-on-click-modal="false">
      <el-form :inline="true" size="small">
        <el-form-item label="仓库编号"><el-input v-model="warehousePicker.query.warehouseNo" placeholder="请输入仓库编号查询" clearable style="width: 200px" /></el-form-item>
        <el-form-item label="仓库名称"><el-input v-model="warehousePicker.query.warehouseName" placeholder="请输入仓库名称查询" clearable style="width: 200px" /></el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="loadWarehouses(1)">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="warehousePicker.list" v-loading="warehousePicker.loading" height="320" size="mini" @row-click="(row) => warehousePicker.selected = row">
        <el-table-column width="50" align="center">
          <template slot-scope="scope">
            <el-radio v-model="warehousePicker.selectedId" :label="scope.row.warehouseId" @change="warehousePicker.selected = scope.row">&nbsp;</el-radio>
          </template>
        </el-table-column>
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="仓库编号" prop="warehouseNo" width="110" />
        <el-table-column label="仓库名称" prop="warehouseName" />
      </el-table>
      <pagination v-show="warehousePicker.total>0" :total="warehousePicker.total" :page.sync="warehousePicker.query.pageNum" :limit.sync="warehousePicker.query.pageSize" @pagination="loadWarehouses()" />
      <div slot="footer">
        <el-button type="primary" @click="confirmWarehouse">保 存</el-button>
        <el-button @click="warehousePicker.visible = false">取 消</el-button>
      </div>
    </el-dialog>

    <!-- ========== 客户选择 ========== -->
    <el-dialog title="选择客户" :visible.sync="customerPicker.visible" width="780px" append-to-body :close-on-click-modal="false">
      <el-form :inline="true" size="small">
        <el-form-item label="客户编号"><el-input v-model="customerPicker.query.customerNo" placeholder="请输入客户编号查询" clearable style="width: 200px" /></el-form-item>
        <el-form-item label="客户名称"><el-input v-model="customerPicker.query.customerName" placeholder="请输入客户名称查询" clearable style="width: 200px" /></el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="loadCustomers(1)">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="customerPicker.list" v-loading="customerPicker.loading" height="320" size="mini" @row-click="(row) => customerPicker.selected = row">
        <el-table-column width="50" align="center">
          <template slot-scope="scope">
            <el-radio v-model="customerPicker.selectedId" :label="scope.row.customerId" @change="customerPicker.selected = scope.row">&nbsp;</el-radio>
          </template>
        </el-table-column>
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="客户编号" prop="customerNo" width="120" />
        <el-table-column label="客户名称" prop="customerName" />
        <el-table-column label="联系人" prop="contactPerson" width="100" />
        <el-table-column label="联系电话" prop="contactPhone" width="130" />
      </el-table>
      <pagination v-show="customerPicker.total>0" :total="customerPicker.total" :page.sync="customerPicker.query.pageNum" :limit.sync="customerPicker.query.pageSize" @pagination="loadCustomers()" />
      <div slot="footer">
        <el-button type="primary" @click="confirmCustomer">保 存</el-button>
        <el-button @click="customerPicker.visible = false">取 消</el-button>
      </div>
    </el-dialog>

    <!-- ========== 商品选择 ========== -->
    <el-dialog title="选择商品" :visible.sync="productPicker.visible" width="960px" append-to-body :close-on-click-modal="false">
      <el-form :inline="true" size="small">
        <el-form-item label="商品">
          <el-input v-model="productPicker.query.keyword" placeholder="请输入商品编号/名称查询" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item label="商品分类">
          <el-select v-model="productPicker.query.categoryId" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="c in productPicker.categoryOptions" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品品牌">
          <el-select v-model="productPicker.query.brandId" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="b in productPicker.brandOptions" :key="b.brandId" :label="b.brandName" :value="b.brandId" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="loadStockProducts">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="productPicker.pageRows" v-loading="productPicker.loading" height="360" size="mini"
                @selection-change="rows => productPicker.selectedRows = rows">
        <el-table-column type="selection" width="40" align="center" :selectable="row => !isProductAlreadyAdded(row.productId)" />
        <el-table-column label="序号" type="index" width="60" align="center">
          <template slot-scope="scope">
            {{ (productPicker.query.pageNum - 1) * productPicker.query.pageSize + scope.$index + 1 }}
          </template>
        </el-table-column>
        <el-table-column label="商品编号" prop="productNo" width="120" />
        <el-table-column label="商品名称" prop="productName" min-width="160" :show-overflow-tooltip="true" />
        <el-table-column label="商品分类" prop="categoryName" width="120" />
        <el-table-column label="商品品牌" prop="brandName" width="120" />
        <el-table-column label="可用库存数量" prop="availableQty" align="right" width="120" />
        <el-table-column label="商品单位" prop="unitName" width="90" />
      </el-table>
      <pagination v-show="productPicker.total>0"
                  :total="productPicker.total"
                  :page.sync="productPicker.query.pageNum"
                  :limit.sync="productPicker.query.pageSize"
                  @pagination="repageProducts" />
      <div slot="footer">
        <el-button type="primary" @click="confirmProducts">保 存</el-button>
        <el-button @click="productPicker.visible = false">取 消</el-button>
      </div>
    </el-dialog>

    <!-- ========== 查看 ========== -->
    <el-dialog title="查看销售出库单" :visible.sync="viewOpen" width="960px" append-to-body :close-on-click-modal="false">
      <el-descriptions :column="2" border size="small" v-if="viewData">
        <el-descriptions-item label="销售出库单号">{{ viewData.outNo }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="statusTagType(viewData.status)">{{ statusLabel(viewData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="仓库名称">{{ viewData.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="客户名称">{{ viewData.customerName }}</el-descriptions-item>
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
        <el-table-column v-if="viewData && viewData.status !== '2'" label="可用库存数量" prop="availableQty" align="right" width="120" />
        <el-table-column label="销售出库数量" prop="qty" align="right" width="130" />
        <el-table-column label="商品单位" prop="unitName" width="90" />
        <el-table-column label="建议销售价（元）" align="right" width="140">
          <template slot-scope="scope">{{ formatMoney(scope.row.salePrice) }}</template>
        </el-table-column>
        <el-table-column label="实际销售价（元）" align="right" width="140">
          <template slot-scope="scope">{{ formatMoney(scope.row.actualPrice) }}</template>
        </el-table-column>
        <el-table-column label="销售结算金额（元）" align="right" width="150">
          <template slot-scope="scope">{{ formatMoney(scope.row.amount) }}</template>
        </el-table-column>
      </el-table>
      <div style="text-align: right; padding: 8px 12px; font-weight: 600;">
        合计：{{ formatMoney(viewData && viewData.totalAmount) }}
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
    <el-dialog title="审核销售出库单" :visible.sync="auditOpen" width="520px" append-to-body :close-on-click-modal="false">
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
import { listSaleOut, getSaleOut, addSaleOut, updateSaleOut, delSaleOut, submitSaleOut, auditSaleOut, listStockProducts } from "@/api/sale/saleout"
import { listWarehouse } from "@/api/basic/warehouse"
import { listCustomer } from "@/api/basic/customer"
import { listCategory } from "@/api/basic/category"
import { listBrand } from "@/api/basic/brand"

const VALUE_PATTERN = /^(?:0?\.\d{1,2}|[1-9]\d{0,7}(?:\.\d{1,2})?)$/

export default {
  name: "SaleOut",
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
        outNo: undefined,
        warehouseName: undefined,
        customerName: undefined,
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
      auditForm: { outId: null, approved: true, reason: "" },
      warehousePicker: { visible: false, loading: false, list: [], total: 0, selectedId: null, selected: null, query: { pageNum: 1, pageSize: 10, status: "0", warehouseNo: "", warehouseName: "" } },
      customerPicker:  { visible: false, loading: false, list: [], total: 0, selectedId: null, selected: null, query: { pageNum: 1, pageSize: 10, status: "0", customerNo: "", customerName: "" } },
      productPicker: {
        visible: false, loading: false,
        allRows: [], pageRows: [], total: 0, selectedRows: [],
        categoryOptions: [], brandOptions: [],
        query: { pageNum: 1, pageSize: 10, keyword: "", categoryId: null, brandId: null }
      }
    }
  },
  computed: {
    totalAmount() {
      return (this.form.items || []).reduce((acc, it) => acc + (Number(it.amount) || 0), 0)
    }
  },
  created() {
    this.getList()
  },
  methods: {
    emptyForm() {
      return {
        outId: undefined,
        warehouseId: null, warehouseNo: "", warehouseName: "",
        customerId: null, customerNo: "", customerName: "",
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
      listSaleOut(params).then(resp => {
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
      this.title = "新增销售出库单"
      this.open = true
    },
    handleUpdate(row) {
      getSaleOut(row.outId).then(resp => {
        const d = resp.data || {}
        this.form = {
          outId: d.outId,
          warehouseId: d.warehouseId, warehouseNo: d.warehouseNo, warehouseName: d.warehouseName,
          customerId: d.customerId, customerNo: d.customerNo, customerName: d.customerName,
          items: (d.items || []).map(it => ({ ...it })),
          logs: d.logs || []
        }
        this.title = "修改销售出库单"
        this.open = true
      })
    },
    handleView(row) {
      getSaleOut(row.outId).then(resp => {
        this.viewData = resp.data || null
        this.viewOpen = true
      })
    },
    cancel() { this.open = false; this.form = this.emptyForm() },

    handleRemoveItems() {
      if (!this.selectedItemIdx.length) { this.$modal.msgWarning("请选择要删除的商品行"); return }
      const keep = this.form.items.filter((_, idx) => !this.selectedItemIdx.includes(idx))
      this.form.items = keep
      this.selectedItemIdx = []
    },
    recomputeAmount(idx) {
      const it = this.form.items[idx]
      const qty = Number(it.qty), price = Number(it.actualPrice)
      if (qty > 0 && price > 0) {
        it.amount = Math.round(qty * price * 100) / 100
      } else {
        it.amount = null
      }
      this.$set(this.form.items, idx, { ...it })
    },

    validateForm() {
      if (!this.form.warehouseId) { this.$modal.msgError("仓库必填，请重新输入。"); return false }
      if (!this.form.customerId)  { this.$modal.msgError("客户必填，请重新输入。"); return false }
      if (!this.form.items.length) { this.$modal.msgError("商品列表至少存在一行，请新增行。"); return false }
      const pids = new Set()
      for (const it of this.form.items) {
        if (!it.productId || !it.productName) { this.$modal.msgError("商品名称必填，请重新输入。"); return false }
        if (pids.has(it.productId)) { this.$modal.msgError("商品重复，请重新选择。"); return false }
        pids.add(it.productId)
        if (it.qty === null || it.qty === "" || it.qty === undefined) { this.$modal.msgError("销售出库数量必填，请重新输入。"); return false }
        if (!VALUE_PATTERN.test(String(it.qty))) { this.$modal.msgError("销售出库数量输入有误，请重新输入。"); return false }
        const qty = Number(it.qty)
        const avail = Number(it.availableQty)
        if (Number.isFinite(avail) && qty > avail) {
          this.$modal.msgError("销售出库数量输入有误，请重新输入。"); return false
        }
        if (it.actualPrice === null || it.actualPrice === "" || it.actualPrice === undefined) { this.$modal.msgError("实际销售价（元）必填，请重新输入。"); return false }
        if (!VALUE_PATTERN.test(String(it.actualPrice))) { this.$modal.msgError("实际销售价（元）输入有误，请重新输入。"); return false }
      }
      return true
    },
    submitForm() {
      if (!this.validateForm()) return
      const payload = {
        outId: this.form.outId,
        warehouseId: this.form.warehouseId,
        customerId: this.form.customerId,
        items: this.form.items.map(it => ({
          productId: it.productId,
          qty: it.qty,
          actualPrice: it.actualPrice
        }))
      }
      this.submitting = true
      const p = this.form.outId ? updateSaleOut(payload) : addSaleOut(payload)
      p.then(() => {
        this.$modal.msgSuccess(this.form.outId ? "修改成功" : "新增成功")
        this.open = false
        this.getList()
      }).finally(() => { this.submitting = false })
    },

    // ========== 仓库选择 ==========
    openWarehousePicker() {
      this.warehousePicker.selectedId = this.form.warehouseId
      this.warehousePicker.selected = this.form.warehouseId ? { warehouseId: this.form.warehouseId, warehouseNo: this.form.warehouseNo, warehouseName: this.form.warehouseName } : null
      this.warehousePicker.visible = true
      this.loadWarehouses(1)
    },
    loadWarehouses(resetPage) {
      if (resetPage) this.warehousePicker.query.pageNum = 1
      this.warehousePicker.loading = true
      listWarehouse(this.warehousePicker.query).then(resp => {
        this.warehousePicker.list = resp.rows || []
        this.warehousePicker.total = resp.total || 0
      }).finally(() => { this.warehousePicker.loading = false })
    },
    confirmWarehouse() {
      if (!this.warehousePicker.selected) { this.$modal.msgWarning("请选择一个仓库"); return }
      const w = this.warehousePicker.selected
      if (this.form.warehouseId && this.form.warehouseId !== w.warehouseId && this.form.items.length) {
        this.$modal.confirm("切换仓库将清空已选商品，确认继续？").then(() => {
          this.form.warehouseId = w.warehouseId
          this.form.warehouseNo = w.warehouseNo
          this.form.warehouseName = w.warehouseName
          this.form.items = []
          this.warehousePicker.visible = false
        }).catch(() => {})
        return
      }
      this.form.warehouseId = w.warehouseId
      this.form.warehouseNo = w.warehouseNo
      this.form.warehouseName = w.warehouseName
      this.warehousePicker.visible = false
    },

    // ========== 客户选择 ==========
    openCustomerPicker() {
      this.customerPicker.selectedId = this.form.customerId
      this.customerPicker.selected = this.form.customerId ? { customerId: this.form.customerId, customerNo: this.form.customerNo, customerName: this.form.customerName } : null
      this.customerPicker.visible = true
      this.loadCustomers(1)
    },
    loadCustomers(resetPage) {
      if (resetPage) this.customerPicker.query.pageNum = 1
      this.customerPicker.loading = true
      listCustomer(this.customerPicker.query).then(resp => {
        this.customerPicker.list = resp.rows || []
        this.customerPicker.total = resp.total || 0
      }).finally(() => { this.customerPicker.loading = false })
    },
    confirmCustomer() {
      if (!this.customerPicker.selected) { this.$modal.msgWarning("请选择一个客户"); return }
      const c = this.customerPicker.selected
      this.form.customerId = c.customerId
      this.form.customerNo = c.customerNo
      this.form.customerName = c.customerName
      this.customerPicker.visible = false
    },

    // ========== 商品选择 ==========
    isProductAlreadyAdded(productId) {
      return (this.form.items || []).some(it => it.productId === productId)
    },
    openProductPicker() {
      if (!this.form.warehouseId) { this.$modal.msgWarning("请先选择仓库"); return }
      this.productPicker.query = { pageNum: 1, pageSize: 10, keyword: "", categoryId: null, brandId: null }
      this.productPicker.allRows = []
      this.productPicker.pageRows = []
      this.productPicker.total = 0
      this.productPicker.selectedRows = []
      this.productPicker.visible = true
      // 加载分类/品牌下拉选项（仅首次）
      if (!this.productPicker.categoryOptions.length) {
        listCategory({ pageSize: 1000 }).then(r => { this.productPicker.categoryOptions = r.rows || [] })
      }
      if (!this.productPicker.brandOptions.length) {
        listBrand({ pageSize: 1000 }).then(r => { this.productPicker.brandOptions = r.rows || [] })
      }
      this.loadStockProducts()
    },
    loadStockProducts() {
      this.productPicker.loading = true
      this.productPicker.query.pageNum = 1
      listStockProducts({
        warehouseId: this.form.warehouseId,
        keyword: (this.productPicker.query.keyword || "").trim() || undefined,
        categoryId: this.productPicker.query.categoryId || undefined,
        brandId: this.productPicker.query.brandId || undefined,
        excludeOutId: this.form.outId || undefined
      }).then(resp => {
        this.productPicker.allRows = resp.data || []
        this.productPicker.total = this.productPicker.allRows.length
        this.repageProducts()
      }).finally(() => { this.productPicker.loading = false })
    },
    repageProducts() {
      const q = this.productPicker.query
      const start = (q.pageNum - 1) * q.pageSize
      this.productPicker.pageRows = this.productPicker.allRows.slice(start, start + q.pageSize)
    },
    confirmProducts() {
      const rows = this.productPicker.selectedRows || []
      if (!rows.length) { this.$modal.msgWarning("请选择要新增的商品"); return }
      for (const p of rows) {
        if (this.isProductAlreadyAdded(p.productId)) continue
        this.form.items.push({
          productId: p.productId,
          productNo: p.productNo,
          productName: p.productName,
          categoryName: p.categoryName,
          brandName: p.brandName,
          unitName: p.unitName,
          availableQty: p.availableQty,
          salePrice: p.salePrice,
          qty: null,
          actualPrice: null,
          amount: null
        })
      }
      this.productPicker.visible = false
    },

    // ========== 删除 / 提交 / 审核 ==========
    handleDelete(row) {
      this.$modal.confirm(`确认删除销售出库单【${row.outNo}】吗？`).then(() => delSaleOut(row.outId))
        .then(() => { this.$modal.msgSuccess("删除成功"); this.getList() })
        .catch(() => {})
    },
    handleSubmit(row) {
      this.$modal.confirm(`确认提交销售出库单【${row.outNo}】吗？`).then(() => submitSaleOut(row.outId))
        .then(() => { this.$modal.msgSuccess("提交成功"); this.getList() })
        .catch(() => {})
    },
    handleAudit(row) {
      this.auditForm = { outId: row.outId, approved: true, reason: "" }
      this.auditOpen = true
    },
    submitAudit() {
      if (this.auditForm.approved === false && !(this.auditForm.reason || "").trim()) {
        this.$modal.msgError("审核拒绝原因必填，请重新输入。"); return
      }
      this.submitting = true
      auditSaleOut(this.auditForm).then(() => {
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
