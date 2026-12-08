<template>
  <router-view></router-view>
  <rt-tab-bar :blnShow="showTabBar"/>
</template>

<script>
import RtTabBar from "./components/bottom/RtTabBar.vue";
export default {
  name: 'App',
  components: {
    RtTabBar
  },
  computed: {
    // 响应式跟随当前路由，页面切换时 tabbar 显隐实时更新
    showTabBar() {
      return !!this.$route.meta.showTabBar
    }
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

h3,
p {
  padding: 0;
  margin: 0;
}
</style>
