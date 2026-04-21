<h1 align="center">ERP 管理系统</h1>

<p align="center">
  <a href="#"><img src="https://img.shields.io/badge/Spring%20Boot-4.x-6db33f?logo=springboot&logoColor=white"></a>
  <a href="#"><img src="https://img.shields.io/badge/Vue-2.6-4fc08d?logo=vue.js&logoColor=white"></a>
  <a href="#"><img src="https://img.shields.io/badge/Element%20UI-2.x-409eff"></a>
  <a href="#"><img src="https://img.shields.io/badge/MyBatis-3.x-b4392c"></a>
  <a href="#"><img src="https://img.shields.io/badge/MySQL-5.7%2F8.0-4479a1?logo=mysql&logoColor=white"></a>
  <a href="#"><img src="https://img.shields.io/badge/Redis-5%2B-dc382d?logo=redis&logoColor=white"></a>
  <a href="#"><img src="https://img.shields.io/badge/JDK-17-f89820?logo=openjdk&logoColor=white"></a>
  <a href="#"><img src="https://img.shields.io/badge/license-MIT-green"></a>
</p>

<p align="center">
  一款面向仓储场景的轻量级 ERP 管理平台，覆盖"商品 - 采购 - 库存 - 销售 - 结算"业务闭环，<br>
  基于 <a href="https://gitee.com/y_project/RuoYi-Vue">RuoYi-Vue</a> 脚手架二次开发。
</p>

---

## ✨ 项目简介

本系统围绕中小型仓储商贸企业日常运营设计，支持多仓库、多角色协同作业。核心业务围绕单据闭环：
**采购入库 → 审核 → 库存更新 → 结算生成** ，每个节点都有对应角色的权限边界和操作痕迹。

主要特性：

- 🔐 **基于 JWT + RBAC 的权限控制**，数据级 `viewAll` 权限隔离发起人
- 📦 **完整单据闭环**：采购入库/退货、销售出库/退货、库存调拨
- 🏬 **仓库专员审核机制**：入库/出库/调拨单都由所属仓库的仓库专员审核
- 💰 **自动结算联动**：审核通过后自动生成应收/应付结算单
- 📊 **实时库存可用量计算**：入库 − 采退 − 调出 + 调入 − 销售出库
- 🧾 **统一单据编号规则**：前缀 + `YYYYMMDDHHMMSS` + 4 位顺序号

---

## 🧩 功能模块

| 业务域 | 模块 | 主要角色 |
|:--|:--|:--|
| **基础资料** | 仓库、商品、商品分类、商品品牌、商品单位、供应商、客户 | 系统管理员 |
| **采购管理** | 采购入库、采购退货 | 采购主管 / 采购专员 |
| **库存管理** | 库存分布、库存调拨 | 仓库主管 / 仓库专员 |
| **销售管理** | 销售出库、销售退货 | 销售主管 / 销售专员 |
| **审核中心** | 入库审核、出库审核 | 仓库专员 |
| **结算管理** | 应收结算、应付结算 | 结算主管 |
| **系统管理** | 用户、角色、菜单、部门、字典、参数、日志、通知 | 系统管理员 / admin |

---

## 🛠 技术栈

**前端**

- Vue 2.6 + Vue Router 3 + Vuex 3
- Element UI 2.x
- Axios（拦截器统一处理鉴权/错误）
- ECharts、SVG Icon、SCSS

**后端**

- Spring Boot 4.x
- Spring Security + JWT
- MyBatis（XML 映射）
- Druid 连接池
- Redis（缓存 / 字典 / 会话）
- Quartz（定时任务）
- Swagger / OpenAPI

**数据库 & 中间件**

- MySQL 5.7 / 8.0
- Redis 5+

---

## 📁 项目结构

```
RuoYi-Vue/
├── ruoyi-admin/          # 启动模块 + Controller 层
├── ruoyi-common/         # 公共工具类 / 注解 / 常量
├── ruoyi-framework/      # Spring Security / 拦截器 / 配置
├── ruoyi-generator/      # 代码生成模块
├── ruoyi-quartz/         # 定时任务调度
├── ruoyi-system/         # 业务域（Domain / Mapper / Service）
├── ruoyi-ui/             # Vue 前端工程
├── sql/                  # 建表 + 菜单初始化脚本
└── pom.xml               # Maven 多模块聚合
```

---

## 🚀 快速开始

### 环境要求

| 组件 | 版本 |
|:--|:--|
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 14+（建议 16） |
| MySQL | 5.7 / 8.0 |
| Redis | 5+ |

### 1. 数据库准备

```bash
# 1) 创建数据库
mysql -uroot -p -e "CREATE DATABASE \`ry-vue\` DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;"

# 2) 依次导入 SQL（位于 sql/ 目录）
mysql -uroot -p ry-vue < sql/ry_20260417.sql
mysql -uroot -p ry-vue < sql/quartz.sql
# 业务模块建表 + 菜单
mysql -uroot -p ry-vue < sql/basic_menus_all.sql
mysql -uroot -p ry-vue < sql/brand_init.sql
mysql -uroot -p ry-vue < sql/category_init.sql
mysql -uroot -p ry-vue < sql/unit_init.sql
mysql -uroot -p ry-vue < sql/supplier_init.sql
mysql -uroot -p ry-vue < sql/customer_init.sql
mysql -uroot -p ry-vue < sql/warehouse_init.sql
mysql -uroot -p ry-vue < sql/product_init.sql
mysql -uroot -p ry-vue < sql/purchase_in_init.sql
mysql -uroot -p ry-vue < sql/purchase_return_init.sql
mysql -uroot -p ry-vue < sql/stock_menus_all.sql
mysql -uroot -p ry-vue < sql/stock_transfer_init.sql
mysql -uroot -p ry-vue < sql/sale_out_init.sql
mysql -uroot -p ry-vue < sql/sale_return_init.sql
mysql -uroot -p ry-vue < sql/inbound_audit_init.sql
mysql -uroot -p ry-vue < sql/outbound_init.sql
mysql -uroot -p ry-vue < sql/income_settlement_init.sql
mysql -uroot -p ry-vue < sql/payment_settle_init.sql
```

### 2. 修改配置

`ruoyi-admin/src/main/resources/application-druid.yml` — 按本机环境修改：

```yaml
spring:
  datasource:
    druid:
      master:
        url: jdbc:mysql://localhost:3306/ry-vue?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8
        username: root
        password: 你的MySQL密码
```

`ruoyi-admin/src/main/resources/application.yml` — Redis 地址/密码（默认 `localhost:6379` 无密码）。

### 3. 启动后端

```bash
# 打包
mvn clean package -DskipTests -pl ruoyi-admin -am

# 运行
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

默认监听 **8080**。

### 4. 启动前端

```bash
cd ruoyi-ui
npm install   # 首次运行
npm run dev
```

默认监听 **80**（被占用会自动往上递增）。打开浏览器访问即可。

---

## 👥 默认账号

| 角色 | 用户名 | 密码 | 权限范围 |
|:--|:--|:--|:--|
| 超级管理员 | `admin` | `admin123` | 全部权限 |
| 系统管理员 | `XTGLY` | `123456` | 系统管理（用户/角色/菜单/字典/日志） |
| 采购主管 | `CGZG` | `123456` | 采购模块全部权限（可看所有发起人） |
| 采购专员 | `CGZY01` / `CGZY02` | `123456` | 采购入库/退货，仅本人发起的单据 |
| 仓库主管 | `CKZG` | `123456` | 库存分布/调拨全部权限 |
| 仓库专员 | `CKZY01` / `CKZY02` | `123456` | 入库/出库/调拨审核（仅所属仓库） |
| 销售主管 | `XSZG` | `123456` | 销售模块全部权限 |
| 销售专员 | `XSZY01` / `XSZY02` | `123456` | 销售出库/退货，仅本人发起 |
| 结算主管 | `JSZG` | `123456` | 应收/应付结算 |

> ⚠️ 生产环境请务必修改上述默认密码、JWT 秘钥（`application.yml` 中的 `token.secret`）以及数据库口令。

---

## 📐 开发约定

### 单据编号规则

| 前缀 | 含义 |
|:--|:--|
| `CR` | 采购入库 |
| `CT` | 采购退货 |
| `KD` | 库存调拨 |
| `XS` | 销售出库 |
| `XT` | 销售退货 |
| `CK` | 仓库编号 |

格式：`前缀` + `yyyyMMddHHmmss` + 4 位日内顺序号。

### 审核状态码（所有单据通用）

| 值 | 含义 |
|:--|:--|
| `0` | 待提交 / 未调拨 |
| `1` | 待审核 / 待调拨 |
| `2` | 审核通过 / 已调拨 |
| `3` | 审核拒绝 / 无法调拨 |

### 菜单段位分配

| 段位 | 业务域 |
|:--|:--|
| 2000-2099 | 基础资料 |
| 2100-2199 | 库存管理 |
| 2110-2119 | 库存分布 |
| 2120-2139 | 库存调拨 |
| 2200-2299 | 采购/销售 |
| 2300-2399 | 结算 |

---

## 📜 协议

本项目基于 [MIT License](LICENSE) 发布，衍生自 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue)（同为 MIT）。

## 🙏 致谢

- [若依管理系统 RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) — 提供了完整的脚手架
- [Element UI](https://element.eleme.cn/)
- [Spring Boot](https://spring.io/projects/spring-boot)
