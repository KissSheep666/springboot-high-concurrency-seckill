<template>
  <div v-if="goods">
    <div class="row detail-box">
      <div class="col-sm-6">
        <img :src="goods.goodsImg" :alt="goods.goodsName" style="width:100%;border-radius:8px" />
      </div>
      <div class="col-sm-6">
        <h2>{{ goods.goodsName }}</h2>
        <p class="text-muted">{{ goods.goodsTitle }}</p>
        <p>
          <span class="text-danger h2">¥{{ goods.miaoshaPrice }}</span>
          <del>¥{{ goods.goodsPrice }}</del>
        </p>
        <Countdown :seconds="remainSeconds" :status="miaoshaStatus" />

        <div v-if="miaoshaStatus === 1" class="seckill-area">
          <!-- 验证码 -->
          <div class="form-inline">
            <img :src="verifyCodeUrl" @click="refreshCode" style="height:40px;cursor:pointer" title="点击刷新" />
            <input v-model="verifyCode" class="form-control" placeholder="输入验证码结果" style="width:120px;margin-left:10px" />
          </div>
          <button class="btn btn-danger btn-block" @click="doSeckill" :disabled="seckilling" style="margin-top:15px">
            {{ seckilling ? '秒杀中...' : '立即秒杀' }}
          </button>
        </div>
        <p v-if="resultMsg" class="alert" :class="resultType">{{ resultMsg }}</p>
      </div>
    </div>
    <p class="text-muted" v-html="goods.goodsDetail" style="margin-top:20px"></p>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getGoodsDetail } from '../api/goods.js'
import { getVerifyCodeUrl, getSeckillPath, doSeckill as doSeckillApi, getSeckillResult } from '../api/seckill.js'
import Countdown from '../components/Countdown.vue'

import { useRouter } from 'vue-router'

const props = defineProps({ id: String })
const router = useRouter()
const goods = ref(null)
const miaoshaStatus = ref(0)
const remainSeconds = ref(0)
const verifyCode = ref('')
const verifyCodeUrl = ref('')
const seckilling = ref(false)
const resultMsg = ref('')
const resultType = ref('alert-info')

let pollingTimer = null

onMounted(async () => {
  const res = await getGoodsDetail(props.id)
  goods.value = res.data.goodsVo
  miaoshaStatus.value = res.data.miaoshaStatus
  remainSeconds.value = res.data.remainSeconds
  if (miaoshaStatus.value === 1) {
    verifyCodeUrl.value = getVerifyCodeUrl(props.id) + '&t=' + Date.now()
  }
})

function refreshCode() {
  verifyCodeUrl.value = getVerifyCodeUrl(props.id) + '&t=' + Date.now()
}

async function doSeckill() {
  seckilling.value = true
  resultMsg.value = ''
  try {
    // 1.获取隐藏路径
    const pathRes = await getSeckillPath(props.id, Number(verifyCode.value) || 0)
    const path = pathRes.data
    // 2.执行秒杀
    await doSeckillApi(path, props.id)
    resultMsg.value = '排队中，正在获取结果...'
    resultType.value = 'alert-info'
    // 3.轮询结果
    pollingTimer = setInterval(async () => {
      try {
        const res = await getSeckillResult(props.id)
        if (res.data > 0) {
          clearInterval(pollingTimer)
          resultMsg.value = `秒杀成功！订单号：${res.data}`
          resultType.value = 'alert-success'
          setTimeout(() => router.push(`/order/${res.data}`), 2000)
        } else if (res.data === -1) {
          clearInterval(pollingTimer)
          resultMsg.value = '秒杀失败，商品已售罄'
          resultType.value = 'alert-danger'
          seckilling.value = false
        }
        // res.data === 0：继续排队
      } catch (e) {
        clearInterval(pollingTimer)
        resultMsg.value = e.message || '秒杀失败'
        resultType.value = 'alert-danger'
        seckilling.value = false
      }
    }, 500)
  } catch (e) {
    resultMsg.value = e.message || '秒杀失败'
    resultType.value = 'alert-danger'
    seckilling.value = false
  }
}
</script>

<style scoped>
.detail-box { background: #fff; padding: 20px; border-radius: 8px; }
.seckill-area { margin-top: 15px; padding-top: 15px; border-top: 1px solid #eee; }
</style>
