const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    proxy: {
      '/api/v1': {
        // TODO 后端使用其他地址时填写 HERITAGE_DEV_API_TARGET。
        target: process.env.HERITAGE_DEV_API_TARGET || 'http://localhost:9000',
        changeOrigin: true
      }
    }
  }
})
