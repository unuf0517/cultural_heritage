<template>
  <main class="auth-layout" id="main-content">
    <aside class="heritage-hero" aria-label="非遗文化管理平台">
      <div class="hero-brand"><span class="seal" aria-hidden="true">非</span><span>非遗文化管理平台</span></div>
      <div class="hero-copy"><p class="hero-title">非遗传承</p><p class="hero-caption">发现传统技艺，记录文化传承。</p></div>
    </aside>
    <section class="auth-panel" aria-labelledby="login-heading">
      <div class="login-card">
        <div class="card-top">
          <span class="card-brand" aria-hidden="true"><span class="seal">非</span></span>
          <router-link class="switch-link" :to="isAdmin ? '/' : '/admin/login'">
            {{ isAdmin ? '用户登录' : '管理员登录' }} <span aria-hidden="true">↗</span>
          </router-link>
        </div>
        <h1 id="login-heading">{{ isAdmin ? '管理员登录' : '用户登录' }}</h1>
        <p class="intro">{{ isAdmin ? '使用平台管理员账号进入管理端。' : '通过邮箱验证码进入非遗文化平台。' }}</p>
        <form @submit.prevent="submit" :aria-busy="submitting ? 'true' : 'false'">
          <template v-if="isAdmin">
            <label for="username">用户名</label>
            <input id="username" v-model.trim="username" autocomplete="username" required maxlength="50" placeholder="输入管理员用户名" :disabled="submitting">
            <label for="password">密码</label>
            <div class="inline-field password-field">
              <input id="password" v-model="password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password" required minlength="8" maxlength="64" placeholder="输入管理员密码" :disabled="submitting">
              <button type="button" class="reveal" :aria-pressed="showPassword ? 'true' : 'false'" @click="showPassword = !showPassword">{{ showPassword ? '隐藏' : '显示' }}</button>
            </div>
            <label for="captcha">图形验证码</label>
            <div class="inline-field">
              <input id="captcha" v-model.trim="code" autocomplete="off" required maxlength="10" placeholder="输入图片中的字符" :disabled="submitting">
              <button class="captcha-button" type="button" :disabled="loadingCaptcha || submitting" aria-label="刷新图形验证码" @click="refreshCaptcha()">
                <img v-if="captcha" :src="captcha.image" alt="管理员登录图形验证码">
                <span v-else>{{ loadingCaptcha ? '加载中' : '获取验证码' }}</span>
              </button>
            </div>
          </template>
          <template v-else>
            <label for="email">邮箱</label>
            <input id="email" v-model.trim="email" type="email" autocomplete="email" required maxlength="128" placeholder="输入你的邮箱" :disabled="submitting || sending">
            <label for="code">邮箱验证码</label>
            <div class="inline-field">
              <input id="code" v-model.trim="code" inputmode="numeric" autocomplete="one-time-code" required pattern="[0-9]{6}" maxlength="6" placeholder="输入 6 位数字" :disabled="submitting">
              <button type="button" class="secondary" :disabled="sending || count > 0 || submitting" @click="sendCode">
                {{ sending ? '发送中' : count ? count + ' 秒后重发' : '发送验证码' }}
              </button>
            </div>
          </template>
          <p v-if="error" class="message error" role="alert">{{ error }}</p>
          <p v-else-if="notice" class="message notice" role="status">{{ notice }}</p>
          <button type="submit" class="primary" :disabled="submitting || sending || (isAdmin && !captcha)">{{ submitting ? '登录中…' : '登录' }}</button>
        </form>
        <p class="card-foot">{{ isAdmin ? '平台账号与入驻审批在管理端处理。' : '商家使用同一账号登录，在个人中心进入工作台。' }}</p>
      </div>
    </section>
  </main>
</template>

<script lang="ts">
import Vue from 'vue'
import { auth, Captcha, LoginArea, saveSession } from '../api/auth'

export default Vue.extend({
  data() {
    return {
      username: '', password: '', email: '', code: '', count: 0, timer: 0,
      showPassword: false, captcha: null as Captcha | null, loadingCaptcha: false,
      submitting: false, sending: false, error: '', notice: '', disposed: false
    }
  },
  computed: {
    isAdmin(): boolean { return this.$route.name === 'admin-login' }
  },
  mounted() {
    if (this.isAdmin) this.refreshCaptcha()
  },
  beforeDestroy() {
    this.disposed = true
    window.clearInterval(this.timer)
  },
  methods: {
    async refreshCaptcha(keepError = false): Promise<void> {
      this.loadingCaptcha = true
      this.code = ''
      this.captcha = null
      if (!keepError) this.error = ''
      try {
        const captcha = await auth.captcha()
        if (!this.disposed) this.captcha = captcha
      } catch (error) {
        if (!keepError) this.error = (error as Error).message
      } finally {
        this.loadingCaptcha = false
      }
    },
    async sendCode(): Promise<void> {
      const field = this.$el.querySelector<HTMLInputElement>('#email')
      if (!field || !field.reportValidity() || this.sending || this.count) return
      this.sending = true
      this.error = ''
      this.notice = ''
      try {
        await auth.sendEmail(this.email)
        if (this.disposed) return
        this.notice = '如果该邮箱可用于登录，你将收到验证码。'
        this.count = 60
        this.timer = window.setInterval(() => {
          this.count -= 1
          if (!this.count) window.clearInterval(this.timer)
        }, 1000)
      } catch (error) {
        this.error = (error as Error).message
      } finally {
        this.sending = false
      }
    },
    async submit(): Promise<void> {
      if (this.submitting || (this.isAdmin && !this.captcha)) return
      this.submitting = true
      this.error = ''
      this.notice = ''
      const area: LoginArea = this.isAdmin ? 'admin' : 'user'
      try {
        const result = area === 'admin' && this.captcha
          ? await auth.adminLogin(this.username, this.password, this.captcha.captchaId, this.code)
          : await auth.userLogin(this.email, this.code)
        if (this.disposed) return
        saveSession(area, result)
        await this.$router.replace(area === 'admin' ? '/admin/profile' : '/profile')
      } catch (error) {
        if (this.disposed) return
        this.error = (error as Error).message
        if (area === 'admin') await this.refreshCaptcha(true)
      } finally {
        this.submitting = false
      }
    }
  }
})
</script>
