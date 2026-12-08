<template>
    <van-swipe class="rt-swipe" :autoplay="3000" indicator-color="white">
        <van-swipe-item v-for="(item, index) in images" :key="index">
            <van-image width="100%" height="100%" fit="contain" :src="getImageUrl(item)" />
        </van-swipe-item>
    </van-swipe>
</template>
<script>
export default {
    props: ["id", "product"],
    methods: {
        getImageUrl(relativePath) {
            if (!relativePath) return 'http://localhost:8081/api/uploads/images/no.jpg';
            if (relativePath.startsWith('http')) return relativePath;
            return `http://localhost:8081/api${relativePath}`;
        }
    },
    computed: {
        images() {
            if (!this.product) return ['http://localhost:8081/api/uploads/images/no.jpg']
            
            const images = []
            
            // 添加主图
            if (this.product.imageUrl) {
                images.push(this.product.imageUrl)
            }
            
            // 添加详情图片
            if (this.product.detailImages && Array.isArray(this.product.detailImages)) {
                images.push(...this.product.detailImages)
            }
            
            return images.length > 0 ? images : ['http://localhost:8081/api/uploads/images/no.jpg']
        }
    }
}
</script>
<style scoped>
.rt-swipe {
    height: 320px;
    margin-top: -5px;
}

.rt-swipe .van-swipe-item {
    color: #fff;
    font-size: 20px;
    text-align: center;
}
</style>