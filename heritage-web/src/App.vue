<template>
  <div>
    <a class="skip-link" href="#main-content" @click.prevent="focusMain">跳到主要内容</a>
    <router-view :key="$route.path"/>
  </div>
</template>

<script lang="ts">
import Vue from 'vue'

export default Vue.extend({
  methods: {
    focusMain(): void {
      const main = document.getElementById('main-content')
      if (!main) return
      main.setAttribute('tabindex', '-1')
      main.focus()
    }
  }
})
</script>
