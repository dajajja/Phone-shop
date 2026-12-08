<template>
  <div class="product-list">
    <van-nav-bar title="商品列表" left-text="返回" left-arrow @click-left="onClickLeft" />
    
    <div class="action-bar">
      <van-button type="primary" icon="plus" @click="goToAddProduct">添加商品</van-button>
    </div>
     
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <van-cell v-for="product in productList" :key="product.productId" class="product-item">
          <div class="product-content">
            <van-image
              :src="product.imageUrl"
              width="80"
              height="80"
              fit="cover"
            />
            <div class="product-info">
              <h4>{{ product.productName }}</h4>
              <p class="price">￥{{ product.price }}</p>
              <p class="stock">库存: {{ product.stock }}</p>
              <p class="status" :class="{ 'status-on': product.status === 1, 'status-off': product.status === 0 }">
                {{ product.status === 1 ? '上架' : '下架' }}
              </p>
            </div>
          </div>
        </van-cell>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useProductStore } from '@/store/product'
import { showSuccessToast, showFailToast } from 'vant'

export default {
  name: 'ProductList',
  setup() {
    const router = useRouter()
    const productStore = useProductStore()
    
    const loading = ref(false)
    const finished = ref(false)
    const refreshing = ref(false)
    
    // 返回上一页
    const onClickLeft = () => {
      router.back()
    }
    
    // 前往添加商品页面
    const goToAddProduct = () => {
      router.push('/product/add')
    }
    
    // 加载商品列表
    const loadProducts = async () => {
      try {
        // 这里简化处理，实际应该调用分页接口
        // 暂时使用空列表
        productStore.productList = []
      } catch (error) {
        console.error('加载商品列表失败', error)
        showFailToast('加载商品列表失败')
      }
    }
    
    // 下拉刷新
    const onRefresh = () => {
      // 清空列表
      productStore.clearProductList()
      
      // 重新加载数据
      loadProducts().then(() => {
        refreshing.value = false
        showSuccessToast('刷新成功')
      })
    }
    
    // 上拉加载更多
    const onLoad = () => {
      // 这里简化处理，实际应该调用分页接口
      setTimeout(() => {
        loading.value = false
        finished.value = true
      }, 1000)
    }
    
    // 组件挂载时加载数据
    onMounted(() => {
      loadProducts()
    })
    
    return {
      productList: productStore.productList,
      loading,
      finished,
      refreshing,
      onClickLeft,
      goToAddProduct,
      onRefresh,
      onLoad
    }
  }
}
</script>

<style scoped>
.product-list {
  padding-bottom: 50px;
}

.action-bar {
  padding: 10px;
  background: #fff;
  border-bottom: 1px solid #ebedf0;
}

.product-item {
  padding: 10px;
}

.product-content {
  display: flex;
  align-items: center;
}

.product-info {
  margin-left: 10px;
  flex: 1;
}

.product-info h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
}

.price {
  color: #ff4444;
  font-weight: bold;
  margin: 5px 0;
}

.stock {
  color: #666;
  margin: 5px 0;
}

.status {
  display: inline-block;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.status-on {
  background: #e8f5e8;
  color: #07c160;
}

.status-off {
  background: #ffecec;
  color: #ff4444;
}
</style>