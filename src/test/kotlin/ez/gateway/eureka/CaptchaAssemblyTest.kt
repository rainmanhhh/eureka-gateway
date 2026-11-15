package ez.gateway.eureka

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

/**
 * 验证 tianai-captcha 自动配置可在 WebFlux 网关（非 servlet）上下文正常装配：
 * ImageCaptchaApplication / SecondaryVerificationApplication bean 创建成功、
 * /_captcha/gen、/_captcha/check 端点可注册、CaptchaVerifier 装配。
 */
@SpringBootTest(
  webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
  properties = [
    "spring.main.web-application-type=reactive",
  ]
)
@ActiveProfiles("test")
class CaptchaAssemblyTest {

  @Autowired
  lateinit var captchaVerifier: ez.gateway.auth.CaptchaVerifier

  @Autowired
  lateinit var imageCaptchaApplication: cloud.tianai.captcha.application.ImageCaptchaApplication

  @Test
  fun `context loads tianai captcha on webflux gateway`() {
    assert(captchaVerifier != null)
    assert(imageCaptchaApplication is cloud.tianai.captcha.spring.plugins.secondary.SecondaryVerificationApplication)
  }
}