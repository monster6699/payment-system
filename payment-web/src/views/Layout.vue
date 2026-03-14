<template>
  <n-layout has-sider style="height: 100vh">
    <n-layout-sider
      bordered
      :width="220"
      :collapsed-width="64"
      collapse-mode="width"
      show-trigger
      content-style="padding: 0;"
      :native-scrollbar="false"
      style="background: #fff"
    >
      <div style="padding: 20px 16px; text-align: center; border-bottom: 1px solid #efeff5">
        <n-text strong style="font-size: 18px; color: #18a058">支付管理系统</n-text>
      </div>
      <n-menu
        :value="activeKey"
        :options="menuOptions"
        @update:value="handleMenuSelect"
        style="padding-top: 8px"
      />
    </n-layout-sider>
    <n-layout>
      <n-layout-header bordered style="height: 56px; padding: 0 24px; display: flex; align-items: center; background: #fff">
        <n-breadcrumb>
          <n-breadcrumb-item>首页</n-breadcrumb-item>
          <n-breadcrumb-item>{{ currentTitle }}</n-breadcrumb-item>
        </n-breadcrumb>
      </n-layout-header>
      <n-layout-content content-style="padding: 24px;" :native-scrollbar="false">
        <router-view />
      </n-layout-content>
    </n-layout>
  </n-layout>
</template>

<script setup>
import { h, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NIcon } from 'naive-ui'
import { ListOutline, WalletOutline, DocumentTextOutline } from '@vicons/ionicons5'

const router = useRouter()
const route = useRoute()

const activeKey = computed(() => route.name)
const currentTitle = computed(() => route.meta?.title || '')

function renderIcon(icon) {
  return () => h(NIcon, null, { default: () => h(icon) })
}

const menuOptions = [
  {
    label: '订单管理',
    key: 'OrderList',
    icon: renderIcon(ListOutline)
  },
  {
    label: '支付日志',
    key: 'PayLog',
    icon: renderIcon(DocumentTextOutline)
  }
]

function handleMenuSelect(key) {
  if (key === 'OrderList') router.push('/orders')
  else if (key === 'PayLog') router.push('/logs')
}
</script>
