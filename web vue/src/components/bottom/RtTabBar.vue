<template>
    <!-- route 模式：高亮由当前路由决定，与页面内容始终一致 -->
    <van-tabbar route v-show="blnShow">
        <van-tabbar-item replace to="/" icon="home-o">首页</van-tabbar-item>
        <van-tabbar-item replace to="/cate" icon="apps-o">分类</van-tabbar-item>
        <van-tabbar-item replace to="/news" icon="guide-o">动态</van-tabbar-item>
        <van-tabbar-item replace to="/my" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
</template>
<script>
export default {
    props: ["blnShow"],
}
</script>
