<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="88px">
      <el-form-item label="商品" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品编号/名称查询"
          clearable
          style="width: 220px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品分类" prop="categoryId">
        <el-select v-model="queryParams.categoryId" placeholder="请选择" clearable style="width: 160px">
          <el-option v-for="item in allCategoryOptions" :key="item.categoryId" :label="item.categoryName" :value="item.categoryId" />
        </el-select>
      </el-form-item>
      <el-form-item label="商品品牌" prop="brandId">
        <el-select v-model="queryParams.brandId" placeholder="请选择" clearable style="width: 160px">
          <el-option v-for="item in allBrandOptions" :key="item.brandId" :label="item.brandName" :value="item.brandId" />
        </el-select>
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
      <el-form-item label="修改时间">
        <el-date-picker
          v-model="updateTimeRange"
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
          v-hasPermi="['basic:product:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="el-icon-upload2"
          size="mini"
          @click="handleImport"
          v-hasPermi="['basic:product:import']"
        >批量导入</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="productList">
      <el-table-column label="序号" type="index" width="60" align="center">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="商品编号" align="center" prop="productNo" width="140" />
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
      <el-table-column label="商品名称" align="center" prop="productName" :show-overflow-tooltip="true" min-width="120" />
      <el-table-column label="商品分类" align="center" prop="categoryName" min-width="100" />
      <el-table-column label="商品品牌" align="center" prop="brandName" min-width="100" />
      <el-table-column label="商品单位" align="center" prop="unitName" min-width="80" />
      <el-table-column label="建议采购价（元）" align="right" prop="purchasePrice" min-width="140">
        <template slot-scope="scope">{{ formatPrice(scope.row.purchasePrice) }}</template>
      </el-table-column>
      <el-table-column label="建议销售价（元）" align="right" prop="salePrice" min-width="140">
        <template slot-scope="scope">{{ formatPrice(scope.row.salePrice) }}</template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="修改时间" align="center" prop="updateTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updateTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
            {{ scope.row.status === '0' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="140" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['basic:product:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleToggleStatus(scope.row)"
            v-hasPermi="['basic:product:changeStatus']"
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

    <!-- 新增或修改商品对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="620px" append-to-body :close-on-click-modal="false" @close="cancel">
      <el-form ref="form" :model="form" :rules="rules" label-width="140px">
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" maxlength="16" show-word-limit />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in enabledCategoryOptions" :key="item.categoryId" :label="item.categoryName" :value="item.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品品牌" prop="brandId">
          <el-select v-model="form.brandId" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in enabledBrandOptions" :key="item.brandId" :label="item.brandName" :value="item.brandId" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品单位" prop="unitId">
          <el-select v-model="form.unitId" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in enabledUnitOptions" :key="item.unitId" :label="item.unitName" :value="item.unitId" />
          </el-select>
        </el-form-item>
        <el-form-item label="建议采购价（元）" prop="purchasePrice">
          <el-input v-model="form.purchasePrice" placeholder="请输入建议采购价" />
        </el-form-item>
        <el-form-item label="建议销售价（元）" prop="salePrice">
          <el-input v-model="form.salePrice" placeholder="请输入建议销售价" />
        </el-form-item>
        <el-form-item label="图片">
          <div class="single-image-upload">
            <div v-if="form.imageUrl" class="thumbnail-wrap" @mouseenter="hoverImage = true" @mouseleave="hoverImage = false">
              <img :src="resolveUrl(form.imageUrl)" class="thumbnail" />
              <div v-show="hoverImage" class="thumbnail-actions">
                <i class="el-icon-zoom-in" title="预览" @click="handlePreview"></i>
                <i class="el-icon-delete" title="删除" @click="handleDeleteImage"></i>
              </div>
            </div>
            <el-upload
              v-else
              :action="uploadImgUrl"
              :headers="uploadHeaders"
              accept="image/jpeg,image/png"
              :show-file-list="false"
              :before-upload="beforeImageUpload"
              :on-success="handleImageSuccess"
              :on-error="handleImageError"
            >
              <div class="upload-placeholder">
                <i class="el-icon-plus"></i>
              </div>
            </el-upload>
            <div class="el-upload__tip" style="margin-left: 10px; color: #909399; font-size: 12px;">
              仅支持 JPG/PNG 格式，大小不超过 200KB，限 1 张
            </div>
          </div>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">保 存</el-button>
        <el-button v-if="!form.productId" type="success" @click="submitFormAndContinue">保存并新增</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 图片预览 -->
    <el-dialog :visible.sync="previewVisible" title="图片预览" width="600px" append-to-body>
      <img :src="resolveUrl(form.imageUrl)" style="display: block; max-width: 100%; margin: 0 auto" />
    </el-dialog>

    <!-- 批量导入 -->
    <excel-import-dialog
      ref="importRef"
      title="批量导入"
      action="/basic/product/importData"
      template-action="/basic/product/importTemplate"
      template-file-name="商品批量导入模板"
      :show-update-support="false"
      @success="getList"
    />
  </div>
</template>

<script>
import { listProduct, getProduct, addProduct, updateProduct, changeProductStatus } from "@/api/basic/product"
import { listCategory } from "@/api/basic/category"
import { listBrand } from "@/api/basic/brand"
import { listUnit } from "@/api/basic/unit"
import { getToken } from "@/utils/auth"
import ExcelImportDialog from "@/components/ExcelImportDialog"

const NAME_PATTERN = /^[\s\S]{1,16}$/
const PRICE_PATTERN = /^(?:0?\.\d{1,2}|[1-9]\d{0,7}(?:\.\d{1,2})?)$/

export default {
  name: "Product",
  components: { ExcelImportDialog },
  data() {
    const validateProductName = (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        return callback(new Error("商品名称必填，请重新输入。"))
      }
      if (!NAME_PATTERN.test(String(value))) {
        return callback(new Error("商品名称输入有误，请重新输入。"))
      }
      callback()
    }
    const buildPriceValidator = (labelEmpty, labelInvalid) => (rule, value, callback) => {
      if (value === undefined || value === null || value === "") {
        return callback(new Error(labelEmpty))
      }
      const str = String(value).trim()
      if (!PRICE_PATTERN.test(str)) {
        return callback(new Error(labelInvalid))
      }
      const num = Number(str)
      if (!(num > 0 && num <= 99999999)) {
        return callback(new Error(labelInvalid))
      }
      callback()
    }
    return {
      loading: true,
      total: 0,
      productList: [],
      title: "",
      open: false,
      hoverImage: false,
      previewVisible: false,
      createTimeRange: [],
      updateTimeRange: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        productName: undefined,
        categoryId: undefined,
        brandId: undefined,
        status: undefined
      },
      allCategoryOptions: [],
      allBrandOptions: [],
      enabledCategoryOptions: [],
      enabledBrandOptions: [],
      enabledUnitOptions: [],
      form: {},
      rules: {
        productName: [{ required: true, trigger: "blur", validator: validateProductName }],
        categoryId: [{ required: true, trigger: "change", message: "商品分类必填，请重新输入。" }],
        brandId: [{ required: true, trigger: "change", message: "商品品牌必填，请重新输入。" }],
        unitId: [{ required: true, trigger: "change", message: "商品单位必填，请重新输入。" }],
        purchasePrice: [{ required: true, trigger: "blur", validator: buildPriceValidator("建议采购价（元）必填，请重新输入。", "建议采购价（元）输入有误，请重新输入。") }],
        salePrice: [{ required: true, trigger: "blur", validator: buildPriceValidator("建议销售价（元）必填，请重新输入。", "建议销售价（元）输入有误，请重新输入。") }]
      },
      uploadImgUrl: process.env.VUE_APP_BASE_API + "/common/upload",
      uploadHeaders: { Authorization: "Bearer " + getToken() }
    }
  },
  created() {
    this.loadAllDicts()
    this.getList()
  },
  methods: {
    /** 加载查询区下拉项（全部状态） */
    loadAllDicts() {
      listCategory({ pageSize: 9999 }).then(res => { this.allCategoryOptions = res.rows || [] })
      listBrand({ pageSize: 9999 }).then(res => { this.allBrandOptions = res.rows || [] })
    },
    /** 加载新增/修改区下拉项（仅启用） */
    loadEnabledDicts() {
      return Promise.all([
        listCategory({ status: "0", pageSize: 9999 }).then(res => { this.enabledCategoryOptions = res.rows || [] }),
        listBrand({ status: "0", pageSize: 9999 }).then(res => { this.enabledBrandOptions = res.rows || [] }),
        listUnit({ status: "0", pageSize: 9999 }).then(res => { this.enabledUnitOptions = res.rows || [] })
      ])
    },
    getList() {
      this.loading = true
      const params = { ...this.queryParams }
      params.params = {}
      if (this.createTimeRange && this.createTimeRange.length === 2) {
        params.params.beginCreateTime = this.createTimeRange[0] + " 00:00:00"
        params.params.endCreateTime = this.createTimeRange[1] + " 23:59:59"
      }
      if (this.updateTimeRange && this.updateTimeRange.length === 2) {
        params.params.beginUpdateTime = this.updateTimeRange[0] + " 00:00:00"
        params.params.endUpdateTime = this.updateTimeRange[1] + " 23:59:59"
      }
      listProduct(params).then(response => {
        this.productList = response.rows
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
      this.updateTimeRange = []
      this.handleQuery()
    },
    reset() {
      this.form = {
        productId: undefined,
        productName: undefined,
        categoryId: undefined,
        brandId: undefined,
        unitId: undefined,
        purchasePrice: undefined,
        salePrice: undefined,
        imageUrl: undefined
      }
      this.hoverImage = false
      this.resetForm("form")
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleAdd() {
      this.reset()
      this.loadEnabledDicts().then(() => {
        this.open = true
        this.title = "新增商品"
      })
    },
    handleUpdate(row) {
      this.reset()
      Promise.all([
        this.loadEnabledDicts(),
        getProduct(row.productId)
      ]).then(([, response]) => {
        this.form = {
          productId: response.data.productId,
          productName: response.data.productName,
          categoryId: response.data.categoryId,
          brandId: response.data.brandId,
          unitId: response.data.unitId,
          purchasePrice: response.data.purchasePrice,
          salePrice: response.data.salePrice,
          imageUrl: response.data.imageUrl
        }
        this.open = true
        this.title = "修改商品"
      })
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.productId != undefined) {
            updateProduct(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addProduct(this.form).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    submitFormAndContinue() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          addProduct(this.form).then(() => {
            this.$modal.msgSuccess("新增成功")
            this.getList()
            this.reset()
          })
        }
      })
    },
    handleToggleStatus(row) {
      const target = row.status === "0" ? "1" : "0"
      const action = target === "1" ? "禁用" : "启用"
      this.$modal.confirm(`确认"${action}"商品【${row.productName}】吗？`).then(() => {
        return changeProductStatus(row.productId, target)
      }).then(() => {
        row.status = target
        this.$modal.msgSuccess(`${action}成功`)
      }).catch(() => {})
    },
    handleImport() {
      if (this.$refs.importRef && typeof this.$refs.importRef.open === "function") {
        this.$refs.importRef.open()
      }
    },
    beforeImageUpload(file) {
      const name = (file.name || "").toLowerCase()
      const isType = /\.(jpe?g|png)$/.test(name) && (file.type === "image/jpeg" || file.type === "image/png")
      if (!isType) {
        this.$modal.msgError("请上传JPG/PNG类型格式文件")
        return false
      }
      if (file.size > 200 * 1024) {
        this.$modal.msgError("上传文件大小不能超过200KB")
        return false
      }
      return true
    },
    handleImageSuccess(res) {
      if (res && res.code === 200) {
        this.$set(this.form, "imageUrl", res.fileName)
        this.$modal.msgSuccess("上传成功")
      } else {
        this.$modal.msgError((res && res.msg) || "上传失败")
      }
    },
    handleImageError() {
      this.$modal.msgError("上传失败，请重试")
    },
    handlePreview() {
      this.previewVisible = true
    },
    handleDeleteImage() {
      this.$modal.confirm("确认删除该图片吗？").then(() => {
        this.$set(this.form, "imageUrl", "")
        this.hoverImage = false
      }).catch(() => {})
    },
    resolveUrl(url) {
      if (!url) return ""
      if (/^https?:\/\//i.test(url)) return url
      return process.env.VUE_APP_BASE_API + url
    },
    formatPrice(value) {
      if (value === null || value === undefined || value === "") return ""
      const num = Number(value)
      if (Number.isNaN(num)) return value
      return num.toFixed(2)
    }
  }
}
</script>

<style scoped>
.single-image-upload {
  display: flex;
  align-items: flex-start;
}
.upload-placeholder {
  width: 100px;
  height: 100px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  font-size: 24px;
  cursor: pointer;
  background: #fafafa;
}
.upload-placeholder:hover {
  border-color: #409eff;
  color: #409eff;
}
.thumbnail-wrap {
  position: relative;
  width: 100px;
  height: 100px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  overflow: hidden;
}
.thumbnail {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.thumbnail-actions {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}
.thumbnail-actions i {
  color: #fff;
  font-size: 20px;
  cursor: pointer;
}
.thumbnail-actions i:hover {
  color: #ffd04b;
}
</style>
