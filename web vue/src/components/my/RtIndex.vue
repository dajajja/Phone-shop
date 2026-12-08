<template>
    <van-nav-bar title="个人中心" />
    <rt-info />
    <rt-order />
    <rt-list />
</template>
<script>
import RtInfo from './components/RtInfo.vue';
import RtOrder from './components/RtOrder.vue';
import RtList from './components/RtList.vue';
export default {
    components:{
        RtInfo,
        RtOrder,
        RtList
    }
}
</script>
<style scoped></style>