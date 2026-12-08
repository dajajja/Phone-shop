<template>
  <van-nav-bar title="分类" />
  <rt-search @onInputSearch="onInputSearch" />
  <div class="cate">
    <div class="cate-left">
      <rt-cate-left 
        :items="leftItems" 
        @onChange="onChange" 
        :loading="loading"
      />
    </div>
    <div class="cate-right">
      <div v-if="loading" class="loading">
        <van-loading size="24px">加载中...</van-loading>
      </div>
      <rt-cate-right v-else :items="curItems" />
    </div>
  </div>
</template>
   
<script> 
import { ref, onMounted } from 'vue'
import { useCategoryStore } from '@/store/category'
import RtSearch from "./components/RtSearch.vue";
import RtCateLeft from "./components/RtCateLeft.vue";
import RtCateRight from "./components/RtCateRight.vue";

export default {
  name: 'RtIndex',
  components: {
    RtSearch,
    RtCateLeft,
    RtCateRight
  },
  setup() {
    const categoryStore = useCategoryStore()
    const leftItems = ref([])
    const curItems = ref([])
    const searchkey = ref("")
    const loading = ref(false)
    
    // 加载分类数据
    const loadCategories = async () => {
      loading.value = true
      try {
        await categoryStore.fetchTopCategories()
        leftItems.value = categoryStore.topCategories.map(item => ({
          id: item.categoryId,
          name: item.categoryName
        }))
        
        // 默认显示第一个分类的商品
        if (leftItems.value.length > 0) {
          onChange(leftItems.value[0].id)
        }
      } catch (error) {
        console.error('加载分类失败', error)
      } finally {
        loading.value = false
      }
    }
    
    // 分类切换
    const onChange = (categoryId) => {
      // 这里暂时使用模拟数据，实际项目中应该根据分类ID从后端获取商品
      // 下一节课我们将实现商品接口
      const allProducts = [
        { id: 1, name: 'iPhone 14', src: '#', cid: categoryId },
        { id: 2, name: '华为 Mate 50', src: '#', cid: categoryId },
        { id: 3, name: '小米 13', src: '#', cid: categoryId },
        { id: 4, name: 'OPPO Find X5', src: '#', cid: categoryId },
        { id: 5, name: 'vivo X90', src: '#', cid: categoryId },
        { id: 6, name: '三星 Galaxy S23', src: '#', cid: categoryId },
      ]
      
      curItems.value = allProducts
    }
    
    // 搜索
    const onInputSearch = (key) => {
      searchkey.value = key
      // 这里暂时使用模拟数据，实际项目中应该调用搜索接口
      const allProducts = [
        { id: 1, name: 'iPhone 14', src: '#', cid: 1 },
        { id: 2, name: '华为 Mate 50', src: '#', cid: 1 },
        { id: 3, name: '小米 13', src: '#', cid: 1 },
        { id: 4, name: 'OPPO Find X5', src: '#', cid: 1 },
        { id: 5, name: 'vivo X90', src: '#', cid: 1 },
        { id: 6, name: '三星 Galaxy S23', src: '#', cid: 1 },
      ]
      
      if (key) {
        curItems.value = allProducts.filter(item => item.name.includes(key))
      } else {
        // 如果没有搜索关键词，显示当前分类的商品
        onChange(leftItems.value[0]?.id || 1)
      }
    }
    
    // 组件挂载时加载数据
    onMounted(() => {
      loadCategories()
    })
    
    return {
      leftItems,
      curItems,
      searchkey,
      loading,
      onInputSearch,
      onChange
    }
  }
}
</script>
   
<style scoped>
.cate {
  display: flex;
  justify-content: space-between;
}

.cate-left {
  width: 120px;
}

.cate-right {
  width: 100%;
}

.loading {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
}
</style>
