<template>
  <div class="add-product">
    <van-nav-bar title="添加商品" left-text="返回" left-arrow @click-left="onClickLeft" />
    
    <van-form @submit="onSubmit" class="product-form" ref="formRef">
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
        <van-button round block type="primary" native-type="submit" :loading="loading">
          添加商品
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCategoryStore } from '@/store/category'
import { showSuccessToast, showFailToast } from 'vant'
import request from '@/utils/request'

export default {
  name: 'AddProduct',
  setup() {
    const router = useRouter()
    const categoryStore = useCategoryStore()
    const formRef = ref(null)
    const loading = ref(false)
    const showCategoryPicker = ref(false)
    const selectedCategoryIndex = ref([0]) // 用于van-picker的v-model
    
    // 表单数据
    const form = reactive({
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
    
    // 监听分类ID变化，调试用
    watch(() => form.categoryId, (newVal) => {
      console.log('categoryId changed:', newVal)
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
        // console.log('分类选项:', categoryOptions.value)
      } catch (error) {
        console.error('加载分类失败', error)
        showFailToast('加载分类失败')
      }
    }
    
    // 分类选择确认
const onCategoryConfirm = ({ selectedOptions }) => {
    //   console.log('选中的分类:', selectedOptions)
      
      if (selectedOptions && selectedOptions.length > 0) {
        const selectedCategory = selectedOptions[0]
        form.categoryId = selectedCategory.value
        // console.log('设置 categoryId:', form.categoryId)
        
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
      // 这里只是前端预览，实际提交时会重新处理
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
      // 这里只是前端预览，实际提交时会重新处理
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
      
      loading.value = true
      
      try {
        // 创建FormData对象
        const formData = new FormData()
        
        // 添加表单字段
        Object.keys(form).forEach(key => {
          if (form[key] !== null && form[key] !== undefined) {
            // 确保categoryId是数字类型
            if (key === 'categoryId') {
              formData.append(key, Number(form[key]))
            } else {
              formData.append(key, form[key])
            }
          }
        })
        
        // 添加主图文件
        if (mainImageList.value.length > 0 && mainImageList.value[0].file) {
          formData.append('mainImage', mainImageList.value[0].file)
        }
        
        // 添加详情图片文件
        detailImageList.value.forEach((image) => {
          if (image.file) {
            formData.append('detailImages', image.file)
          }
        })
        
        console.log('提交的表单数据:', {
          productName: form.productName,
          description: form.description,
          price: form.price,
          stock: form.stock,
          categoryId: form.categoryId,
          status: form.status,
          specifications: form.specifications
        })
        
        // 提交表单
        const response = await request.post('/product/add', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
        if (response.code === 200) {
          showSuccessToast('商品添加成功')
          router.push('/product/list')
        } else {
          showFailToast(response.msg || '商品添加失败')
        }
      } catch (error) {
        console.error('添加商品失败', error)
        showFailToast(error.response?.data?.msg || '商品添加失败')
      } finally {
        loading.value = false
      }
    }
    
    // 组件挂载时加载数据
    onMounted(() => {
      loadCategories()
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
.add-product {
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