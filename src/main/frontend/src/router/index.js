import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'Login', component: () => import('../views/LoginView.vue') },
  { path: '/goods', name: 'GoodsList', component: () => import('../views/GoodsListView.vue') },
  { path: '/goods/:id', name: 'GoodsDetail', component: () => import('../views/GoodsDetailView.vue'), props: true },
  { path: '/order/:id', name: 'OrderDetail', component: () => import('../views/OrderDetailView.vue'), props: true }
]

export default createRouter({ history: createWebHistory(), routes })
