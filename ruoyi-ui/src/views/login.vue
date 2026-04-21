<template>
  <div class="login">
    <div class="login-wrapper">
      <div class="login-illustration">
        <svg viewBox="0 0 520 420" xmlns="http://www.w3.org/2000/svg" class="illustration-svg">
          <defs>
            <linearGradient id="floor" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="#7fb4ff" stop-opacity="0.35"/>
              <stop offset="100%" stop-color="#3d7dff" stop-opacity="0"/>
            </linearGradient>
          </defs>
          <ellipse cx="260" cy="360" rx="230" ry="28" fill="url(#floor)"/>
          <g transform="translate(70 150)">
            <rect x="0" y="40" width="150" height="160" fill="#ffffff" rx="8"/>
            <rect x="0" y="40" width="150" height="30" fill="#4a7dff" rx="8"/>
            <rect x="15" y="85" width="120" height="8" fill="#dbe7ff" rx="4"/>
            <rect x="15" y="105" width="90" height="8" fill="#dbe7ff" rx="4"/>
            <rect x="15" y="130" width="120" height="50" fill="#eaf1ff" rx="4"/>
            <circle cx="35" cy="155" r="10" fill="#4a7dff"/>
            <rect x="55" y="148" width="70" height="6" fill="#4a7dff" rx="3"/>
            <rect x="55" y="160" width="50" height="6" fill="#a8c2ff" rx="3"/>
          </g>
          <g transform="translate(250 90)">
            <rect x="0" y="0" width="190" height="220" fill="#ffffff" rx="10"/>
            <rect x="0" y="0" width="190" height="36" fill="#3d6bff" rx="10"/>
            <circle cx="18" cy="18" r="5" fill="#ffffff" opacity="0.7"/>
            <circle cx="34" cy="18" r="5" fill="#ffffff" opacity="0.7"/>
            <rect x="20" y="60" width="70" height="70" fill="#eaf1ff" rx="6"/>
            <rect x="30" y="95" width="10" height="25" fill="#4a7dff"/>
            <rect x="45" y="80" width="10" height="40" fill="#4a7dff"/>
            <rect x="60" y="70" width="10" height="50" fill="#4a7dff"/>
            <rect x="100" y="60" width="70" height="30" fill="#f2a73d" rx="6"/>
            <rect x="100" y="100" width="70" height="30" fill="#4dd091" rx="6"/>
            <rect x="20" y="150" width="150" height="8" fill="#dbe7ff" rx="4"/>
            <rect x="20" y="170" width="110" height="8" fill="#dbe7ff" rx="4"/>
            <rect x="20" y="190" width="90" height="8" fill="#dbe7ff" rx="4"/>
          </g>
          <g transform="translate(150 250)">
            <ellipse cx="30" cy="90" rx="25" ry="6" fill="#3d7dff" opacity="0.2"/>
            <circle cx="30" cy="20" r="14" fill="#f7c8a8"/>
            <path d="M16,35 Q30,28 44,35 L44,75 Q30,80 16,75 Z" fill="#3d6bff"/>
            <rect x="18" y="75" width="10" height="20" fill="#2a4ba3"/>
            <rect x="32" y="75" width="10" height="20" fill="#2a4ba3"/>
          </g>
          <g transform="translate(380 270)">
            <rect x="0" y="20" width="60" height="50" fill="#4dd091" rx="4"/>
            <rect x="0" y="20" width="60" height="6" fill="#2fa86d"/>
            <rect x="25" y="40" width="10" height="15" fill="#2fa86d"/>
          </g>
          <circle cx="90" cy="110" r="18" fill="#f2a73d" opacity="0.8"/>
          <rect x="430" y="130" width="20" height="20" fill="#4a7dff" opacity="0.7" transform="rotate(30 440 140)"/>
        </svg>
      </div>
      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
        <h3 class="title">ERP管理系统</h3>
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            type="text"
            auto-complete="off"
            placeholder="请输入账号"
          >
            <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            auto-complete="off"
            placeholder="请输入密码"
            @keyup.enter.native="handleLogin"
          >
            <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
          </el-input>
        </el-form-item>
        <el-checkbox v-model="loginForm.rememberMe" class="remember-me">记住密码</el-checkbox>
        <el-form-item style="width:100%;">
          <el-button
            :loading="loading"
            size="medium"
            type="primary"
            class="login-btn"
            @click.native.prevent="handleLogin"
          >
            <span v-if="!loading">登 录</span>
            <span v-else>登 录 中...</span>
          </el-button>
          <div style="float: right;" v-if="register">
            <router-link class="link-type" :to="'/register'">立即注册</router-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
    <div class="el-login-footer">
      <span>{{ footerContent }}</span>
    </div>
  </div>
</template>

<script>
import Cookies from "js-cookie"
import { encrypt, decrypt } from '@/utils/jsencrypt'
import defaultSettings from '@/settings'

export default {
  name: "Login",
  data() {
    return {
      footerContent: defaultSettings.footerContent,
      loginForm: {
        username: "",
        password: "",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [
          { required: true, trigger: "blur", message: "请输入用户名" }
        ],
        password: [
          { required: true, trigger: "blur", message: "请输入密码" }
        ]
      },
      loading: false,
      captchaEnabled: false,
      register: false,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  created() {
    this.getCookie()
  },
  methods: {
    getCookie() {
      const username = Cookies.get("username")
      const password = Cookies.get("password")
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        username: username === undefined ? this.loginForm.username : username,
        password: password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 })
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 })
            Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 })
          } else {
            Cookies.remove("username")
            Cookies.remove("password")
            Cookies.remove('rememberMe')
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            this.$router.push({ path: this.redirect || "/" }).catch(()=>{})
          }).catch(() => {
            this.loading = false
          })
        }
      })
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background: linear-gradient(135deg, #4a7dff 0%, #6ba0ff 55%, #8dc0ff 100%);
}

.login-wrapper {
  display: flex;
  width: 860px;
  height: 440px;
  background: #ffffff;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(40, 80, 170, 0.25);
  overflow: hidden;
}

.login-illustration {
  flex: 1;
  background: linear-gradient(135deg, #dfeaff 0%, #c8dcff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.illustration-svg {
  width: 100%;
  height: 100%;
  max-width: 460px;
}

.login-form {
  width: 360px;
  padding: 50px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;

  .el-input {
    height: 40px;
    input {
      height: 40px;
    }
  }
  .input-icon {
    height: 40px;
    width: 14px;
    margin-left: 2px;
  }
}

.title {
  margin: 0 0 30px 0;
  text-align: center;
  color: #333;
  font-size: 20px;
  font-weight: 600;
}

.remember-me {
  margin: 0 0 20px 0;
}

.login-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  letter-spacing: 4px;
  background: #4a7dff;
  border-color: #4a7dff;
}

.el-login-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  color: #fff;
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}
</style>
