package ez.gateway.captcha

import cloud.tianai.captcha.application.ImageCaptchaApplication
import cloud.tianai.captcha.spring.plugins.secondary.SecondaryVerificationApplication
import ez.gateway.auth.CaptchaVerifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * 人机验证一次性凭证校验器装配：对接 tianai 二次验证插件。
 * secondaryVerification(id) 对凭证做一次性校验并消费（get + delete）。
 * 未开启 captcha.secondary.enabled 时 imageCaptchaApplication 不是 SecondaryVerificationApplication，
 * verify 恒为 false——所有命中 type=captcha 规则的请求都会 403，故必须开启该配置。
 */
@Configuration
class CaptchaConfig {

  @Bean
  fun captchaVerifier(imageCaptchaApplication: ImageCaptchaApplication): CaptchaVerifier =
    CaptchaVerifier { captchaId ->
      (imageCaptchaApplication as? SecondaryVerificationApplication)?.secondaryVerification(captchaId) ?: false
    }
}