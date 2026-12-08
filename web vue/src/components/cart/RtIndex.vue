<template>
    <div>
        <van-nav-bar title="购物车" left-text="返回" left-arrow @click-left="onClickLeft" />

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
            <van-loading type="spinner" size="24px">加载中...</van-loading>
        </div>

        <!-- 购物车列表 -->
        <div class="cart-list" v-else-if="carts.length > 0">
            <van-checkbox-group v-model="checkedIds" @change="handleCheckedChange">
                <rt-item v-for="cart in carts" :key="cart.cartItemId" :item="cart" @update="onItemUpdate"
                    @remove="onItemRemove" @quantityChange="onQuantityChange" />
            </van-checkbox-group>
        </div>

        <!-- 空购物车 -->
        <div class="cart-noprod" v-else>
            <div class="noprod">
                <van-image :src="noprod" width="160" />
                <h3>购物车是空的哦，快去购物吧</h3>
                <router-link class="noprod-go" :to="{ name: 'home' }">逛一逛</router-link>
            </div>
        </div>

        <!-- 提交栏 -->
        <van-submit-bar v-show="carts.length > 0 && !loading" :price="totalPrice * 100" button-text="提交订单"
            @submit="onSubmit">
            <van-checkbox v-model="allChecked" @change="toggleAll">全选</van-checkbox>
            <template #button>
                <van-button type="primary" size="small" @click="onSubmit" :disabled="checkedIds.length === 0">
                    提交订单 ({{ checkedIds.length }})
                </van-button>
            </template>
        </van-submit-bar>
    </div>
</template>

<script>
import { mapState } from 'pinia'
import { useUserStore } from '@/store/user'
import { cartApi } from '@/api/cart'
import RtItem from "./components/RtItem.vue"
import noprod from "@/assets/images/noprod.png"
import { showSuccessToast, showFailToast, showConfirmDialog } from 'vant'

export default {
    data() {
        return {
            noprod: noprod,
            loading: false,
            carts: [],
            checkedIds: [],
            allChecked: false,
            totalPrice: 0
        }
    },
    computed: {
        ...mapState(useUserStore, ["isAuthenticated"])
    },
    components: {
        RtItem
    },
    async mounted() {
        await this.loadCartData()
    },
    methods: {
        onClickLeft() {
            this.$router.back()
        },

        async loadCartData() {
            if (!this.isAuthenticated) {
                showFailToast('请先登录')
                this.$router.push('/login')
                return
            }

            this.loading = true
            try {
                const response = await cartApi.getCartList()
                if (response.code === 200) {
                    this.carts = response.data
                    console.log('购物车数据:', this.carts)
                    // 初始化选中状态
                    this.checkedIds = this.carts
                        .filter(item => item.isSelected)
                        .map(item => item.cartItemId)
                    this.updateAllCheckedState()
                    this.calculateTotal()
                } else {
                    showFailToast(response.msg || '获取购物车失败')
                }
            } catch (error) {
                console.error('加载购物车数据失败', error)
                showFailToast('加载购物车失败')
            } finally {
                this.loading = false
            }
        },

        onItemUpdate() {
            this.calculateTotal()
        },

        onQuantityChange(cartItemId, newQuantity) {
            const cartItem = this.carts.find(item => item.cartItemId === cartItemId)
            if (cartItem) {
                cartItem.quantity = newQuantity
            }
            this.calculateTotal()
        },

        onItemRemove(cartItemId) {
            this.carts = this.carts.filter(item => item.cartItemId !== cartItemId)
            this.checkedIds = this.checkedIds.filter(id => id !== cartItemId)
            this.updateAllCheckedState()
            this.calculateTotal()
        },

        handleCheckedChange(checkedIds) {
            this.checkedIds = checkedIds
            this.updateAllCheckedState()
            this.calculateTotal()
        },

        // 更新全选状态
        updateAllCheckedState() {
            this.allChecked = this.checkedIds.length === this.carts.length && this.carts.length > 0
        },

        calculateTotal() {
            this.totalPrice = this.carts
                .filter(item => this.checkedIds.includes(item.cartItemId))
                .reduce((total, item) => {
                    return total + (item.price * item.quantity)
                }, 0)
        },

        // 修复全选功能
        toggleAll(checked) {
            if (checked) {
                // 全选：选中所有商品
                this.checkedIds = this.carts.map(item => item.cartItemId)
            } else {
                // 取消全选：清空选中列表
                this.checkedIds = []
            }
            this.calculateTotal()
        },

        async onSubmit() {
            if (this.checkedIds.length === 0) {
                showFailToast('请选择要结算的商品')
                return
            }
            try {
                // 获取选中的商品信息
                const selectedItems = this.carts.filter(item =>
                    this.checkedIds.includes(item.cartItemId)
                )
                // 跳转到订单确认页面
                this.$router.push({
                    path: '/order/confirm',
                    query: {
                        type: 'cart',
                        cartItems: JSON.stringify(selectedItems)
                    }
                })
            } catch (error) {
                console.error('跳转失败', error)
                showFailToast('操作失败')
            }
        }
    }
}
</script>

<style scoped>
.loading-container {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 200px;
}

.cart-noprod {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 500px;
}

.noprod {
    text-align: center;
}

.noprod-go {
    background-color: red;
    color: #fff;
    padding: 10px 20px;
    margin-top: 20px;
    border-radius: 8px;
    display: inline-block;
    text-decoration: none;
}
</style>
