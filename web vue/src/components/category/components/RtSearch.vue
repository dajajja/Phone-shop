<template>
    <van-search v-model="searchkey" @input="onInputSearch" placeholder="请输入类别名称" />
</template>
<script>
export default {
    data() {
        return {
            searchkey: ""
        }
    },
    methods: {
        onInputSearch() {
            this.$emit("onInputSearch", this.searchkey)
        }
    }
}
</script>