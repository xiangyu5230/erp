<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="8" :xs="24">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>个人信息</span>
          </div>
          <div>
            <div class="text-center">
              <img :src="defaultAvatar" class="profile-avatar" alt="头像" />
            </div>
            <ul class="list-group list-group-striped">
              <li class="list-group-item">
                <svg-icon icon-class="user" />登录用户姓名
                <div class="pull-right">{{ user.nickName || user.userName }}</div>
              </li>
              <li class="list-group-item">
                <svg-icon icon-class="phone" />联系电话
                <div class="pull-right">{{ user.phonenumber }}</div>
              </li>
              <li class="list-group-item">
                <svg-icon icon-class="peoples" />所属角色
                <div class="pull-right">{{ roleGroup }}</div>
              </li>
              <li class="list-group-item">
                <svg-icon icon-class="date" />创建日期
                <div class="pull-right">{{ user.createTime }}</div>
              </li>
            </ul>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16" :xs="24">
        <el-card>
          <div slot="header" class="clearfix">
            <span>修改密码</span>
          </div>
          <resetPwd />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import resetPwd from "./resetPwd"
import { getUserProfile } from "@/api/system/user"
import defaultAvatar from "@/assets/images/profile.jpg"

export default {
  name: "Profile",
  components: { resetPwd },
  data() {
    return {
      user: {},
      roleGroup: "",
      defaultAvatar
    }
  },
  created() {
    this.getUser()
  },
  methods: {
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data
        this.roleGroup = response.roleGroup
      })
    }
  }
}
</script>

<style scoped>
.profile-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  display: block;
  margin: 0 auto 10px;
}
.text-center {
  text-align: center;
}
</style>
