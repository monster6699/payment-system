<template>
  <div>
    <n-page-header @back="router.push('/orders')" title="支付结果" style="margin-bottom: 16px" />
    <n-card :bordered="false" style="max-width: 500px; margin: 0 auto; text-align: center">
      <n-spin :show="loading">
        <n-result
          v-if="order"
          :status="order.status === 'PAID' ? 'success' : order.status === 'CANCELLED' ? 'error' : 'info'"
          :title="resultTitle"
          :description="resultDesc"
        >
          <template #footer>
            <n-space justify="center">
              <n-button type="primary" @click="router.push(`/orders/${orderNo}`)">查看订单</n-button>
              <n-button @click="router.push('/orders')">返回列表</n-button>
            </n-space>
          </template>
        </n-result>
      </n-spin>
    </n-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { queryOrder } from '../api/order'

const route = useRoute()
const router = useRouter()
const orderNo = route.params.orderNo
const order = ref(null)
const loading = ref(false)

const resultTitle = computed(() => {
  if (!order.value) return ''
  const map = { PAID: '支付成功', PAYING: '支付处理中', CANCELLED: '订单已取消', CREATED: '待支付' }
  return map[order.value.status] || order.value.status
})

const resultDesc = computed(() => {
  if (!order.value) return ''
  return `订单号: ${order.value.orderNo}  金额: ¥${Number(order.value.amount).toFixed(2)}`
})

onMounted(async () => {
  loading.value = true
  try {
    const res = await queryOrder(orderNo)
    order.value = res.data
  } finally {
    loading.value = false
  }
})
</script>
