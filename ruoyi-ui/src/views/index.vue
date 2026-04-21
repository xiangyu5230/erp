<template>
  <div class="app-container home">
    <!-- 1. 系统概述 -->
    <el-card shadow="never" class="sec-card">
      <div slot="header" class="sec-header">
        <i class="el-icon-s-home sec-icon"></i>
        <span class="sec-title">系统概述</span>
      </div>
      <p class="sec-text">
        <b>ERP 管理系统</b> 是一款面向仓储场景的轻量级企业资源管理平台，围绕"商品 - 采购 - 库存 - 销售 - 结算"业务闭环，
        覆盖基础资料维护、采购入库/退货、库存分布/调拨、销售出库/退货、出入库审核、应收/应付结算等核心流程，
        支持多仓库、多角色协同作业，适用于中小型仓储商贸企业日常运营管理。
      </p>
      <el-row :gutter="20" class="stats">
        <el-col :span="6"><div class="stat-box"><div class="stat-num">6</div><div class="stat-label">业务模块</div></div></el-col>
        <el-col :span="6"><div class="stat-box"><div class="stat-num">8</div><div class="stat-label">角色类型</div></div></el-col>
        <el-col :span="6"><div class="stat-box"><div class="stat-num">30+</div><div class="stat-label">功能菜单</div></div></el-col>
        <el-col :span="6"><div class="stat-box"><div class="stat-num">v{{ version }}</div><div class="stat-label">当前版本</div></div></el-col>
      </el-row>
    </el-card>

    <!-- 2. 角色与测试账号 -->
    <el-card shadow="never" class="sec-card">
      <div slot="header" class="sec-header">
        <i class="el-icon-user-solid sec-icon"></i>
        <span class="sec-title">角色与测试账号</span>
        <span class="sec-tip">默认密码均为 <code>123456</code>（admin 除外），登录后可在"个人中心 - 修改密码"调整</span>
      </div>
      <el-row :gutter="16">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="r in roles" :key="r.roleKey" class="role-col">
          <div class="role-card" :class="'role-' + r.color">
            <div class="role-head">
              <span class="role-badge">{{ r.roleName }}</span>
              <span class="role-key">{{ r.roleKey }}</span>
            </div>
            <div class="role-accounts">
              <div v-for="u in r.accounts" :key="u.username" class="role-account">
                <span class="role-uname">{{ u.username }}</span>
                <span class="role-pass">{{ u.password }}</span>
                <span class="role-nick">{{ u.nickName }}</span>
              </div>
            </div>
            <div class="role-scope">{{ r.scope }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 3. 技术栈与架构 -->
    <el-card shadow="never" class="sec-card">
      <div slot="header" class="sec-header">
        <i class="el-icon-s-platform sec-icon"></i>
        <span class="sec-title">技术栈与架构</span>
      </div>
      <el-row :gutter="20">
        <el-col :xs="24" :md="8">
          <div class="tech-block">
            <div class="tech-title"><i class="el-icon-monitor"></i> 前端技术</div>
            <ul class="tech-list">
              <li><b>Vue 2.6</b> — 渐进式 MVVM 框架</li>
              <li><b>Element UI 2.x</b> — 桌面端组件库</li>
              <li><b>Vue Router 3</b> — 动态路由 + 权限过滤</li>
              <li><b>Vuex 3</b> — 全局状态（用户/权限/主题）</li>
              <li><b>Axios</b> — HTTP 客户端（请求/响应拦截）</li>
              <li><b>ECharts</b> — 数据可视化</li>
            </ul>
          </div>
        </el-col>
        <el-col :xs="24" :md="8">
          <div class="tech-block">
            <div class="tech-title"><i class="el-icon-cpu"></i> 后端技术</div>
            <ul class="tech-list">
              <li><b>Spring Boot 4.x</b> — 主框架</li>
              <li><b>Spring Security + JWT</b> — 认证/授权</li>
              <li><b>MyBatis</b> — ORM，XML 映射</li>
              <li><b>MySQL 5.7 / 8.0</b> — 关系型数据库</li>
              <li><b>Redis</b> — 缓存 / 会话 / 字典</li>
              <li><b>Druid</b> — 连接池 + 监控</li>
              <li><b>Quartz</b> — 定时任务调度</li>
            </ul>
          </div>
        </el-col>
        <el-col :xs="24" :md="8">
          <div class="tech-block">
            <div class="tech-title"><i class="el-icon-set-up"></i> 架构分层</div>
            <div class="arch-diagram">
              <div class="arch-layer arch-ui">Vue 前端 (UI / Router / Store)</div>
              <div class="arch-arrow">↕ HTTP / JWT</div>
              <div class="arch-layer arch-web">ruoyi-admin (Controller)</div>
              <div class="arch-layer arch-svc">ruoyi-framework / ruoyi-system (Service)</div>
              <div class="arch-layer arch-dao">Mapper / MyBatis XML</div>
              <div class="arch-arrow">↕ JDBC / Druid</div>
              <div class="arch-layer arch-db">MySQL &nbsp;+&nbsp; Redis</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 4. 功能模块导航 + 典型业务流 -->
    <el-card shadow="never" class="sec-card">
      <div slot="header" class="sec-header">
        <i class="el-icon-menu sec-icon"></i>
        <span class="sec-title">功能模块 与 典型业务流</span>
      </div>
      <el-row :gutter="20">
        <el-col :xs="24" :md="12">
          <div class="mod-wrap">
            <div v-for="g in modules" :key="g.name" class="mod-group">
              <div class="mod-head"><i :class="g.icon"></i> {{ g.name }}</div>
              <div class="mod-items">
                <el-tag v-for="m in g.items" :key="m.path" size="mini"
                        effect="plain" class="mod-tag"
                        @click="goRoute(m.path)">{{ m.name }}</el-tag>
              </div>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :md="12">
          <div class="flow-title">典型业务流</div>
          <div v-for="f in flows" :key="f.name" class="flow-row">
            <div class="flow-name">{{ f.name }}</div>
            <div class="flow-steps">
              <template v-for="(step, idx) in f.steps">
                <span :key="'s' + idx" class="flow-step">{{ step }}</span>
                <i v-if="idx < f.steps.length - 1" :key="'a' + idx" class="el-icon-right flow-arrow"></i>
              </template>
            </div>
          </div>
          <div class="codes">
            <div class="codes-title">单据编号规则</div>
            <div class="code-grid">
              <div class="code-item"><b>CR</b> 采购入库</div>
              <div class="code-item"><b>CT</b> 采购退货</div>
              <div class="code-item"><b>KD</b> 库存调拨</div>
              <div class="code-item"><b>XS</b> 销售出库</div>
              <div class="code-item"><b>XT</b> 销售退货</div>
              <div class="code-item"><b>CK</b> 仓库编号</div>
            </div>
            <div class="codes-foot">编号格式 = 前缀 + YYYYMMDDHHMMSS + 4 位顺序号</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
export default {
  name: "Index",
  data() {
    return {
      version: "3.9.2",
      roles: [
        {
          roleName: "超级管理员", roleKey: "admin", color: "red",
          scope: "所有模块全部权限，可查看所有发起人数据",
          accounts: [{ username: "admin", password: "admin123", nickName: "管理员" }]
        },
        {
          roleName: "系统管理员", roleKey: "sysAdmin", color: "red",
          scope: "系统管理（用户/角色/菜单/部门/字典/参数/日志）",
          accounts: [{ username: "XTGLY", password: "123456", nickName: "系统管理员" }]
        },
        {
          roleName: "采购主管", roleKey: "purchaseManager", color: "orange",
          scope: "采购模块全部权限（查看全部发起人数据）",
          accounts: [{ username: "CGZG", password: "123456", nickName: "采购主管" }]
        },
        {
          roleName: "采购专员", roleKey: "purchaseStaff", color: "orange",
          scope: "采购入库/退货发起人权限，仅可查看本人单据",
          accounts: [
            { username: "CGZY01", password: "123456", nickName: "采购专员01" },
            { username: "CGZY02", password: "123456", nickName: "采购专员02" }
          ]
        },
        {
          roleName: "仓库主管", roleKey: "warehouseManager", color: "blue",
          scope: "库存分布/调拨全部权限，发起调拨单",
          accounts: [{ username: "CKZG", password: "123456", nickName: "仓库主管" }]
        },
        {
          roleName: "仓库专员", roleKey: "warehouseKeeper", color: "blue",
          scope: "入库/出库审核（所属仓库），调拨审核（调出/调入方）",
          accounts: [
            { username: "CKZY01", password: "123456", nickName: "仓库专员01" },
            { username: "CKZY02", password: "123456", nickName: "仓库专员02" }
          ]
        },
        {
          roleName: "销售主管", roleKey: "saleManager", color: "green",
          scope: "销售模块全部权限（查看全部发起人数据）",
          accounts: [{ username: "XSZG", password: "123456", nickName: "销售主管" }]
        },
        {
          roleName: "销售专员", roleKey: "saleStaff", color: "green",
          scope: "销售出库/退货发起人权限，仅可查看本人单据",
          accounts: [
            { username: "XSZY01", password: "123456", nickName: "销售专员01" },
            { username: "XSZY02", password: "123456", nickName: "销售专员02" }
          ]
        },
        {
          roleName: "结算主管", roleKey: "settleManager", color: "purple",
          scope: "应收/应付结算全部权限",
          accounts: [{ username: "JSZG", password: "123456", nickName: "结算主管" }]
        }
      ],
      modules: [
        {
          name: "基础资料", icon: "el-icon-notebook-2",
          items: [
            { name: "仓库",     path: "/basic/warehouse" },
            { name: "商品",     path: "/basic/goods/product" },
            { name: "商品分类", path: "/basic/goods/category" },
            { name: "商品品牌", path: "/basic/goods/brand" },
            { name: "商品单位", path: "/basic/goods/unit" },
            { name: "供应商",   path: "/basic/supplier" },
            { name: "客户",     path: "/basic/customer" }
          ]
        },
        {
          name: "采购管理", icon: "el-icon-shopping-cart-2",
          items: [
            { name: "采购入库", path: "/purchase/purchasein" },
            { name: "采购退货", path: "/purchase/purchasereturn" }
          ]
        },
        {
          name: "库存管理", icon: "el-icon-box",
          items: [
            { name: "库存分布", path: "/stock/distribution" },
            { name: "库存调拨", path: "/stock/stocktransfer" }
          ]
        },
        {
          name: "销售管理", icon: "el-icon-sell",
          items: [
            { name: "销售出库", path: "/sale/saleout" }
          ]
        },
        {
          name: "审核中心", icon: "el-icon-finished",
          items: [
            { name: "入库审核", path: "/inventory/inboundaudit" }
          ]
        },
        {
          name: "结算管理", icon: "el-icon-money",
          items: [
            { name: "应收结算", path: "/settlement/income" },
            { name: "应付结算", path: "/settlement/paymentsettle" }
          ]
        }
      ],
      flows: [
        { name: "采购入库", steps: ["采购专员新增单据", "待审核", "仓库专员审核", "库存增加", "生成应付结算"] },
        { name: "销售出库", steps: ["销售专员新增单据", "待审核", "仓库专员审核", "库存减少", "生成应收结算"] },
        { name: "库存调拨", steps: ["仓库主管发起", "待调拨", "调出/调入方专员审核", "调出扣减 + 调入增加"] },
        { name: "采购退货", steps: ["选择已入库单", "录入退货明细", "审核通过", "库存扣减 + 生成应付冲抵"] }
      ]
    }
  },
  methods: {
    goRoute(path) {
      if (!path) return
      if (this.$route.path === path) return
      this.$router.push(path).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.home { padding: 16px; }
.sec-card { margin-bottom: 16px; border-radius: 6px; }
.sec-header { display: flex; align-items: center; }
.sec-icon { color: #409EFF; font-size: 18px; }
.sec-title { margin-left: 8px; font-size: 16px; font-weight: 600; color: #303133; }
.sec-tip { margin-left: 12px; font-size: 12px; color: #909399; font-weight: normal; code { background: #f4f4f5; padding: 1px 6px; border-radius: 3px; color: #e6a23c; } }
.sec-text { line-height: 1.9; color: #606266; font-size: 14px; margin: 0 0 16px; }

.stats { margin-top: 12px; }
.stat-box { text-align: center; padding: 14px 0; background: #f7f9fc; border-radius: 6px; }
.stat-num { font-size: 26px; font-weight: 700; color: #409EFF; line-height: 1.2; }
.stat-label { font-size: 12px; color: #909399; margin-top: 6px; }

/* 角色卡片 */
.role-col { margin-bottom: 14px; }
.role-card {
  border: 1px solid #ebeef5; border-radius: 6px; padding: 12px;
  height: 100%; transition: box-shadow 0.2s;
  border-left-width: 4px;
}
.role-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.role-red    { border-left-color: #f56c6c; }
.role-orange { border-left-color: #e6a23c; }
.role-blue   { border-left-color: #409EFF; }
.role-green  { border-left-color: #67c23a; }
.role-purple { border-left-color: #9b59b6; }
.role-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.role-badge { font-size: 14px; font-weight: 600; color: #303133; }
.role-key { font-size: 11px; color: #909399; font-family: Consolas, monospace; }
.role-accounts { background: #f7f9fc; border-radius: 4px; padding: 6px 8px; margin-bottom: 8px; }
.role-account { display: flex; gap: 8px; font-size: 12px; line-height: 1.8; }
.role-uname { color: #303133; font-weight: 600; font-family: Consolas, monospace; min-width: 62px; }
.role-pass { color: #e6a23c; font-family: Consolas, monospace; }
.role-nick { color: #909399; margin-left: auto; }
.role-scope { font-size: 12px; color: #606266; line-height: 1.6; }

/* 技术栈 */
.tech-block { background: #fafbfc; border-radius: 6px; padding: 14px 16px; height: 100%; }
.tech-title { font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 10px; i { color: #409EFF; margin-right: 4px; } }
.tech-list { margin: 0; padding-left: 18px; color: #606266; font-size: 13px; line-height: 1.9; }
.tech-list li { list-style: disc; b { color: #303133; } }

.arch-diagram { display: flex; flex-direction: column; gap: 4px; align-items: stretch; }
.arch-layer { padding: 8px 10px; border-radius: 4px; text-align: center; font-size: 12px; color: #fff; }
.arch-ui  { background: #67c23a; }
.arch-web { background: #409EFF; }
.arch-svc { background: #2c6ec9; }
.arch-dao { background: #8b4513; }
.arch-db  { background: #606266; }
.arch-arrow { text-align: center; color: #c0c4cc; font-size: 12px; }

/* 模块 */
.mod-wrap { }
.mod-group { margin-bottom: 12px; }
.mod-head { font-size: 13px; font-weight: 600; color: #303133; margin-bottom: 6px; i { color: #409EFF; margin-right: 4px; } }
.mod-items { display: flex; flex-wrap: wrap; gap: 6px; }
.mod-tag { cursor: pointer; transition: all 0.15s; }
.mod-tag:hover { background: #ecf5ff; border-color: #409EFF; color: #409EFF; }

/* 业务流 */
.flow-title { font-size: 13px; font-weight: 600; color: #303133; margin-bottom: 8px; }
.flow-row { background: #fafbfc; border-radius: 4px; padding: 8px 10px; margin-bottom: 8px; }
.flow-name { font-size: 12px; color: #409EFF; font-weight: 600; margin-bottom: 4px; }
.flow-steps { display: flex; flex-wrap: wrap; align-items: center; gap: 4px; }
.flow-step { font-size: 12px; color: #606266; background: #fff; padding: 2px 8px; border-radius: 3px; border: 1px solid #ebeef5; }
.flow-arrow { color: #c0c4cc; font-size: 12px; }

/* 编号规则 */
.codes { margin-top: 14px; background: #fafbfc; border-radius: 4px; padding: 10px 12px; }
.codes-title { font-size: 13px; font-weight: 600; color: #303133; margin-bottom: 8px; }
.code-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 6px 12px; }
.code-item { font-size: 12px; color: #606266; b { display: inline-block; width: 28px; color: #e6a23c; font-family: Consolas, monospace; } }
.codes-foot { font-size: 11px; color: #909399; margin-top: 8px; }
</style>
