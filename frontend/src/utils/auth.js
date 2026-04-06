// 认证相关工具函数

// 检查是否已登录
export function isLoggedIn() {
  return localStorage.getItem('isLoggedIn') === 'true'
}

// 获取用户名
export function getUsername() {
  return localStorage.getItem('username') || ''
}

// 获取用户ID
export function getUserId() {
  return localStorage.getItem('userId') || ''
}

// 获取用户角色
export function getUserRole() {
  return localStorage.getItem('userRole') || ''
}

// 获取用户全名
export function getUserFullName() {
  return localStorage.getItem('userFullName') || ''
}

// 获取用户邮箱
export function getUserEmail() {
  return localStorage.getItem('userEmail') || ''
}

// 检查是否为管理员
export function isAdmin() {
  return getUserRole() === 'admin'
}

// 登录
export function login(username) {
  localStorage.setItem('isLoggedIn', 'true')
  localStorage.setItem('username', username)
}

// 登出
export function logout() {
  localStorage.removeItem('isLoggedIn')
  localStorage.removeItem('username')
  localStorage.removeItem('userId')
  localStorage.removeItem('userRole')
  localStorage.removeItem('userFullName')
  localStorage.removeItem('userEmail')
}

// 路由守卫：检查是否需要登录
export function requireAuth(to, from, next) {
  if (isLoggedIn()) {
    // 检查是否为管理员
    if (isAdmin()) {
      next()
    } else {
      // 不是管理员，清除登录状态并跳转到登录页
      logout()
      next('/login')
    }
  } else {
    next('/login')
  }
}

// 路由守卫：已登录用户重定向
export function redirectIfLoggedIn(to, from, next) {
  if (isLoggedIn()) {
    next('/admin')
  } else {
    next()
  }
}
