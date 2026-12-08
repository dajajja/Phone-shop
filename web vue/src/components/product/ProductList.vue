<template>
  <div class="product-list">
    <van-nav-bar title="商品列表" left-text="返回" left-arrow @click-left="onClickLeft" />
    
    <div class="action-bar">
      <van-button type="primary" icon="plus" @click="goToAddProduct">添加商品</van-button>
    </div>
    
    <!-- 搜索栏 -->
    <van-search
      v-model="searchParams.productName"
      placeholder="请输入商品名称"
      @search="onSearch"
      @clear="onSearch"
    />
    
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <van-dropdown-menu>
        <van-dropdown-item v-model="searchParams.categoryId" :options="categoryOptions" @change="onFilterChange" />
        <van-dropdown-item v-model="searchParams.status" :options="statusOptions" @change="onFilterChange" />
      </van-dropdown-menu>
    </div>
    
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <van-cell 
          v-for="product in productList" 
          :key="product.productId" 
          class="product-item"
        >
          <div class="product-content"
          @click="goToProductDetail(product.productId)">
            <van-image
              :src="getImageUrl(product.imageUrl)"
              width="80"
              height="80"
              fit="cover"
            />
            <div class="product-info">
              <h4>{{ product.productName }}</h4>
              <p class="category">{{ product.categoryName }}</p>
              <p class="price">￥{{ product.price }}</p>
              <p class="stock">库存: {{ product.stock }}</p>
              <p class="status" :class="{ 'status-on': product.status === 1, 'status-off': product.status === 0 }">
                {{ product.status === 1 ? '上架' : '下架' }}
              </p>
            </div>
           </div>
           <p style="margin-top: 10px;">
              <span @click="goToEditProduct(product.productId)" style="background-color: antiquewhite;padding:3px;" >
                编辑
              </span>&nbsp;&nbsp;
              <span @click="confirmDelete(product.productId, product.productName)" style="background-color: antiquewhite;padding:3px;">
                删除
              </span>
            </p>
        </van-cell>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showFailToast, showConfirmDialog } from 'vant'
import request from '@/utils/request'

export default {
  name: 'ProductList',
  setup() {
    const router = useRouter()
    
    const loading = ref(false)
    const finished = ref(false)
    const refreshing = ref(false)
    const currentPage = ref(1)
    
    // 搜索参数
    const searchParams = reactive({
      productName: '',
      categoryId: '',
      status: '',
      page: 1,
      size: 10
    })
    
    // 分类选项
    const categoryOptions = ref([
      { text: '全部分类', value: '' },
      { text: '手机数码', value: 1 },
      { text: '电脑办公', value: 2 },
      { text: '服装鞋帽', value: 3 },
      { text: '食品生鲜', value: 4 },
      { text: '美妆护肤', value: 5 },
      { text: '母婴玩具', value: 6 },
      { text: '运动户外', value: 7 },
      { text: '汽车用品', value: 8 }
    ])
    
    // 状态选项
    const statusOptions = ref([
      { text: '全部状态', value: '' },
      { text: '上架', value: 1 },
      { text: '下架', value: 0 }
    ])
    
    // 商品列表
    const productList = ref([])
    
    // 返回上一页
    const onClickLeft = () => {
      router.back()
    }
    
    // 前往添加商品页面
    const goToAddProduct = () => {
      router.push('/product/add')
    }
       // 前往编辑商品页面
    const goToEditProduct = (productId) => {
      router.push(`/product/edit/${productId}`)
    }
    
    // 确认删除商品
    const confirmDelete = (productId, productName) => {
      showConfirmDialog({
        title: '确认删除',
        message: `确定要删除商品「${productName}」吗？此操作不可恢复。`,
      })
      .then(() => {
        deleteProduct(productId)
      })
      .catch(() => {
        // 取消删除
        console.log('取消删除')
      })
    }
    
    // 删除商品
    const deleteProduct = async (productId) => {
     try {
    const token = localStorage.getItem('token');
    const response = await request.delete(`/product/delete/${productId}`, {
      headers: { Authorization: `Bearer ${token}` }
    });
    
    if (response.code === 200) {
      showSuccessToast('删除成功');
      // 直接在前端列表中移除该商品
      productList.value = productList.value.filter(
        item => item.productId !== productId
      );
    }
      } catch (error) {
        console.error('删除商品失败', error)
        showFailToast('删除失败')
      }
    }
    // 前往商品详情页
    const goToProductDetail = (productId) => {
      router.push(`/product/detail/${productId}`)
    }
    
    // 搜索商品
    const onSearch = () => {
      productList.value = []
      currentPage.value = 1
      searchParams.page = 1
      finished.value = false
      loadProducts(true)
    }
    
    // 筛选改变
    const onFilterChange = () => {
      onSearch()
    }
    
    // 加载商品列表
    const loadProducts = async (reset = false) => {
      try {
        loading.value = true;
        
        // 重置逻辑优化
        if (reset) {
          productList.value = [];
          currentPage.value = 1;
          searchParams.page = 1;
          finished.value = false;
        }

        const response = await request.get('/product/list', {
          params: {
            ...searchParams,
            page: currentPage.value
          }
        });

        if (response.code === 200) {
          const data = response.data;
          
          // 修复数据重复问题
          if (reset) {
            productList.value = data.records;
          } else {
            productList.value = [...productList.value, ...data.records];
          }

          // 检查是否已加载所有数据
          if (data.records.length < searchParams.size) {
            finished.value = true;
          } else {
            currentPage.value++;
          }
        }
      } finally {
        loading.value = false;
        refreshing.value = false;
      }
    }
    
    // 下拉刷新
    const onRefresh = () => {
      loadProducts(true).then(() => {
        showSuccessToast('刷新成功');
      });
    }
    
    // 上拉加载更多
    const onLoad = () => {
      loadProducts();
    }
    
    const getImageUrl = (relativePath) => {
      if (!relativePath) return 'http://localhost:8081/api/uploads/images/no.jpg';
      
      // 如果已经是完整URL，直接返回
      if (relativePath.startsWith('http')) {
        return relativePath;
      }
      
      // 否则拼接基础URL
      return `http://localhost:8081/api${relativePath}`;
    };
    
    // 组件挂载时加载数据
    onMounted(() => {
      loadProducts(true)
    })
    
    return {
      productList,
      searchParams,
      categoryOptions,
      statusOptions,
      loading,
      finished,
      refreshing,
      onClickLeft,
      goToAddProduct,
      goToProductDetail, // 导出方法
      goToEditProduct,
      confirmDelete,
      onSearch,
      onFilterChange,
      onRefresh,
      onLoad,
      getImageUrl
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

.filter-bar {
  margin-bottom: 10px;
}

.product-item {
  padding: 10px;
  cursor: pointer; /* 添加指针样式表明可点击 */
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

.category {
  color: #666;
  font-size: 14px;
  margin: 5px 0;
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

.product-actions {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-left: 10px;
}
</style>