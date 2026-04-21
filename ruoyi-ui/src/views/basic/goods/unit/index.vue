<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="88px">
      <el-form-item label="单位名称" prop="unitName">
        <el-input
          v-model="queryParams.unitName"
          placeholder="请输入商品单位名称查询"
          clearable
          maxlength="16"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable>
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
          v-hasPermi="['basic:unit:add']"
        >新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="unitList">
      <el-table-column label="序号" type="index" width="80" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="单位名称" align="center" prop="unitName" :show-overflow-tooltip="true" />
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
            {{ scope.row.status === '0' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['basic:unit:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleToggleStatus(scope.row)"
            v-hasPermi="['basic:unit:changeStatus']"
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

    <!-- 新增或修改商品单位对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body :close-on-click-modal="false">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="单位名称" prop="unitName">
          <el-input v-model="form.unitName" placeholder="请输入商品单位名称" maxlength="16" show-word-limit />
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
import { listUnit, getUnit, addUnit, updateUnit, changeUnitStatus } from "@/api/basic/unit"

const NAME_PATTERN = /^\S{1,16}$/

export default {
  name: "Unit",
  data() {
    const validateUnitName = (rule, value, callback) => {
      if (!value || !value.trim()) {
        return callback(new Error("商品单位名称必填，请重新输入。"))
      }
      if (!NAME_PATTERN.test(value)) {
        return callback(new Error("商品单位名称输入有误，请重新输入。"))
      }
      callback()
    }
    return {
      loading: true,
      total: 0,
      unitList: [],
      title: "",
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        unitName: undefined,
        status: undefined
      },
      form: {},
      rules: {
        unitName: [{ required: true, trigger: "blur", validator: validateUnitName }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询商品单位列表 */
    getList() {
      this.loading = true
      listUnit(this.queryParams).then(response => {
        this.unitList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        unitId: undefined,
        unitName: undefined,
        status: "0"
      }
      this.resetForm("form")
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "新增商品单位"
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      getUnit(row.unitId).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改商品单位"
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.unitId != undefined) {
            updateUnit(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addUnit(this.form).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 启用/禁用状态切换 */
    handleToggleStatus(row) {
      const target = row.status === '0' ? '1' : '0'
      const action = target === '1' ? '禁用' : '启用'
      this.$modal.confirm(`确认"${action}"商品单位【${row.unitName}】吗？`).then(() => {
        return changeUnitStatus(row.unitId, target)
      }).then(() => {
        row.status = target
        this.$modal.msgSuccess(`${action}成功`)
      }).catch(() => {})
    }
  }
}
</script>
