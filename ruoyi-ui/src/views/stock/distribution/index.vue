<template>
  <div class="app-container">
    <!-- ========== 查询区 ========== -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="80px">
      <el-form-item label="商品" prop="productNameOrNo">
        <el-input
          v-model="queryParams.productNameOrNo"
          placeholder="请输入商品编号/名称查询"
          clearable
          style="width: 220px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品分类" prop="categoryId">
        <el-select v-model="queryParams.categoryId" placeholder="请选择" clearable style="width: 160px">
          <el-option
            v-for="item in categoryOptions"
            :key="item.categoryId"
            :label="item.categoryName"
            :value="item.categoryId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="商品品牌" prop="brandId">
        <el-select v-model="queryParams.brandId" placeholder="请选择" clearable style="width: 160px">
          <el-option
            v-for="item in brandOptions"
            :key="item.brandId"
            :label="item.brandName"
            :value="item.brandId"
          />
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

    <!-- ========== 主列表 ========== -->
    <el-table v-loading="loading" :data="dataList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="商品编号" align="center" prop="productNo" width="160" />
      <el-table-column label="商品图片" align="center" width="90">
        <template slot-scope="scope">
          <el-image
            v-if="scope.row.imageUrl"
            :src="resolveUrl(scope.row.imageUrl)"
            :preview-src-list="[resolveUrl(scope.row.imageUrl)]"
            style="width: 50px; height: 50px; object-fit: cover"
            fit="cover"
          />
          <span v-else style="color: #bbb">—</span>
        </template>
      </el-table-column>
      <el-table-column label="商品名称" align="center" prop="productName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="商品分类" align="center" prop="categoryName" min-width="100" />
      <el-table-column label="商品品牌" align="center" prop="brandName" min-width="100" />
      <el-table-column label="商品单位" align="center" prop="unitName" min-width="80" />
      <el-table-column label="仓库" align="center" width="120">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleViewWarehouse(scope.row)"
            v-hasPermi="['stock:distribution:query']"
          >查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- ========== 查看仓库 弹窗 ========== -->
    <el-dialog
      title="查看仓库"
      :visible.sync="warehouseDialogVisible"
      width="720px"
      append-to-body
      :close-on-click-modal="false"
    >
      <div v-if="viewProduct" style="margin-bottom: 12px; color: #606266">
        <span style="margin-right: 16px">商品编号：{{ viewProduct.productNo }}</span>
        <span>商品名称：{{ viewProduct.productName }}</span>
      </div>
      <el-table
        v-loading="warehouseLoading"
        :data="warehouseList"
        show-summary
        :summary-method="warehouseSummary"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="仓库编号" align="center" prop="warehouseNo" width="120" />
        <el-table-column label="仓库名称" align="center" prop="warehouseName" :show-overflow-tooltip="true" min-width="160" />
        <el-table-column label="实际库存数量" align="right" prop="actualQty" min-width="130">
          <template slot-scope="scope">{{ formatQty(scope.row.actualQty) }}</template>
        </el-table-column>
        <el-table-column label="可用库存数量" align="right" prop="availableQty" min-width="130">
          <template slot-scope="scope">{{ formatQty(scope.row.availableQty) }}</template>
        </el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button @click="warehouseDialogVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listStockDistribution, listStockWarehouse, getStockFilterOptions } from "@/api/stock/distribution"

export default {
  name: "StockDistribution",
  data() {
    return {
      loading: false,
      total: 0,
      dataList: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        productNameOrNo: undefined,
        categoryId: undefined,
        brandId: undefined
      },
      categoryOptions: [],
      brandOptions: [],
      warehouseDialogVisible: false,
      warehouseLoading: false,
      warehouseList: [],
      viewProduct: null
    }
  },
  created() {
    this.loadFilterOptions()
    this.getList()
  },
  methods: {
    loadFilterOptions() {
      getStockFilterOptions().then(res => {
        const data = res.data || {}
        this.categoryOptions = data.categories || []
        this.brandOptions = data.brands || []
      })
    },
    getList() {
      this.loading = true
      listStockDistribution(this.queryParams).then(response => {
        this.dataList = response.rows || []
        this.total = response.total || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    handleViewWarehouse(row) {
      this.viewProduct = row
      this.warehouseDialogVisible = true
      this.warehouseLoading = true
      this.warehouseList = []
      listStockWarehouse(row.productId).then(response => {
        this.warehouseList = response.data || []
        this.warehouseLoading = false
      }).catch(() => {
        this.warehouseLoading = false
      })
    },
    warehouseSummary({ columns, data }) {
      const sums = []
      columns.forEach((col, idx) => {
        if (idx === 0) {
          sums[idx] = "合计"
          return
        }
        if (col.property === "actualQty" || col.property === "availableQty") {
          const total = (data || []).reduce((acc, row) => {
            const n = Number(row[col.property])
            return acc + (Number.isFinite(n) ? n : 0)
          }, 0)
          sums[idx] = this.formatQty(total)
        } else {
          sums[idx] = ""
        }
      })
      return sums
    },
    formatQty(value) {
      if (value === null || value === undefined || value === "") return "0"
      const num = Number(value)
      if (Number.isNaN(num)) return value
      if (Number.isInteger(num)) return String(num)
      return num.toFixed(2).replace(/\.?0+$/, "")
    },
    resolveUrl(url) {
      if (!url) return ""
      if (/^https?:\/\//i.test(url)) return url
      return process.env.VUE_APP_BASE_API + url
    }
  }
}
</script>
