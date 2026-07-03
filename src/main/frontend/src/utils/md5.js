/**
 * 前端 MD5 加密工具
 *
 * 对应后端 MD5Utils.inputPassToFormPass 逻辑
 * salt = "1a2b3c4d"
 * 拼接规则：salt.charAt(0)+salt.charAt(2)+inputPass+salt.charAt(5)+salt.charAt(4)
 *          = "1" + "a" + inputPass + "c" + "b"
 */
import md5 from 'js-md5'

const SALT = '1a2b3c4d'

/** 明文密码 → 第一次 MD5 后的表单密码 */
export function inputPassToFormPass(inputPass) {
  const str = SALT.charAt(0) + SALT.charAt(2) + inputPass + SALT.charAt(5) + SALT.charAt(4)
  return md5(str)
}
