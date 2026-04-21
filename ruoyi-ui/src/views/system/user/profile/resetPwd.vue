<template>
  <el-form ref="form" :model="user" :rules="formRules" label-width="80px">
    <el-form-item label="旧密码" prop="oldPassword">
      <el-input v-model="user.oldPassword" placeholder="请输入旧密码" type="password" maxlength="16" show-password />
    </el-form-item>
    <el-form-item label="新密码" prop="newPassword">
      <el-input v-model="user.newPassword" placeholder="请输入新密码" type="password" maxlength="16" show-password />
    </el-form-item>
    <el-form-item label="确认密码" prop="confirmPassword">
      <el-input v-model="user.confirmPassword" placeholder="请确认新密码" type="password" maxlength="16" show-password />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" size="mini" @click="submit">保存</el-button>
      <el-button size="mini" @click="close">关闭</el-button>
    </el-form-item>
  </el-form>
</template>

<script>
import { updateUserPwd } from "@/api/system/user"

const PWD_PATTERN = /^[A-Za-z0-9]+$/
const MAX_LEN = 16

function buildPwdValidator(fieldLabel, compareRef) {
  return (rule, value, callback) => {
    if (value === undefined || value === null || value === "") {
      return callback(new Error(`${fieldLabel}必填，请重新输入。`))
    }
    if (value.length > MAX_LEN) {
      return callback(new Error(`${fieldLabel}长度错误，请重新输入。`))
    }
    if (!PWD_PATTERN.test(value)) {
      return callback(new Error(`${fieldLabel}格式错误，请重新输入。`))
    }
    if (compareRef) {
      const result = compareRef(value)
      if (result) {
        return callback(new Error(result))
      }
    }
    callback()
  }
}

export default {
  data() {
    return {
      user: {
        oldPassword: "",
        newPassword: "",
        confirmPassword: ""
      }
    }
  },
  computed: {
    formRules() {
      return {
        oldPassword: [{ validator: buildPwdValidator("旧密码"), trigger: "blur" }],
        newPassword: [
          {
            validator: buildPwdValidator("新密码", (value) => {
              if (this.user.oldPassword && value === this.user.oldPassword) {
                return "新密码与旧密码重复，请重新输入。"
              }
              return null
            }),
            trigger: "blur"
          }
        ],
        confirmPassword: [
          {
            validator: buildPwdValidator("确认密码", (value) => {
              if (this.user.newPassword && value !== this.user.newPassword) {
                return "确认密码与新密码不一致，请重新输入。"
              }
              return null
            }),
            trigger: "blur"
          }
        ]
      }
    }
  },
  methods: {
    submit() {
      this.$refs["form"].validate(valid => {
        if (!valid) return
        updateUserPwd(this.user.oldPassword, this.user.newPassword)
          .then(() => {
            this.$modal.msgSuccess("修改成功")
            this.user.oldPassword = ""
            this.user.newPassword = ""
            this.user.confirmPassword = ""
            this.$refs["form"].clearValidate()
          })
          .catch(() => {})
      })
    },
    close() {
      this.$tab.closePage()
    }
  }
}
</script>
