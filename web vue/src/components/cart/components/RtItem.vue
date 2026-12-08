<template>
    <div class="item">
        <van-checkbox :name="item.cartItemId" :disabled="updating"></van-checkbox>
        <van-image 
            width="100" 
            height="100" 
            :src="getImageUrl(item.imageUrl)" 
            fit="cover"
        />
        <div class="info">
            <div class="content">
                <h3 class="title">{{ item.productName }}</h3>
                <p class="price">¥{{ item.price }}</p>
                <div class="actions">
                    <van-button 
                        icon="minus" 
                        size="mini" 
                        @click="updateQuantity('decrease')"
                        :disabled="item.quantity <= 1 || updating"
                    />
                    <span class="quantity">{{ localQuantity }}</span>
                    <van-button 
                        icon="plus" 
                        size="mini" 
                        @click="updateQuantity('increase')"
                        :disabled="updating"
                    />
                </div>
            </div>
            <div class="actions-right">
                <van-icon 
                    name="delete-o" 
                    size="20" 
                    @click="removeItem" 
                    :disabled="updating"
                />
            </div>
        </div>
    </div>
</template>

<script>
import { cartApi } from '@/api/cart'
import { showSuccessToast, showFailToast, showConfirmDialog } from 'vant'

export default {
    props: {
        item: {
            type: Object,
            required: true
        }
    },
    emits: ["update", "remove", "quantityChange"],
    data() {
        return {
            updating: false,
            localQuantity: this.item.quantity // 使用本地数据而不是直接修改 prop
        }
    },
    watch: {
        // 监听 prop 的变化，更新本地数据
        'item.quantity': {
            handler(newVal) {
                this.localQuantity = newVal
            },
            immediate: true
        }
    },
    methods: {
        // 获取完整的图片URL
        getImageUrl(imagePath) {
            if (!imagePath) {
                return '' // 返回默认图片或空字符串
            }
            
            // 如果已经是完整URL，直接返回
            if (imagePath.startsWith('http')) {
                return imagePath
            }
            
            // 如果是相对路径，拼接完整的后端URL
            // 注意：这里需要根据你的实际后端地址调整
            const baseUrl = 'http://localhost:8081/api'
            return baseUrl + imagePath
        },
        
        async updateQuantity(action) {
            if (this.updating) return
            
            let newQuantity = this.localQuantity
            if (action === 'increase') {
                newQuantity++
            } else if (action === 'decrease') {
                if (newQuantity > 1) {
                    newQuantity--
                } else {
                    return
                }
            }
            
            this.updating = true
            try {
                const response = await cartApi.updateQuantity(this.item.cartItemId, newQuantity)
                if (response.code === 200) {
                    // 更新本地数量
                    this.localQuantity = newQuantity
                    // 通知父组件数量已更改
                    this.$emit('quantityChange', this.item.cartItemId, newQuantity)
                    // 通知父组件更新总价
                    this.$emit('update')
                    showSuccessToast('更新成功')
                } else {
                    showFailToast(response.msg || '更新失败')
                }
            } catch (error) {
                console.error('更新数量失败', error)
                showFailToast('更新失败')
            } finally {
                this.updating = false
            }
        },
        
        removeItem() {
            showConfirmDialog({
                title: '确认删除',
                message: '确定要删除这个商品吗？',
            })
            .then(async () => {
                // 用户点击了确认
                try {
                    const response = await cartApi.removeFromCart(this.item.cartItemId)
                    if (response.code === 200) {
                        this.$emit('remove', this.item.cartItemId)
                        showSuccessToast('删除成功')
                    } else {
                        showFailToast(response.msg || '删除失败')
                    }
                } catch (error) {
                    console.error('删除失败', error)
                    showFailToast('删除失败')
                }
            })
            .catch((action) => {
                // 用户点击了取消，这里捕获 cancel 错误
                if (action === 'cancel') {
                    console.log('用户取消了删除操作')
                    // 这里不需要做任何处理，静默处理取消操作
                }
            })
        }
    }
}
</script>

<style scoped>
.item {
    display: flex;
    align-items: center;
    padding: 12px;
    background: white;
    margin-bottom: 8px;
}

.item .van-checkbox {
    margin-right: 12px;
}

.info {
    display: flex;
    flex: 1;
    justify-content: space-between;
}

.content {
    flex: 1;
    margin-left: 12px;
}

.title {
    font-size: 14px;
    margin: 0 0 8px 0;
    line-height: 1.4;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.price {
    color: #ee0a24;
    font-size: 16px;
    font-weight: bold;
    margin: 8px 0;
}

.actions {
    display: flex;
    align-items: center;
}

.quantity {
    margin: 0 12px;
    font-size: 14px;
}

.actions-right {
    display: flex;
    align-items: flex-start;
}
</style>
