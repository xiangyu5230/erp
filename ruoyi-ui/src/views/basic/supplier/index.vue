<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="88px">
      <el-form-item label="供应商" prop="supplierName">
        <el-input
          v-model="queryParams.supplierName"
          placeholder="请输入供应商编号/名称查询"
          clearable
          style="width: 220px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="创建时间">
        <el-date-picker
          v-model="createTimeRange"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="yyyy-MM-dd"
          clearable
          style="width: 240px"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
          <el-option label="启用" value="0" />
          <el-option label="禁用" value="1" />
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
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          size="mini"
          @click="handleAdd"
          v-hasPermi="['basic:supplier:add']"
        >新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="supplierList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="供应商编号" align="center" prop="supplierNo" width="120" />
      <el-table-column label="供应商名称" align="center" prop="supplierName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
            {{ scope.row.status === '0' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleView(scope.row)"
            v-hasPermi="['basic:supplier:query']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['basic:supplier:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleToggleStatus(scope.row)"
            v-hasPermi="['basic:supplier:changeStatus']"
          >{{ scope.row.status === '0' ? '禁用' : '启用' }}</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 新增或修改供应商对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="560px" append-to-body :close-on-click-modal="false" @close="cancel">
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="供应商名称" prop="supplierName">
          <el-input v-model="form.supplierName" placeholder="请输入供应商名称" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" maxlength="11" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="结账方式" prop="payType">
          <el-input v-model="form.payType" disabled />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">保 存</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 查看供应商对话框 -->
    <el-dialog title="查看供应商" :visible.sync="viewOpen" width="560px" append-to-body>
      <el-form :model="viewForm" label-width="110px">
        <el-form-item label="供应商名称">
          <span>{{ viewForm.supplierName }}</span>
        </el-form-item>
        <el-form-item label="联系人">
          <span>{{ viewForm.contactName }}</span>
        </el-form-item>
        <el-form-item label="联系电话">
          <span>{{ viewForm.contactPhone }}</span>
        </el-form-item>
        <el-form-item label="地址">
          <span>{{ viewForm.address }}</span>
        </el-form-item>
        <el-form-item label="结账方式">
          <span>{{ viewForm.payType }}</span>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { listSupplier, getSupplier, addSupplier, updateSupplier, changeSupplierStatus } from "@/api/basic/supplier"

const TEXT_PATTERN = /^[\s\S]{1,16}$/
const PHONE_PATTERN = /^1\d{10}$/

export default {
  name: "Supplier",
  data() {
    const validateSupplierName = (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        return callback(new Error("供应商名称必填，请重新输入。"))
      }
      if (!TEXT_PATTERN.test(String(value))) {
        return callback(new Error("供应商名称输入有误，请重新输入。"))
      }
      callback()
    }
    const validateContactName = (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        return callback(new Error("联系人必填，请重新输入。"))
      }
      if (!TEXT_PATTERN.test(String(value))) {
        return callback(new Error("联系人输入有误，请重新输入。"))
      }
      callback()
    }
    const validateContactPhone = (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        return callback(new Error("联系电话必填，请重新输入。"))
      }
      if (!PHONE_PATTERN.test(String(value))) {
        return callback(new Error("联系电话输入有误，请重新输入。"))
      }
      callback()
    }
    const validateAddress = (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        return callback(new Error("地址必填，请重新输入。"))
      }
      if (!TEXT_PATTERN.test(String(value))) {
        return callback(new Error("地址输入有误，请重新输入。"))
      }
      callback()
    }
    return {
      loading: true,
      total: 0,
      supplierList: [],
      title: "",
      open: false,
      viewOpen: false,
      createTimeRange: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        supplierName: undefined,
        status: undefined
      },
      form: {},
      viewForm: {},
      rules: {
        supplierName: [{ required: true, trigger: "blur", validator: validateSupplierName }],
        contactName: [{ required: true, trigger: "blur", validator: validateContactName }],
        contactPhone: [{ required: true, trigger: "blur", validator: validateContactPhone }],
        address: [{ required: true, trigger: "blur", validator: validateAddress }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      const params = { ...this.queryParams }
      params.params = {}
      if (this.createTimeRange && this.createTimeRange.length === 2) {
        params.params.beginCreateTime = this.createTimeRange[0] + " 00:00:00"
        params.params.endCreateTime = this.createTimeRange[1] + " 23:59:59"
      }
      listSupplier(params).then(response => {
        this.supplierList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm("queryForm")
      this.createTimeRange = []
      this.handleQuery()
    },
    reset() {
      this.form = {
        supplierId: undefined,
        supplierName: undefined,
        contactName: undefined,
        contactPhone: undefined,
        address: undefined,
        payType: "货到付款"
      }
      this.resetForm("form")
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "新增供应商"
    },
    handleUpdate(row) {
      this.reset()
      getSupplier(row.supplierId).then(response => {
        this.form = {
          supplierId: response.data.supplierId,
          supplierName: response.data.supplierName,
          contactName: response.data.contactName,
          contactPhone: response.data.contactPhone,
          address: response.data.address,
          payType: response.data.payType || "货到付款"
        }
        this.open = true
        this.title = "修改供应商"
      })
    },
    handleView(row) {
      getSupplier(row.supplierId).then(response => {
        this.viewForm = response.data || {}
        this.viewOpen = true
      })
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.supplierId != undefined) {
            updateSupplier(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addSupplier(this.form).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    handleToggleStatus(row) {
      const target = row.status === "0" ? "1" : "0"
      const action = target === "1" ? "禁用" : "启用"
      this.$modal.confirm(`确认"${action}"供应商【${row.supplierName}】吗？`).then(() => {
        return changeSupplierStatus(row.supplierId, target)
      }).then(() => {
        row.status = target
        this.$modal.msgSuccess(`${action}成功`)
      }).catch(() => {})
    }
  }
}
</script>
