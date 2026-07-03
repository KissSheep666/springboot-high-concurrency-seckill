<template>
  <div>
    <h3>秒杀商品列表</h3>
    <div class="row">
      <div v-for="g in goodsList" :key="g.id" class="col-sm-6 col-md-4">
        <div class="thumbnail goods-card" @click="$router.push(`/goods/${g.id}`)">
          <img :src="g.goodsImg" :alt="g.goodsName" style="height:160px;width:100%;object-fit:cover" />
          <div class="caption">
            <h4>{{ g.goodsName }}</h4>
            <p class="text-muted">{{ g.goodsTitle }}</p>
            <p>
              <span class="text-danger h4">¥{{ g.miaoshaPrice }}</span>
              <del class="text-muted">¥{{ g.goodsPrice }}</del>
            </p>
            <Countdown :seconds="g.remainSeconds || 0" :status="g.miaoshaStatus || 0" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getGoodsList } from '../api/goods.js'
import Countdown from '../components/Countdown.vue'

const goodsList = ref([])
onMounted(async () => {
  const res = await getGoodsList()
  goodsList.value = res.data
})
</script>

<style scoped>
.goods-card { cursor: pointer; transition: transform .2s; }
.goods-card:hover { transform: translateY(-3px); box-shadow: 0 4px 15px rgba(0,0,0,.15); }
</style>
