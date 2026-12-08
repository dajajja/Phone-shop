<template>
    <van-action-bar>
        <van-action-bar-icon 
            color="blue" 
            @click="add_collect_act({ 'id': id, 'type': 1 })" 
            :icon="retBlnCollected ? 'like' : 'like-o'"
            :text="retBlnCollected ? '已收藏' : '收藏'" 
        />
        <van-action-bar-icon 
            icon="cart-o" 
            text="购物车" 
            :badge="cartCount" 
            @click="enterCart" 
        />
        <van-action-bar-button 
            type="warning" 
            text="加入购物车" 
            @click="addToCart"  
            :loading="addingToCart"
        />
        <van-action-bar-button 
            type="danger" 
            text="立即购买" 
            @click="buyNow" 
        />
    </van-action-bar>
</template>
<script>
import { mapState, mapActions } from 'pinia'
import { shopStore } from "@/store/shopStore"
import { useUserStore } from '@/store/user'
import { cartApi } from '@/api/cart'
import { showSuccessToast, showFailToast } from 'vant'

export default {
    props: ["id", "product"],
    data() {
        return {
            addingToCart: false
        }
    },
    methods: {
        ...mapActions(shopStore, ["add_collect_act", "add_carts_act"]),
        
        enterCart() {
            this.$router.push('/cart')
        },
        
        async addToCart() {
            const userStore = useUserStore()
            if (!userStore.isAuthenticated) {
                showFailToast('请先登录')
                this.$router.push('/login')
                return
            }
            
            this.addingToCart = true
            try {
                const response = await cartApi.addToCart({
                    productId: this.id,
                    quantity: 1,
                    isSelected: true
                })
                
                if (response.code === 200) {
                    showSuccessToast('添加成功')
                    // 更新购物车数量 - 通过 userStore 调用
                    await userStore.fetchCartCount()
                } else {
                    showFailToast(response.msg || '添加失败')
                }
            } catch (error) {
                console.error('添加购物车失败', error)
                showFailToast('添加失败: ' + (error.response?.data?.msg || error.message))
            } finally {
                this.addingToCart = false
            }
        },
        
        async buyNow() {
            const userStore = useUserStore()
            if (!userStore.isAuthenticated) {
                showFailToast('请先登录')
                this.$router.push('/login')
                return
            }
            
            // 先加入购物车，然后跳转到购物车
            await this.addToCart()
            if (!this.addingToCart) {
                this.enterCart()
            }
        }
    },
    computed: {
        ...mapState(shopStore, ["collects", "carts"]),
        ...mapState(useUserStore, ["isAuthenticated", "cartCount"]),
        
        retBlnCollected() {
            return this.collects.filter(item => item.id == this.id && item.type == 1).length > 0
        }
    }
}
</script>
