<template>
    <van-grid :column-num="2" class="prod-grid">
        <van-grid-item v-for="item in prods" :key="item.productId" @click="enter(item.productId)" class="prod-item">
            <van-image :src="imgUrl(item.imageUrl)" />
            <h3>{{ item.productName }}</h3>
            <p>{{ item.description }}</p>
            <div class="price">&yen;{{ item.price }}</div>
        </van-grid-item>
    </van-grid>
</template>
<script>
import { productApi } from "@/api/product"
export default {
    data() {
        return {
            prods: []
        }
    },
    created() {
        this.loadProds()
    },
    methods: {
        async loadProds() {
            try {
                const res = await productApi.getProductPage({ pageNum: 1, pageSize: 8 });
                if (res.data.code === 200) {
                    const list = res.data.data.records || [];
                    // 只取上架商品，首页固定展示前 4 条
                    this.prods = list.filter(item => item.status === 1).slice(0, 4);
                }
            } catch (e) {
                this.prods = [];
            }
        },
        imgUrl(path) {
            if (!path) return "http://localhost:8081/api/uploads/images/no.jpg";
            return `http://localhost:8081/api${path}`;
        },
        enter(id) {
            this.$router.push({
                path: `/product/detail/${id}`
            })
        }
    }
}
</script>
<style scoped>
.prod-grid {
    margin-bottom: 50px;
}

.prod-item h3 {
    font-size: 15px;
    margin: 5px 0;
}

.prod-item p {
    font-size: 13px;
    color: #ccc;
    margin-bottom: 5px;
}

.prod-item .price {
    font-size: 14px;
    color: red;
}
</style>
