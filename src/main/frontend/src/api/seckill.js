import request from './request'

/** 获取验证码图片 URL */
export function getVerifyCodeUrl(goodsId) {
  return `/miaosha/verifyCode?goodsId=${goodsId}`
}

/** 获取隐藏秒杀路径 */
export function getSeckillPath(goodsId, verifyCode) {
  return request.get('/miaosha/path', { params: { goodsId, verifyCode } })
}

/** 执行秒杀 */
export function doSeckill(path, goodsId) {
  return request.post(`/miaosha/${path}/do_miaosha`, null, { params: { goodsId } })
}

/** 轮询秒杀结果 */
export function getSeckillResult(goodsId) {
  return request.get('/miaosha/result', { params: { goodsId } })
}
