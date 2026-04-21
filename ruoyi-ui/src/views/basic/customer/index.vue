<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="88px">
      <el-form-item label="客户" prop="customerName">
        <el-input
          v-model="queryParams.customerName"
          placeholder="请输入客户编号/名称查询"
          clearable
          style="width: 240px"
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

    <!-- 操作栏 -->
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
          v-hasPermi="['basic:customer:add']"
        >新增</el-button>
      </el-col>
    </el-row>

    <!-- 列表 -->
    <el-table v-loading="loading" :data="customerList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="客户编号" align="center" prop="customerNo" width="120" />
      <el-table-column label="客户名称" align="center" prop="customerName" :show-overflow-tooltip="true" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="170">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
            {{ scope.row.status === '0' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="220">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleView(scope.row)"
            v-hasPermi="['basic:customer:query']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['basic:customer:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleToggleStatus(scope.row)"
            v-hasPermi="['basic:customer:changeStatus']"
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

    <!-- 新增/修改/查看 客户对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="560px" append-to-body :close-on-click-modal="false">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" :disabled="mode === 'view'">
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="form.customerName" placeholder="请输入客户名称" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" placeholder="请输入联系人" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" maxlength="11" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="结账方式" prop="paymentMethod">
          <el-input v-model="form.paymentMethod" disabled />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button v-if="mode !== 'view'" type="primary" @click="submitForm">保 存</el-button>
        <el-button @click="cancel">{{ mode === 'view' ? '关 闭' : '取 消' }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCustomer, getCustomer, addCustomer, updateCustomer, changeCustomerStatus } from "@/api/basic/customer"

const TEXT_PATTERN = /^[\s\S]{1,16}$/
const PHONE_PATTERN = /^1\d{10}$/

export default {
  name: "Customer",
  data() {
    const validateCustomerName = (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        return callback(new Error("客户名称必填，请重新输入。"))
      }
      if (!TEXT_PATTERN.test(String(value))) {
        return callback(new Error("客户名称输入有误，请重新输入。"))
      }
      callback()
    }
    const validateContactPerson = (rule, value, callback) => {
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
      if (!PHONE_PATTERN.test(String(value).trim())) {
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
      customerList: [],
      title: "",
      open: false,
      // 'add' / 'edit' / 'view'
      mode: "add",
      createTimeRange: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        customerName: undefined,
        status: undefined
      },
      form: {},
      rules: {
        customerName:  [{ required: true, trigger: "blur", validator: validateCustomerName }],
        contactPerson: [{ required: true, trigger: "blur", validator: validateContactPerson }],
        contactPhone:  [{ required: true, trigger: "blur", validator: validateContactPhone }],
        address:       [{ required: true, trigger: "blur", validator: validateAddress }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询客户列表 */
    getList() {
      this.loading = true
      const params = { ...this.queryParams }
      params.params = {}
      if (this.createTimeRange && this.createTimeRange.length === 2) {
        params.params.beginCreateTime = this.createTimeRange[0] + " 00:00:00"
        params.params.endCreateTime = this.createTimeRange[1] + " 23:59:59"
      }
      listCustomer(params).then(response => {
        this.customerList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    /** 搜索按钮 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮 */
    resetQuery() {
      this.resetForm("queryForm")
      this.createTimeRange = []
      this.handleQuery()
    },
    /** 取消按钮 */
    cancel() {
      this.open = false
      this.reset()
    },
    /** 表单重置 */
    reset() {
      this.form = {
        customerId: undefined,
        customerName: undefined,
        contactPerson: undefined,
        contactPhone: undefined,
        address: undefined,
        paymentMethod: "付款发货"
      }
      this.resetForm("form")
    },
    /** 新增按钮 */
    handleAdd() {
      this.reset()
      this.mode = "add"
      this.title = "新增客户"
      this.open = true
    },
    /** 修改按钮 */
    handleUpdate(row) {
      this.reset()
      getCustomer(row.customerId).then(response => {
        const d = response.data
        this.form = {
          customerId: d.customerId,
          customerName: d.customerName,
          contactPerson: d.contactPerson,
          contactPhone: d.contactPhone,
          address: d.address,
          paymentMethod: d.paymentMethod || "付款发货"
        }
        this.mode = "edit"
        this.title = "修改客户"
        this.open = true
      })
    },
    /** 查看按钮 */
    handleView(row) {
      this.reset()
      getCustomer(row.customerId).then(response => {
        const d = response.data
        this.form = {
          customerId: d.customerId,
          customerName: d.customerName,
          contactPerson: d.contactPerson,
          contactPhone: d.contactPhone,
          address: d.address,
          paymentMethod: d.paymentMethod || "付款发货"
        }
        this.mode = "view"
        this.title = "查看客户"
        this.open = true
      })
    },
    /** 提交表单 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (!valid) return
        if (this.form.customerId != undefined) {
          updateCustomer(this.form).then(() => {
            this.$modal.msgSuccess("修改成功")
            this.open = false
            this.getList()
          })
        } else {
          addCustomer(this.form).then(() => {
            this.$modal.msgSuccess("新增成功")
            this.open = false
            this.getList()
          })
        }
      })
    },
    /** 启用/禁用切换 */
    handleToggleStatus(row) {
      const target = row.status === "0" ? "1" : "0"
      const action = target === "1" ? "禁用" : "启用"
      this.$modal.confirm(`确认"${action}"客户【${row.customerName}】吗？`).then(() => {
        return changeCustomerStatus(row.customerId, target)
      }).then(() => {
        row.status = target
        this.$modal.msgSuccess(`${action}成功`)
      }).catch(() => {})
    }
  }
}
</script>
