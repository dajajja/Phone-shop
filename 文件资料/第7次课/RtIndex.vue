<template>
    <van-nav-bar title="产品详细" left-text="返回" left-arrow @click-left="onClickLeft" />
    <rt-swipe :id="id" :product="product"/>
    <rt-info :id="id" :product="product"/>
    <rt-tabs :id="id" :product="product"/>
    <rt-action :id="id" :product="product"/>
</template>
<script>
import RtSwipe from './components/RtSwipe.vue';
import RtInfo from './components/RtInfo.vue';
import RtTabs from './components/RtTabs.vue';
import RtAction from './components/RtAction.vue';
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { showFailToast } from 'vant'
import { productApi } from '@/api/product'

export default {
    components: {
        RtSwipe,
        RtInfo,
        RtTabs,
        RtAction
    },
    setup() {
        const route = useRoute()
        const id = ref(parseInt(route.params.id))
        const product = ref({})
        
        // 加载商品详情
        const loadProductDetail = async () => {
            try {
                const response = await productApi.getProductDetail(id.value)
                if (response.data.code === 200) {
                    product.value = response.data.data
                    
                    // 处理规格参数 - 检查数据类型
                    if (product.value.specifications) {
                        if (typeof product.value.specifications === 'string') {
                            // 如果是字符串，尝试解析为JSON
                            try {
                                product.value.specifications = JSON.parse(product.value.specifications)
                            } catch (e) {
                                console.error('解析规格参数失败', e)
                                product.value.specifications = {}
                            }
                        }else {
                            product.value.specifications = {}
                        }
                    } else {
                        product.value.specifications = {}
                    }
                    
                    // 处理详情图片 - 检查数据类型
                    if (product.value.detailImages) {
                        if (typeof product.value.detailImages === 'string') {
                            // 如果是字符串，尝试解析为JSON数组
                            try {
                                // 检查是否是JSON格式的字符串
                                if (product.value.detailImages.trim().startsWith('[') && 
                                    product.value.detailImages.trim().endsWith(']')) {
                                    product.value.detailImages = JSON.parse(product.value.detailImages)
                                } else {
                                    // 如果不是JSON，可能是单个图片路径，转换为数组
                                    product.value.detailImages = [product.value.detailImages]
                                }
                            } catch (e) {
                                console.error('解析详情图片失败', e)
                                product.value.detailImages = []
                            }
                        } else if (Array.isArray(product.value.detailImages)) {
                            // 如果已经是数组，直接使用
                           
                        } else {
                            product.value.detailImages = []
                        }
                    } else {
                        product.value.detailImages = []
                    }
                } else {
                    showFailToast(response.data.msg || '获取商品详情失败')
                }
            } catch (error) {
                console.error('获取商品详情失败', error)
                showFailToast('获取商品详情失败')
            }
        }
        
        onMounted(() => {
            loadProductDetail()
        })
        
        const onClickLeft = () => {
            history.back();
        }
        
        return {
            id,
            product,
            onClickLeft
        }
    }
}
</script>
<style scoped></style>