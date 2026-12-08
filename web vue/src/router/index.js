import { createRouter, createWebHistory, createWebHashHistory } from 'vue-router';

// 配置组件对应路径
const routes = [
    {
        path: '/',
        name: 'home',
        meta: {
            showTabBar: true
        },
        component: () => import('../components/RtHome.vue')
    },
    {
        path: '/cate',
        name: 'cate',
        meta: {
            showTabBar: true
        },
        component: () => import('../components/category/RtIndex.vue')
    },
    {
        path: '/news',
        name: 'news',
        meta: {
            showTabBar: true
        },
        component: () => import('../components/news/RtList.vue')
    },
    {
        path: '/disp',
        name: 'disp',
        meta: {
            showTabBar: false
        },
        component: () => import('../components/news/RtDisplay.vue')
    },
    {
        path: '/cart',
        name: 'cart',
        meta: {
            showTabBar: false,
            requiresAuth: true
        },
        component: () => import('../components/cart/RtIndex.vue')
    },
    {
        path: '/pay',
        name: 'pay',
        meta: {
            showTabBar: false,
            requiresAuth: true
        },
        component: () => import('../components/pay/RtIndex.vue')
    },
    {
        path: '/paysuccess',
        name: 'paysuccess',
        meta: {
            showTabBar: false,
            requiresAuth: true
        },
        component: () => import('../components/pay/components/RtPaySuccess.vue')
    },
    {
        path: '/product/detail/:id',
        name: 'DetailProduct',
        meta: {
            showTabBar: false
        },
        component: () => import('../components/product/RtIndex.vue')
    },
    {
        path: '/product/add',
        name: 'AddProduct',
        meta: {
            showTabBar: false
        },
        component: () => import('../components/product/AddProduct.vue')
    },
    {
        path: '/product/list',
        name: 'ProductList',
        meta: {
            showTabBar: false
        },
        component: () => import('../components/product/ProductList.vue')
    },
    {
        path: '/product/edit/:id',
        name: 'EditProduct',
        meta: {
            showTabBar: false
        },
        component: () => import('../components/product/EditProduct.vue')
    },
    {
        path: '/order/:active',
        name: 'order',
        meta: {
            showTabBar: false,
            requiresAuth: true
        },
        component: () => import('../components/my/components/RtOrderList.vue')
    },
    {
        path: '/collect',
        name: 'collect',
        meta: {
            showTabBar: false,
            requiresAuth: true
        },
        component: () => import('../components/my/components/RtCollectList.vue')
    },
    {
        path: '/addresslist',
        name: 'addresslist',
        meta: {
            showTabBar: false,
            requiresAuth: true
        },
        component: () => import('../components/my/address/RtList.vue')
    },
    {
        path: '/addressedit',
        name: 'addressedit',
        meta: {
            showTabBar: false,
            requiresAuth: true
        },
        component: () => import('../components/my/address/RtEdit.vue')
    },
    {
        path: '/my',
        name: 'my',
        meta: {
            showTabBar: true,
            requiresAuth: true
        },
        component: () => import('../components/my/RtIndex.vue')
    },
    {
        path: '/login',
        name: 'login',
        meta: {
            showTabBar: false,
            title: '登录',
            guestOnly: true
        },
        component: () => import('../components/user/UserLogin.vue')
    },
    {
        path: '/register',
        name: 'register',
        meta: {
            showTabBar: false,
            title: '注册',
            guestOnly: true
        },
        component: () => import('../components/user/UserRegister.vue')
    },
    {
        path: '/:pathMatch(.*)*',
        name: 'ErrPage',
        component: () => import('../error/ErrPage.vue'),
    }
]
const router = createRouter({
    // history: createWebHistory(process.env.BASE_URL),
    history: createWebHashHistory(process.env.BASE_URL),
    routes
})

// 路由守卫：从localStorage获取token，因为Pinia的store可能在路由守卫初始化时还未初始化
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    // 用户已登录但访问仅未登录用户可访问的页面
    if (to.meta.guestOnly && token) {
        next('/') // 重定向到首页
        return
    }
    // 需要认证但未登录
    if (to.meta.requiresAuth && !token) {
        next({
            path: '/login',
            query: { redirect: to.fullPath } // 记录重定向路径
        })
        return
    }
    next()
})

export default router
