package ez.gateway.captcha

import cloud.tianai.captcha.application.ImageCaptchaApplication
import cloud.tianai.captcha.application.vo.ImageCaptchaVO
import cloud.tianai.captcha.common.constant.CaptchaTypeConstant
import cloud.tianai.captcha.common.response.ApiResponse
import cloud.tianai.captcha.validator.common.model.dto.ImageCaptchaTrack
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 人机验证（tianai）生成与校验出口，由网关本地提供（业务服务零 tianai 依赖）。
 * - POST /_captcha/gen   → 生成验证码（默认 POW），返回 id / 类型 / POW 参数
 * - POST /_captcha/check → 提交 POW 结果/轨迹，成功后返回 { id }（id 即一次性凭证，供 X-Captcha-Id 请求头）
 *
 * 需开启 captcha.secondary.enabled=true：check 匹配成功会由 SecondaryVerificationApplication
 * 自动写入二次凭证（keyPrefix 默认 captcha:secondary），网关 CaptchaFilter 消费时一次性校验并删除。
 * POW 模式无需图片资源；滑块模式需另配背景图资源。
 */
@RestController
@RequestMapping("/_captcha")
class CaptchaController(
  private val imageCaptchaApplication: ImageCaptchaApplication,
) {

  @PostMapping("/gen")
  fun gen(@RequestParam(value = "type", required = false) type: String?): ApiResponse<ImageCaptchaVO> {
    return imageCaptchaApplication.generateCaptcha(type ?: CaptchaTypeConstant.POW)
  }

  @PostMapping("/check")
  fun check(@RequestBody data: CaptchaTrackReq): ApiResponse<*> {
    val track = data.data ?: return ApiResponse.ofCheckError<Any>("验证数据缺失")
    val response = imageCaptchaApplication.matching(data.id, track)
    return if (response.isSuccess) ApiResponse.ofSuccess(mapOf("id" to data.id)) else response
  }

  /** 前端 SDK 提交结构：{ id, data }；data 字段即当前验证码的轨迹/POW 结果（对象名沿用 tianai 的 ImageCaptchaTrack） */
  data class CaptchaTrackReq(
    val id: String,
    val data: ImageCaptchaTrack? = null,
  )
}