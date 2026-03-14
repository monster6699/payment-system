<template>
  <div>
    <n-page-header @back="router.back()" title="订单详情" subtitle="" style="margin-bottom: 16px" />
    <n-spin :show="orderStore.loading">
      <n-card v-if="order" :bordered="false">
        <n-descriptions :column="2" label-placement="left" bordered>
          <n-descriptions-item label="订单号">{{ order.orderNo }}</n-descriptions-item>
          <n-descriptions-item label="状态">
            <n-tag :type="statusTagType[order.status]" size="small">{{ statusLabel[order.status] }}</n-tag>
          </n-descriptions-item>
          <n-descriptions-item label="商品标题">{{ order.title }}</n-descriptions-item>
          <n-descriptions-item label="金额">
            <n-text type="success" strong>¥{{ Number(order.amount).toFixed(2) }}</n-text>
          </n-descriptions-item>
          <n-descriptions-item label="用户ID">{{ order.userId }}</n-descriptions-item>
          <n-descriptions-item label="创建时间">{{ order.createdAt }}</n-descriptions-item>
          <n-descriptions-item label="支付时间">{{ order.paidAt || '-' }}</n-descriptions-item>
        </n-descriptions>

        <n-space style="margin-top: 20px">
          <n-button v-if="order.status === 'CREATED'" type="primary" @click="router.push(`/pay/${order.orderNo}`)">去支付</n-button>
          <n-button v-if="order.status === 'PAYING'" type="info" @click="router.push(`/pay/${order.orderNo}`)">查看支付</n-button>
          <n-button v-if="order.status === 'CREATED'" type="error" ghost @click="handleCancel">取消订单</n-button>
        </n-space>

        <n-divider>支付记录</n-divider>
        <n-table :bordered="false" :single-line="false" size="small">
          <thead>
            <tr><th>交易号</th><th>支付方式</th><th>金额</th><th>状态</th><th>创建时间</th></tr>
          </thead>
          <tbody>
            <tr v-if="transaction">
              <td>{{ transaction.transactionId || '-' }}</td>
              <td>{{ transaction.payType }}</td>
              <td>¥{{ Number(transaction.amount).toFixed(2) }}</td>
              <td><n-tag :type="txStatusType[transaction.status]" size="small">{{ transaction.status }}</n-tag></td>
              <td>{{ transaction.createdAt }}</td>
            </tr>
            <tr v-else>
              <td colspan="5" style="text-align: center; color: #999">暂无支付记录</td>
            </tr>
          </tbody>
        </n-table>
      </n-card>
    </n-spin>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { useOrderStore } from '../stores/order'
import { getPayStatus } from '../api/pay'
import { cancelOrder } from '../api/order'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const orderStore = useOrderStore()

const order = ref(null)
const transaction = ref(null)

const statusTagType = { CREATED: 'default', PAYING: 'warning', PAID: 'success', CANCELLED: 'error', REFUNDED: 'info' }
const statusLabel = { CREATED: '待支付', PAYING: '支付中', PAID: '已支付', CANCELLED: '已取消', REFUNDED: '已退款' }
const txStatusType = { PENDING: 'warning', SUCCESS: 'success', FAILED: 'error', CLOSED: 'default' }

async function loadData() {
  const orderNo = route.params.orderNo
  await orderStore.fetchOrder(orderNo)
  order.value = orderStore.currentOrder
  try {
    const res = await getPayStatus(orderNo)
    transaction.value = res.data
  } catch (_) {
    transaction.value = null
  }
}

async function handleCancel() {
  try {
    await cancelOrder(order.value.orderNo)
    message.success('订单已取消')
    await loadData()
  } catch (e) {
    message.error(e.message)
  }
}

onMounted(loadData)
</script>
