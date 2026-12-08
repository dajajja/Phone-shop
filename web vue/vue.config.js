// vue.config.js
// 后端已配置 server.servlet.context-path: /api
// 前端请求路径保持 PPT 原样（/product/list、/uploads/images/...），由代理重写到 /api 前缀
module.exports = {
  publicPath: process.env.NODE_ENV === 'production' ? './' : '/',
  // 开发环境代理：前端 8080 -> 后端 8081（context-path = /api）
  devServer: {
    port: 8080,
    proxy: {
      '/user': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: { '^/user': '/api/user' }
      },
      '/product': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: { '^/product': '/api/product' }
      },
      '/category': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: { '^/category': '/api/category' }
      },
      '/cart': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: { '^/cart': '/api/cart' }
      },
      '/address': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: { '^/address': '/api/address' }
      },
      '/order': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: { '^/order': '/api/order' }
      },
      '/uploads': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        pathRewrite: { '^/uploads': '/api/uploads' }
      }
    }
  },
  configureWebpack: {
    module: {
      rules: [
        {
          test: /\.mjs$/,
          include: /node_modules/,
          type: "javascript/auto"
        }
      ]
    }
  }
}
