<template>
  <div>
    <n-card title="订单列表" :bordered="false">
      <template #header-extra>
        <n-space>
          <n-select
            v-model:value="filterStatus"
            placeholder="筛选状态"
            clearable
            :options="statusOptions"
            style="width: 150px"
            @update:value="handleSearch"
          />
          <n-button type="primary" @click="showCreateModal = true">
            创建订单
          </n-button>
        </n-space>
      </template>

      <n-data-table
        :columns="columns"
        :data="orderStore.orders"
        :loading="orderStore.loading"
        :pagination="pagination"
        :row-key="row => row.id"
        remote
        @update:page="handlePageChange"
      />
    </n-card>

    <n-modal v-model:show="showCreateModal" preset="dialog" title="创建订单" positive-text="确认" negative-text="取消" @positive-click="handleCreateOrder">
      <n-form ref="formRef" :model="formData" :rules="rules" label-placement="left" label-width="80">
        <n-form-item label="商品标题" path="title">
          <n-input v-model:value="formData.title" placeholder="请输入商品标题" />
        </n-form-item>
        <n-form-item label="金额(元)" path="amount">
          <n-input-number v-model:value="formData.amount" :min="0.01" :precision="2" placeholder="请输入金额" style="width: 100%" />
        </n-form-item>
      </n-form>
    </n-modal>
  </div>
</template>

<script setup>
import { h, ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NButton, NTag, NSpace, useMessage } from 'naive-ui'
import { useOrderStore } from '../stores/order'
import { createOrder, cancelOrder } from '../api/order'

const router = useRouter()
const message = useMessage()
const orderStore = useOrderStore()

const filterStatus = ref(null)
const showCreateModal = ref(false)
const currentPage = ref(1)
const pageSize = 10

const formData = reactive({ title: '', amount: null })
const rules = {
  title: { required: true, message: '请输入商品标题', trigger: 'blur' },
  amount: { required: true, type: 'number', message: '请输入金额', trigger: 'blur' }
}

const statusOptions = [
  { label: '待支付', value: 'CREATED' },
  { label: '支付中', value: 'PAYING' },
  { label: '已支付', value: 'PAID' },
  { label: '已取消', value: 'CANCELLED' },
  { label: '已退款', value: 'REFUNDED' }
]

const statusTagType = {
  CREATED: 'default',
  PAYING: 'warning',
  PAID: 'success',
  CANCELLED: 'error',
  REFUNDED: 'info'
}

const statusLabel = {
  CREATED: '待支付',
  PAYING: '支付中',
  PAID: '已支付',
  CANCELLED: '已取消',
  REFUNDED: '已退款'
}

const columns = [
  { title: 'ID', key: 'id', width: 60 },
  { title: '订单号', key: 'orderNo', width: 200 },
  { title: '商品标题', key: 'title', ellipsis: { tooltip: true } },
  {
    title: '金额',
    key: 'amount',
    width: 100,
    render: (row) => h('span', { style: 'color: #18a058; font-weight: 600' }, '¥' + Number(row.amount).toFixed(2))
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render: (row) => h(NTag, { type: statusTagType[row.status] || 'default', size: 'small' }, () => statusLabel[row.status] || row.status)
  },
  { title: '创建时间', key: 'createdAt', width: 180 },
  {
    title: '操作',
    key: 'actions',
    width: 220,
    render: (row) => {
      const btns = []
      btns.push(h(NButton, { size: 'small', quaternary: true, type: 'info', onClick: () => router.push(`/orders/${row.orderNo}`) }, () => '详情'))
      if (row.status === 'CREATED') {
        btns.push(h(NButton, { size: 'small', quaternary: true, type: 'primary', onClick: () => handlePay(row) }, () => '支付'))
        btns.push(h(NButton, { size: 'small', quaternary: true, type: 'error', onClick: () => handleCancel(row) }, () => '取消'))
      }
      if (row.status === 'PAYING') {
        btns.push(h(NButton, { size: 'small', quaternary: true, type: 'primary', onClick: () => router.push(`/pay/${row.orderNo}`) }, () => '查看支付'))
      }
      return h(NSpace, { size: 4 }, () => btns)
    }
  }
]

const pagination = computed(() => ({
  page: currentPage.value,
  pageSize,
  pageCount: Math.ceil(orderStore.total / pageSize),
  itemCount: orderStore.total
}))

function loadData() {
  const params = { page: currentPage.value, size: pageSize }
  if (filterStatus.value) params.status = filterStatus.value
  orderStore.fetchOrders(params)
}

function handlePageChange(page) {
  currentPage.value = page
  loadData()
}

function handleSearch() {
  currentPage.value = 1
  loadData()
}

async function handleCreateOrder() {
  if (!formData.title || !formData.amount) {
    message.warning('请填写完整信息')
    return false
  }
  try {
    await createOrder({ title: formData.title, amount: formData.amount, userId: 1001 })
    message.success('创建订单成功')
    formData.title = ''
    formData.amount = null
    showCreateModal.value = false
    loadData()
  } catch (e) {
    message.error(e.message)
    return false
  }
}

function handlePay(row) {
  router.push(`/pay/${row.orderNo}`)
}

async function handleCancel(row) {
  try {
    await cancelOrder(row.orderNo)
    message.success('取消订单成功')
    loadData()
  } catch (e) {
    message.error(e.message)
  }
}

onMounted(loadData)
</script>
