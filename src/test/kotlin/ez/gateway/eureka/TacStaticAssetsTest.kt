package ez.gateway.eureka

import org.junit.jupiter.api.Test
import org.springframework.core.io.ClassPathResource

/**
 * 验证 tianai 前端 SDK（tac-web 1.5.6 + POW 定制 css）已内置到网关 classpath，
 * 经 Spring Boot WebFlux 默认静态映射（任意路径 → classpath:/static/）
 * 可通过 `/_captcha/tac/` 与其子路径（如 `/js/load.js`）访问。
 * 注意：不提供根路径 `/tac/`（通配子路径），避免与其他服务契约冲突。
 */
class TacStaticAssetsTest {

  private val expected = listOf(
    "static/_captcha/tac/js/load.js",
    "static/_captcha/tac/js/tac.min.js",
    "static/_captcha/tac/css/tac.css",
    "static/_captcha/tac/images/dun.jpeg",
    "static/_captcha/tac/README.md",
  )

  @Test
  fun `tac sdk static assets are bundled under _captcha namespace`() {
    expected.forEach { path ->
      val res = ClassPathResource(path)
      assert(res.exists()) { "missing: $path" }
      assert(res.contentLength() > 0) { "empty: $path" }
    }
  }

  @Test
  fun `no root path tac static directory is bundled`() {
    // 旧前缀 /tac/(通配子路径) 不随包发布（static/tac 不存在），避免与业务路径冲突
    assert(!ClassPathResource("static/tac").exists())
  }
}