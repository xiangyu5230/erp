import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import auth from '@/plugins/auth'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register']
 
const isWhiteList = (path) => {
  return whiteList.some(pattern => isPathMatch(pattern, path))
}

// 非超级管理员取消首页：返回首个可访问的侧边栏菜单路径
function firstSidebarPath() {
  const routes = store.getters.sidebarRouters || []
  for (const r of routes) {
    if (r.hidden) continue
    if (r.path === '' && r.children && r.children.some(c => c.path === 'index')) continue
    if (r.children && r.children.length) {
      const child = r.children.find(c => !c.hidden)
      if (child) {
        const base = r.path.startsWith('/') ? r.path : '/' + r.path
        const sub = child.path.startsWith('/') ? child.path : '/' + child.path
        return (base + sub).replace(/\/+/g, '/')
      }
    } else if (r.path && r.path !== '/') {
      return r.path.startsWith('/') ? r.path : '/' + r.path
    }
  }
  return null
}

router.beforeEach((to, from, next) => {
  NProgress.start()
  if (getToken()) {
    to.meta.title && store.dispatch('settings/setTitle', to.meta.title)
    const isLock = store.getters.isLock
    /* has token*/
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else if (isWhiteList(to.path)) {
      next()
    } else if (isLock && to.path !== '/lock') {
      next({ path: '/lock' })
      NProgress.done()
    } else if (!isLock && to.path === '/lock') {
      next({ path: '/' })
      NProgress.done()
    } else {
      if (store.getters.roles.length === 0) {
        isRelogin.show = true
        // 判断当前用户是否已拉取完user_info信息
        store.dispatch('GetInfo').then(() => {
          isRelogin.show = false
          store.dispatch('GenerateRoutes').then(accessRoutes => {
            // 根据roles权限生成可访问的路由表
            router.addRoutes(accessRoutes) // 动态添加可访问路由表
            next({ ...to, replace: true }) // hack方法 确保addRoutes已完成
          })
        }).catch(err => {
            store.dispatch('LogOut').then(() => {
              Message.error(err)
              next({ path: '/' })
            })
          })
      } else {
        // 非超级管理员访问首页时，重定向到首个可访问的侧边栏菜单
        if ((to.path === '/' || to.path === '/index') && !auth.hasRole('admin')) {
          const target = firstSidebarPath()
          if (target && target !== to.path) {
            next({ path: target, replace: true })
            NProgress.done()
            return
          }
        }
        next()
      }
    }
  } else {
    // 没有token
    if (isWhiteList(to.path)) {
      // 在免登录白名单，直接进入
      next()
    } else {
      next(`/login?redirect=${encodeURIComponent(to.fullPath)}`) // 否则全部重定向到登录页
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})
