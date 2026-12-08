<template>
  <div class="edit-product">
    <van-nav-bar title="编辑商品" left-text="返回" left-arrow @click-left="onClickLeft" />
    
    <van-form @submit="onSubmit" class="product-form" ref="formRef" v-if="!loading">
      <!-- 商品ID（隐藏字段） -->
      <input type="hidden" v-model="form.productId" />
      
      <!-- 商品名称 -->
      <van-field
        v-model="form.productName"
        name="productName"
        label="商品名称"
        placeholder="请输入商品名称"
        :rules="[{ required: true, message: '请输入商品名称' }]"
      />
      <!-- 商品描述 -->
      <van-field
        v-model="form.description"
        name="description"
        label="商品描述"
        placeholder="请输入商品描述"
        type="textarea"
        autosize
        rows="3"
      />
      
      <!-- 价格 -->
      <van-field
        v-model="form.price"
        name="price"
        label="价格"
        placeholder="请输入价格"
        type="number"
        :rules="[{ required: true, message: '请输入价格' }]"
      >
        <template #extra>元</template>
      </van-field>
      
      <!-- 库存 -->
      <van-field
        v-model="form.stock"
        name="stock"
        label="库存"
        placeholder="请输入库存数量"
        type="number"
        :rules="[{ required: true, message: '请输入库存数量' }]"
      />
      
      <!-- 分类选择 -->
      <van-field
        v-model="form.categoryId"
        name="categoryId"
        label="商品分类"
        :rules="[{ required: true, message: '请选择商品分类' }]"
        readonly
        clickable
        @click="showCategoryPicker = true"
      >
        <template #input>
          <div class="category-selector" :class="{ 'placeholder': !selectedCategoryName }">
            {{ selectedCategoryName || '请选择商品分类' }}
          </div>
        </template>
      </van-field>
      
      <!-- 分类选择器 -->
      <van-popup v-model:show="showCategoryPicker" round position="bottom">
        <van-picker
          v-model="selectedCategoryIndex"
          :columns="categoryOptions"
          @confirm="onCategoryConfirm"
          @cancel="showCategoryPicker = false"
        />
      </van-popup>
      
      <!-- 状态选择 -->
      <van-field name="status" label="状态">
        <template #input>
          <van-radio-group v-model="form.status" direction="horizontal">
            <van-radio :name="1">上架</van-radio>
            <van-radio :name="0">下架</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      
      <!-- 主图上传 -->
      <van-field name="mainImage" label="商品主图">
        <template #input>
          <van-uploader
            v-model="mainImageList"
            :max-count="1"
            :after-read="onMainImageUpload"
            :before-delete="onMainImageDelete"
          />
        </template>
      </van-field>
      
      <!-- 详情图片上传 -->
      <van-field name="detailImages" label="详情图片">
        <template #input>
          <van-uploader
            v-model="detailImageList"
            multiple
            :max-count="5"
            :after-read="onDetailImageUpload"
            :before-delete="onDetailImageDelete"
          />
        </template>
      </van-field>
      
      <!-- 规格参数 -->
      <van-field
        v-model="form.specifications"
        name="specifications"
        label="规格参数"
        placeholder='请输入JSON格式的规格参数，如: {"颜色":["黑色","白色"],"尺寸":["S","M","L"]}'
        type="textarea"
        autosize
        rows="3"
      />
      
      <!-- 提交按钮 -->
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          更新商品
        </van-button>
      </div>
    </van-form>
    
    <van-loading v-else size="24px">加载中...</van-loading>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useCategoryStore } from '@/store/category'
import { showSuccessToast, showFailToast } from 'vant'
import axios from 'axios'

export default {
  name: 'EditProduct',
  setup() {
    const router = useRouter()
    const route = useRoute()
    const categoryStore = useCategoryStore()
    const formRef = ref(null)
    const loading = ref(true)
    const submitting = ref(false)
    const showCategoryPicker = ref(false)
    const selectedCategoryIndex = ref([0])
    
    // 获取商品ID
    const productId = route.params.id
    
    // 表单数据
    const form = reactive({
      productId: '',
      productName: '',
      description: '',
      price: '',
      stock: '',
      categoryId: '',
      status: 1,
      specifications: ''
    })
    
    // 分类选项
    const categoryOptions = ref([])
    
    // 图片列表
    const mainImageList = ref([])
    const detailImageList = ref([])
    
    // 计算选中的分类名称
    const selectedCategoryName = computed(() => {
      if (!form.categoryId) return ''
      const category = categoryOptions.value.find(
        item => item.value == form.categoryId
      )
      return category ? category.text : ''
    })
    
    // 返回上一页
    const onClickLeft = () => {
      router.back()
    }
    
    // 加载分类数据
    const loadCategories = async () => {
      try {
        await categoryStore.fetchTopCategories()
        categoryOptions.value = categoryStore.topCategories.map(category => ({
          text: category.categoryName,
          value: category.categoryId
        }))
      } catch (error) {
        console.error('加载分类失败', error)
        showFailToast('加载分类失败')
      }
    }
    
    // 加载商品数据
const loadProduct = async () => {
  try {
    const token = localStorage.getItem('token');
    console.log('使用的Token:', token);
    
    const response = await axios.get(`/product/detail/${productId}`, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    
    if (response.data.code === 200) {
      const product = response.data.data;
      
      // 填充表单数据
      form.productId = product.productId;
      form.productName = product.productName;
      form.description = product.description;
      form.price = product.price;
      form.stock = product.stock;
      form.categoryId = product.categoryId;
      form.status = product.status;
      form.specifications = JSON.stringify(product.specifications || {});
      
      // 设置图片
      if (product.imageUrl) {
        mainImageList.value = [{
          url: `http://localhost:8090/api${product.imageUrl}`,
          isImage: true
        }];
      }
      
      if (product.detailImages && product.detailImages.length > 0) {
        detailImageList.value = product.detailImages.map(url => ({
          url: `http://localhost:8090/api${url}`,
          isImage: true
        }));
      }
      
      // 更新选中分类索引
      const categoryIndex = categoryOptions.value.findIndex(
        option => option.value === product.categoryId
      );
      if (categoryIndex !== -1) {
        selectedCategoryIndex.value = [categoryIndex];
      }
    } else {
      showFailToast(response.data.msg || '加载商品失败');
    }
  } catch (error) {
    console.error('加载商品失败', error);
    
    // 更详细的错误处理
    if (error.response) {
      console.error('响应状态:', error.response.status);
      console.error('响应数据:', error.response.data);
      
      if (error.response.status === 403) {
        showFailToast('权限不足，无法访问商品详情');
      } else if (error.response.status === 401) {
        showFailToast('认证失败，请重新登录');
        // 清除token并跳转到登录页
        localStorage.removeItem('token');
        router.push('/login');
      } else {
        showFailToast('加载商品失败，请稍后重试');
      }
    } else {
      showFailToast('网络错误，请检查连接');
    }
  } finally {
    loading.value = false;
  }
};
    
    // 分类选择确认
    const onCategoryConfirm = ({ selectedOptions }) => {
      if (selectedOptions && selectedOptions.length > 0) {
        const selectedCategory = selectedOptions[0]
        form.categoryId = selectedCategory.value
        
        // 更新选中索引为数组形式
        selectedCategoryIndex.value = [categoryOptions.value.findIndex(
          option => option.value === selectedCategory.value
        )]
      }
      
      showCategoryPicker.value = false
      
      // 手动触发表单验证
      if (formRef.value) {
        setTimeout(() => {
          formRef.value.validate('categoryId').catch(() => {})
        }, 100)
      }
    }
    
    // 主图上传
    const onMainImageUpload = (file) => {
      file.status = 'uploading'
      file.message = '上传中...'
      
      // 模拟上传成功
      setTimeout(() => {
        file.status = 'done'
        file.message = '上传成功'
      }, 1000)
    }
    
    // 主图删除
    const onMainImageDelete = (file, { index }) => {
      mainImageList.value.splice(index, 1)
      return true
    }
    
    // 详情图片上传
    const onDetailImageUpload = (file) => {
      file.status = 'uploading'
      file.message = '上传中...'
      
      // 模拟上传成功
      setTimeout(() => {
        file.status = 'done'
        file.message = '上传成功'
      }, 1000)
    }
    
    // 详情图片删除
    const onDetailImageDelete = (file, { index }) => {
      detailImageList.value.splice(index, 1)
      return true
    }
    
    // 表单提交
    const onSubmit = async () => {
      // 手动触发表单验证
      try {
        await formRef.value.validate()
      } catch (error) {
        console.error('表单验证失败', error)
        return
      }
      
      submitting.value = true
      
      try {
        // 创建FormData对象
        const formData = new FormData()
        
        // 添加表单字段
        Object.keys(form).forEach(key => {
          if (form[key] !== null && form[key] !== undefined) {
            formData.append(key, form[key])
          }
        })
        
        // 添加主图文件（如果有新上传的）
        if (mainImageList.value.length > 0 && mainImageList.value[0].file) {
          formData.append('mainImage', mainImageList.value[0].file)
        }
        
        // 添加详情图片文件（只添加新上传的）
        detailImageList.value.forEach((image) => {
          if (image.file) {
            formData.append('detailImages', image.file)
          }
        })
        
        // 提交表单
        const token = localStorage.getItem('token');
        const response = await axios.post('/product/update', formData, {
          headers: {
            'Content-Type': 'multipart/form-data',
             Authorization: `Bearer ${token}` // 添加认证头
          }
        })
        
        if (response.data.code === 200) {
          showSuccessToast('商品更新成功')
          router.push('/product/list')
        } else {
          showFailToast(response.data.msg || '商品更新失败')
        }
      } catch (error) {
        console.error('更新商品失败', error)
        showFailToast(error.response?.data?.msg || '商品更新失败')
      } finally {
        submitting.value = false
      }
    }
    
    // 组件挂载时加载数据
    onMounted(async () => {
      await loadCategories()
      await loadProduct()
    })
    
    return {
      form,
      formRef,
      categoryOptions,
      selectedCategoryIndex,
      selectedCategoryName,
      mainImageList,
      detailImageList,
      showCategoryPicker,
      loading,
      submitting,
      onClickLeft,
      onCategoryConfirm,
      onMainImageUpload,
      onMainImageDelete,
      onDetailImageUpload,
      onDetailImageDelete,
      onSubmit
    }
  }
}
</script>

<style scoped>
.edit-product {
  padding-bottom: 50px;
}

.product-form {
  padding: 10px;
}

.category-selector {
  width: 100%;
  min-height: 24px;
  line-height: 24px;
  color: #323233;
  padding: 4px 0;
}

.category-selector.placeholder {
  color: #969799;
}
</style>