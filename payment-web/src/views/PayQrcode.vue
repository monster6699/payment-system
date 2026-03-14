<template>
  <div>
    <n-page-header @back="router.back()" title="扫码支付" style="margin-bottom: 16px" />
    <n-card :bordered="false" style="max-width: 500px; margin: 0 auto; text-align: center">
      <n-spin :show="loading">
        <div v-if="transaction">
          <n-text depth="3" style="font-size: 14px">订单号: {{ orderNo }}</n-text>
          <n-h2 style="margin: 12px 0">
            <n-text type="success">¥{{ Number(transaction.amount).toFixed(2) }}</n-text>
          </n-h2>

          <div v-if="transaction.status === 'PENDING'" style="padding: 20px">
            <div style="display: inline-block; padding: 16px; background: #fff; border: 1px solid #eee; border-radius: 8px">
              <qrcode-vue :value="transaction.codeUrl || 'mock-pay'" :size="200" level="M" />
            </div>
            <n-text depth="3" tag="p" style="margin-top: 12px">请使用微信扫描二维码完成支付</n-text>

            <n-space justify="center" style="margin-top: 20px">
              <n-button type="primary" ghost @click="checkStatus">刷新支付状态</n-button>
              <n-button type="warning" @click="handleMockPay">模拟支付成功</n-button>
            </n-space>
          </div>

          <div v-else-if="transaction.status === 'SUCCESS'" style="padding: 30px">
            <n-result status="success" title="支付成功" :description="`交易号: ${transaction.transactionId}`">
              <template #footer>
                <n-button type="primary" @click="router.push(`/pay-result/${orderNo}`)">查看支付结果</n-button>
              </template>
            </n-result>
          </div>
        </div>

        <div v-else-if="!loading" style="padding: 30px">
          <n-result status="info" title="正在发起支付..." description="请稍候">
            <template #footer>
              <n-button @click="initPay">重新发起支付</n-button>
            </template>
          </n-result>
        </div>
      </n-spin>
    </n-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import QrcodeVue from 'qrcode.vue'
import { createPay, getPayStatus, mockCallback } from '../api/pay'

const route = useRoute()
const router = useRouter()
const message = useMessage()

const orderNo = route.params.orderNo
const transaction = ref(null)
const loading = ref(false)
let pollTimer = null

async function initPay() {
  loading.value = true
  try {
    const res = await createPay({ orderNo })
    transaction.value = res.data
    startPolling()
  } catch (e) {
    message.error(e.message)
  } finally {
    loading.value = false
  }
}

async function checkStatus() {
  try {
    const res = await getPayStatus(orderNo)
    if (res.data) {
      transaction.value = res.data
      if (res.data.status === 'SUCCESS') {
        stopPolling()
        message.success('支付成功!')
      }
    }
  } catch (e) {
    console.error(e)
  }
}

async function handleMockPay() {
  try {
    await mockCallback(orderNo)
    message.success('模拟支付成功!')
    await checkStatus()
    setTimeout(() => router.push(`/pay-result/${orderNo}`), 800)
  } catch (e) {
    message.error(e.message)
  }
}

function startPolling() {
  stopPolling()
  pollTimer = setInterval(checkStatus, 3000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

onMounted(async () => {
  const res = await getPayStatus(orderNo).catch(() => null)
  if (res?.data?.status === 'PENDING') {
    transaction.value = res.data
    startPolling()
  } else if (res?.data?.status === 'SUCCESS') {
    transaction.value = res.data
  } else {
    await initPay()
  }
})

onUnmounted(stopPolling)
</script>
