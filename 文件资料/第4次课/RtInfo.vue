<template>
  <div class="my-info">
    <!-- <img :src="userInfo.avatar || defheader"> -->
     <img :src="defheader">
    <span>{{ userInfo.username || '未登录用户' }}</span>
    <p>{{ userInfo.email || '请登录查看详细信息' }}</p>
    <!-- 添加退出按钮 -->
    <van-button 
      v-if="isAuthenticated" 
      size="small" 
      type="default" 
      @click="handleLogout"
      style="margin-top: 10px;"
    >
      退出登录
    </van-button>
  </div>
</template>

<script>
import defheader from "@/assets/images/my/default.jpg";
import { useUserStore } from '@/store/user'
import { mapState, mapActions } from 'pinia'
import { showConfirmDialog, showToast } from 'vant'

export default {
  data() {
    return {
      defheader: defheader
    }
  },
  computed: {
    // 映射用户状态
    ...mapState(useUserStore, ['userInfo', 'isAuthenticated']),
  },
  methods: {
    // 映射退出方法
    ...mapActions(useUserStore, ['logout']),
    
    // 退出处理
    async handleLogout() {
      try {
        await showConfirmDialog({
          title: '确认退出',
          message: '您确定要退出登录吗？',
        })
        
        await this.logout()
        showToast({
          message: '退出成功',
          icon: 'success',
          duration: 1500
        })
        
        // 退出后刷新页面
        setTimeout(() => {
          window.location.reload()
        }, 1500)
      } catch (error) {
        // 用户取消退出不做处理
        if (error === 'cancel') return
        console.error('退出失败', error)
        showToast('退出失败，请重试')
      }
    }
  },
  mounted() {
    // 组件挂载时获取用户信息
    if (this.isAuthenticated) {
      const userStore = useUserStore()
      userStore.fetchUserInfo().catch(err => {
        console.error('获取用户信息失败', err)
      })
    }
  }
}
</script>

<style scoped>
.my-info {
  width: 100%;
  height: 187px;
  background: url("@/assets/images/my/bj.png") no-repeat;
  background-size: 100% 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
}

.my-info img {
  width: 86px;
  height: 86px;
  border-radius: 50%;
  margin: 10px 0;
}

.my-info span {
  color: #ffffff;
  font-size: 15px;
  margin-bottom: 5px;
}

.my-info p {
  font-size: 12px;
  color: #ffffff;
  margin: 0;
}
</style>