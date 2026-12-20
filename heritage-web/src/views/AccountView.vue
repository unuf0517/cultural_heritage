<template>
  <main class="account-shell" id="main-content">
    <header class="account-bar">
      <div class="account-brand"><span class="seal" aria-hidden="true">非</span> 非遗文化管理平台</div>
      <button type="button" class="secondary" @click="logout" :disabled="busy">退出登录</button>
    </header>
    <section class="account-content" :aria-busy="busy ? 'true' : 'false'">
      <router-link v-if="workspace" class="switch-link" to="/profile">返回个人中心</router-link>
      <h1>{{ workspace ? '商家工作台' : isAdmin ? '管理端' : '个人中心' }}</h1>
      <p v-if="busy" role="status">正在加载账号信息…</p>
      <p v-if="error" role="alert" class="message error">{{ error }}</p>
      <template v-if="account && !workspace">
        <p class="intro">{{ account.nickname || account.username }}</p>
        <dl>
          <dt>身份</dt><dd>{{ role }}</dd>
          <dt v-if="account.email">邮箱</dt><dd v-if="account.email">{{ account.email }}</dd>
        </dl>
        <router-link v-if="account.accountType === 3 && !isAdmin" class="primary work-link" to="/merchant">进入商家工作台</router-link>
        <button v-if="!isAdmin" type="button" class="secondary" @click="load" :disabled="busy">刷新个人资料</button>
      </template>
      <template v-if="workspace && account">
        <p class="intro">{{ account.nickname || account.username }}</p>
        <h2>已授权的功能</h2>
        <ul v-if="menuNames.length" class="menu-list"><li v-for="(name, index) in menuNames" :key="index">{{ name }}</li></ul>
        <p v-else>当前没有已授权的工作台菜单。</p>
      </template>
    </section>
  </main>
</template>

<script lang="ts">
import Vue from 'vue'
import { Account, ApiError, auth, clearSession, loadSession, LoginArea, Menu } from '../api/auth'

function pageNames(menus: Menu[]): string[] {
  return menus.reduce<string[]>((names, menu) =>
    names.concat(menu.menuType === 2 ? [menu.name] : [], pageNames(menu.children)), [])
}

export default Vue.extend({
  data() { return { account: null as Account | null, menuNames: [] as string[], busy: true, error: '', disposed: false } },
  computed: {
    isAdmin(): boolean { return this.$route.name === 'admin-profile' },
    workspace(): boolean { return this.$route.name === 'merchant' },
    area(): LoginArea { return this.isAdmin ? 'admin' : 'user' },
    role(): string { return this.account?.accountType === 1 ? '管理员' : this.account?.accountType === 3 ? '商家' : '普通用户' }
  },
  mounted() { this.load() },
  beforeDestroy() { this.disposed = true },
  methods: {
    async toLogin(): Promise<void> {
      await this.$router.replace(this.area === 'admin' ? '/admin/login' : '/')
    },
    async load(): Promise<void> {
      const session = loadSession(this.area)
      if (!session) { await this.toLogin(); return }
      this.busy = true
      this.error = ''
      try {
        const account = await auth.profile(this.area, session.token)
        if (this.disposed) return
        if (this.workspace) {
          const menus = await auth.menus(false, session.token)
          if (this.disposed) return
          this.menuNames = pageNames(menus)
        }
        this.account = account
      } catch (error) {
        if (this.disposed) return
        if ((error as ApiError).status === 401) {
          clearSession(this.area)
          await this.toLogin()
        } else {
          this.account = null
          this.error = (error as Error).message
        }
      } finally {
        this.busy = false
      }
    },
    async logout(): Promise<void> {
      const session = loadSession(this.area)
      this.busy = true
      this.error = ''
      try {
        if (session) await auth.logout(session.token)
      } catch (error) {
        if ((error as ApiError).status !== 401) {
          this.error = (error as Error).message
          return
        }
      } finally {
        this.busy = false
      }
      clearSession(this.area)
      await this.toLogin()
    }
  }
})
</script>
