import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/orders',
    children: [
      {
        path: 'orders',
        name: 'OrderList',
        component: () => import('../views/OrderList.vue'),
        meta: { title: '订单列表' }
      },
      {
        path: 'orders/:orderNo',
        name: 'OrderDetail',
        component: () => import('../views/OrderDetail.vue'),
        meta: { title: '订单详情' }
      },
      {
        path: 'pay/:orderNo',
        name: 'PayQrcode',
        component: () => import('../views/PayQrcode.vue'),
        meta: { title: '扫码支付' }
      },
      {
        path: 'pay-result/:orderNo',
        name: 'PayResult',
        component: () => import('../views/PayResult.vue'),
        meta: { title: '支付结果' }
      },
      {
        path: 'logs',
        name: 'PayLog',
        component: () => import('../views/PayLog.vue'),
        meta: { title: '支付日志' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
