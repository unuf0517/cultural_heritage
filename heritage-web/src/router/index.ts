import Vue from 'vue'
import VueRouter, { RouteConfig } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import AccountView from '../views/AccountView.vue'

Vue.use(VueRouter)

const routes: Array<RouteConfig> = [
  { path: '/', name: 'login', component: LoginView },
  { path: '/admin/login', name: 'admin-login', component: LoginView },
  { path: '/profile', name: 'profile', component: AccountView },
  { path: '/admin/profile', name: 'admin-profile', component: AccountView },
  { path: '/merchant', name: 'merchant', component: AccountView },
  { path: '*', redirect: '/' }
]

const router = new VueRouter({
  routes
})

export default router
