<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="88px">
      <el-form-item label="仓库" prop="warehouseName">
        <el-input
          v-model="queryParams.warehouseName"
          placeholder="请输入仓库编号/名称查询"
          clearable
          style="width: 220px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="仓库专员" prop="keeperUserName">
        <el-input
          v-model="queryParams.keeperUserName"
          placeholder="请输入仓库专员查询"
          clearable
          style="width: 200px"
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
          v-hasPermi="['basic:warehouse:add']"
        >新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="warehouseList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="仓库编号" align="center" prop="warehouseNo" width="110" />
      <el-table-column label="仓库名称" align="center" prop="warehouseName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="仓库专员" align="center" prop="keeperUserName" width="120" />
      <el-table-column label="联系电话" align="center" prop="contactPhone" width="130" />
      <el-table-column label="地址" align="center" prop="address" :show-overflow-tooltip="true" min-width="160" />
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
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['basic:warehouse:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleToggleStatus(scope.row)"
            v-hasPermi="['basic:warehouse:changeStatus']"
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

    <!-- 新增或修改仓库对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="560px" append-to-body :close-on-click-modal="false" @close="cancel">
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="仓库名称" prop="warehouseName">
          <el-input v-model="form.warehouseName" placeholder="请输入仓库名称" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="仓库专员" prop="keeperUserId">
          <el-select v-model="form.keeperUserId" placeholder="请选择仓库专员" filterable style="width: 100%">
            <el-option
              v-for="item in keeperOptions"
              :key="item.userId"
              :label="(item.nickName || item.userName) + (item.phonenumber ? ('（' + item.phonenumber + '）') : '')"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" maxlength="11" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" maxlength="16" show-word-limit />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">保 存</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listWarehouse,
  getWarehouse,
  addWarehouse,
  updateWarehouse,
  changeWarehouseStatus,
  listKeeperOptions
} from "@/api/basic/warehouse"

const TEXT_PATTERN = /^[\s\S]{1,16}$/
const PHONE_PATTERN = /^1\d{10}$/

export default {
  name: "Warehouse",
  data() {
    const validateWarehouseName = (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        return callback(new Error("仓库名称必填，请重新输入。"))
      }
      if (!TEXT_PATTERN.test(String(value))) {
        return callback(new Error("仓库名称输入有误，请重新输入。"))
      }
      callback()
    }
    const validateKeeper = (rule, value, callback) => {
      if (value === undefined || value === null || value === "") {
        return callback(new Error("仓库管理员必填，请重新输入。"))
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
      warehouseList: [],
      title: "",
      open: false,
      createTimeRange: [],
      keeperOptions: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseName: undefined,
        keeperUserName: undefined,
        status: undefined
      },
      form: {},
      rules: {
        warehouseName: [{ required: true, trigger: "blur", validator: validateWarehouseName }],
        keeperUserId: [{ required: true, trigger: "change", validator: validateKeeper }],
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
      listWarehouse(params).then(response => {
        this.warehouseList = response.rows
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
        warehouseId: undefined,
        warehouseName: undefined,
        keeperUserId: undefined,
        contactPhone: undefined,
        address: undefined
      }
      this.resetForm("form")
    },
    cancel() {
      this.open = false
      this.reset()
    },
    loadKeeperOptions(excludeWarehouseId, currentKeeper) {
      return listKeeperOptions(excludeWarehouseId).then(response => {
        const list = response.data || []
        // 确保当前选中的专员一定在下拉中（例如其已被停用时仍可看到原值）
        if (currentKeeper && currentKeeper.userId
            && !list.some(u => u.userId === currentKeeper.userId)) {
          list.unshift(currentKeeper)
        }
        this.keeperOptions = list
      })
    },
    handleAdd() {
      this.reset()
      this.loadKeeperOptions().then(() => {
        this.open = true
        this.title = "新增仓库"
      })
    },
    handleUpdate(row) {
      this.reset()
      getWarehouse(row.warehouseId).then(response => {
        const data = response.data || {}
        const currentKeeper = data.keeperUserId ? {
          userId: data.keeperUserId,
          userName: data.keeperUserName,
          nickName: data.keeperUserName
        } : null
        return this.loadKeeperOptions(data.warehouseId, currentKeeper).then(() => {
          this.form = {
            warehouseId: data.warehouseId,
            warehouseName: data.warehouseName,
            keeperUserId: data.keeperUserId,
            contactPhone: data.contactPhone,
            address: data.address
          }
          this.open = true
          this.title = "修改仓库"
        })
      })
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.warehouseId != undefined) {
            updateWarehouse(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addWarehouse(this.form).then(() => {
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
      this.$modal.confirm(`确认"${action}"仓库【${row.warehouseName}】吗？`).then(() => {
        return changeWarehouseStatus(row.warehouseId, target)
      }).then(() => {
        row.status = target
        this.$modal.msgSuccess(`${action}成功`)
      }).catch(() => {})
    }
  }
}
</script>
