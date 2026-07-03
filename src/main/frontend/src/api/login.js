import request from './request'
import { inputPassToFormPass } from '../utils/md5.js'

/** 登录：前端自动执行第一次 MD5 */
export function login(mobile, password) {
  return request.post('/login', { mobile, password: inputPassToFormPass(password) })
}
