import { createRouter, createWebHistory } from 'vue-router'
import { requireAuth, redirectIfLoggedIn } from '../utils/auth'
import Login from '../views/Login.vue'
import Admin from '../views/Admin.vue'
import UserManagement from '../views/UserManagement.vue'
import TravelManagement from '../views/TravelManagement.vue'
import BookingManagement from '../views/BookingManagement.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    beforeEnter: redirectIfLoggedIn
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin,
    beforeEnter: requireAuth
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: UserManagement,
    beforeEnter: requireAuth
  },
  {
    path: '/travels',
    name: 'TravelManagement',
    component: TravelManagement,
    beforeEnter: requireAuth
  },
  {
    path: '/reservations',
    name: 'ReservationManagement',
    component: BookingManagement,
    beforeEnter: requireAuth
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
