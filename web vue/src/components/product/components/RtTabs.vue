<template>
    <van-tabs v-model:active="active">
        <van-tab title="图文详情">
            <div class="item" v-for="(item, index) in product.detailImages" :key="index">
                <van-image fit="fill" :src="getImageUrl(item)" />
            </div>
        </van-tab>
        <van-tab title="参数">
            <div class="detail">
                <h3>商品规格</h3>
                <div v-if="product.specifications && Object.keys(product.specifications).length > 0">
                    <div v-for="(value, key) in product.specifications" :key="key" class="spec-item">
                        <strong>{{ key }}:</strong> 
                        <span>{{ value }}</span>
                    </div>
                </div>
                <div v-else>
                    <p>暂无规格参数</p>
                </div>
                
                <h3>商品描述</h3>
                <p>{{ product.description || '暂无描述' }}</p>
            </div>
        </van-tab>
    </van-tabs>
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
    data() {
        return {
            active: 0
        }
    }
}
</script>
<style>
.detail {
    padding: 15px 20px;
    color: #515151;
    margin-bottom: 50px;
}

.detail h3 {
    padding: 10px 0;
    border-bottom: solid 1px #ccc;
    margin-bottom: 10px;
}

.spec-item {
    margin-bottom: 10px;
    line-height: 1.6;
}

.spec-item strong {
    display: inline-block;
    width: 80px;
    vertical-align: top;
}

.spec-item span {
    display: inline-block;
    width: calc(100% - 90px);
}
</style>