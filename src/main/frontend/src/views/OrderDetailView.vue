<template>
  <div v-if="order" class="order-box">
    <h3>订单详情</h3>
    <table class="table table-bordered">
      <tr><th>订单编号</th><td>{{ order.id }}</td></tr>
      <tr><th>商品名称</th><td>{{ order.goodsName }}</td></tr>
      <tr><th>数量</th><td>{{ order.goodsCount }}</td></tr>
      <tr><th>单价</th><td>¥{{ order.goodsPrice }}</td></tr>
      <tr><th>状态</th><td>{{ statusText }}</td></tr>
      <tr><th>下单时间</th><td>{{ order.createDate }}</td></tr>
    </table>
  </div>
  <p v-else class="text-center text-muted">加载中...</p>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../api/request.js'

const props = defineProps({ id: String })
const order = ref(null)

const statusMap = { 0:'新建未支付', 1:'已支付', 2:'已发货', 3:'已收货', 4:'已退货', 5:'完成' }
const statusText = computed(() => statusMap[order.value?.status] || '未知')

onMounted(async () => {
  const res = await request.get('/order/detail', { params: { orderId: props.id } })
  order.value = res.data.order
})
</script>

<style scoped>
.order-box { background: #fff; padding: 20px; border-radius: 8px; }
</style>
