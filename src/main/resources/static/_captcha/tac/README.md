# tac —— tianai-captcha 前端 SDK（1.5.6）

行为验证码前端 SDK，配合后端 `tianai-captcha-springboot-starter 1.5.6`（base-info）。

- **版本**：1.5.6（与后端 starter 版本严格一致）
- **来源**：官方 release 包 `tac-web.zip`（tac.min.js + tac.css）—— https://gitee.com/dromara/tianai-captcha/releases/tag/tianai-captcha-1.5.6
- **load.js**：官方按需加载器 —— https://minio.tianai.cloud/public/static/tac-opensoure/load.js（`window.loadTAC` / `window.initTAC` 为同一方法）
- **文档**：https://doc.captcha.tianai.cloud/

## 目录结构

```
public/tac/
├── css/tac.css     # SDK 样式（load.js 按需注入）
├── js/tac.min.js   # SDK 主包
├── js/load.js      # 按需加载器（页面只引这一个，加载后调用 window.loadTAC）
└── images/         # SDK 内置图片（按钮/背景等）
```

## 使用方式

```ts
// LoginPanel.vue 忘记密码弹窗
const tac = await (window as any).loadTAC('/tac', {
  requestCaptchaDataUrl: `${gatewayUrl}/BASE-INFO-SERVER/pub/captcha/gen?type=POW`,
  validCaptchaUrl: `${gatewayUrl}/BASE-INFO-SERVER/pub/captcha/check`,
  bindEl: '#forgot-captcha-box',
  validSuccess: (res, _c, tac) => { tac.destroyWindow(); /* res.data.id 即 captchaId */ },
  validFail: (_res, _c, tac) => tac.reloadCaptcha(),
}, { logoUrl: null })
tac.init()
```

## 升级说明

- **前后端版本必须一致**（当前 1.5.6）。升级时：替换 `css/tac.css` + `js/tac.min.js`，同步升级后端 starter 版本，并回归 `/pub/captcha/gen`、`/pub/captcha/check` 链路
- 不升级时**不要**混用不同版本 SDK 与后端（track 数据结构可能变化）