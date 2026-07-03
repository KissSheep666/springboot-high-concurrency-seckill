import request from './request'

export function getGoodsList() {
  return request.get('/goods/list')
}

export function getGoodsDetail(goodsId) {
  return request.get(`/goods/detail/${goodsId}`)
}
