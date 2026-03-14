import { defineStore } from 'pinia'
import { ref } from 'vue'
import { listOrders, queryOrder } from '../api/order'

export const useOrderStore = defineStore('order', () => {
  const orders = ref([])
  const total = ref(0)
  const loading = ref(false)
  const currentOrder = ref(null)

  async function fetchOrders(params = {}) {
    loading.value = true
    try {
      const res = await listOrders(params)
      orders.value = res.data.records
      total.value = res.data.total
    } finally {
      loading.value = false
    }
  }

  async function fetchOrder(orderNo) {
    loading.value = true
    try {
      const res = await queryOrder(orderNo)
      currentOrder.value = res.data
    } finally {
      loading.value = false
    }
  }

  return { orders, total, loading, currentOrder, fetchOrders, fetchOrder }
})
