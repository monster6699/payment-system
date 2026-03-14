<template>
  <div>
    <n-card title="支付日志" :bordered="false">
      <template #header-extra>
        <n-select
          v-model:value="filterType"
          placeholder="筛选类型"
          clearable
          :options="typeOptions"
          style="width: 180px"
          @update:value="handleSearch"
        />
      </template>

      <n-data-table
        :columns="columns"
        :data="logs"
        :loading="loading"
        :pagination="pagination"
        :row-key="row => row.id"
        remote
        @update:page="handlePageChange"
      />
    </n-card>

    <n-modal v-model:show="showDetail" preset="card" title="日志详情" style="width: 640px">
      <n-descriptions :column="1" label-placement="left" bordered v-if="selectedLog">
        <n-descriptions-item label="ID">{{ selectedLog.id }}</n-descriptions-item>
        <n-descriptions-item label="类型">
          <n-tag size="small">{{ selectedLog.type }}</n-tag>
        </n-descriptions-item>
        <n-descriptions-item label="订单号">{{ selectedLog.orderNo || '-' }}</n-descriptions-item>
        <n-descriptions-item label="时间">{{ selectedLog.createdAt }}</n-descriptions-item>
        <n-descriptions-item label="请求内容">
          <n-code :code="formatJson(selectedLog.request)" language="json" />
        </n-descriptions-item>
        <n-descriptions-item label="响应内容">
          <n-code :code="formatJson(selectedLog.response)" language="json" />
        </n-descriptions-item>
      </n-descriptions>
    </n-modal>
  </div>
</template>

<script setup>
import { h, ref, computed, onMounted } from 'vue'
import { NButton, NTag } from 'naive-ui'
import { listLogs } from '../api/log'

const logs = ref([])
const total = ref(0)
const loading = ref(false)
const filterType = ref(null)
const currentPage = ref(1)
const pageSize = 20
const showDetail = ref(false)
const selectedLog = ref(null)

const typeOptions = [
  { label: '创建订单', value: 'CREATE_ORDER' },
  { label: '创建支付', value: 'CREATE_PAY' },
  { label: '微信回调', value: 'WECHAT_CALLBACK' },
  { label: '查询订单', value: 'QUERY_ORDER' },
  { label: '关闭订单', value: 'CLOSE_ORDER' }
]

const typeColors = {
  CREATE_ORDER: 'success',
  CREATE_PAY: 'info',
  WECHAT_CALLBACK: 'warning',
  QUERY_ORDER: 'default',
  CLOSE_ORDER: 'error'
}

const columns = [
  { title: 'ID', key: 'id', width: 60 },
  {
    title: '类型',
    key: 'type',
    width: 130,
    render: (row) => h(NTag, { type: typeColors[row.type] || 'default', size: 'small' }, () => row.type)
  },
  { title: '订单号', key: 'orderNo', width: 200, render: (row) => row.orderNo || '-' },
  { title: '请求内容', key: 'request', ellipsis: { tooltip: true } },
  { title: '时间', key: 'createdAt', width: 180 },
  {
    title: '操作',
    key: 'actions',
    width: 80,
    render: (row) => h(NButton, { size: 'small', quaternary: true, type: 'info', onClick: () => { selectedLog.value = row; showDetail.value = true } }, () => '详情')
  }
]

const pagination = computed(() => ({
  page: currentPage.value,
  pageSize,
  pageCount: Math.ceil(total.value / pageSize),
  itemCount: total.value
}))

async function loadData() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize }
    if (filterType.value) params.type = filterType.value
    const res = await listLogs(params)
    logs.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  currentPage.value = page
  loadData()
}

function handleSearch() {
  currentPage.value = 1
  loadData()
}

function formatJson(str) {
  if (!str) return '-'
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

onMounted(loadData)
</script>
