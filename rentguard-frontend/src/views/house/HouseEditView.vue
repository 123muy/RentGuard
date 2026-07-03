<template>
  <div class="house-form">
    <el-card shadow="never">
      <template #header><span style="font-weight:600">编辑房源</span></template>
      <el-form v-if="loaded" :model="form" :rules="rules" ref="formRef" label-width="90px" style="max-width:700px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="所属区域">
          <el-input v-model="form.district" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="月租金" prop="rent">
              <el-input v-model.number="form.rent">
                <template #append>元</template>
              </el-input>
          </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面积">
              <el-input v-model.number="form.area">
                <template #append>㎡</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="户型">
              <el-input v-model="form.houseType" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="楼层">
              <el-input v-model="form.floorInfo" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="装修">
              <el-select v-model="form.decoration">
                <el-option label="精装" value="精装" />
                <el-option label="简装" value="简装" />
                <el-option label="毛坯" value="毛坯" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="朝向">
              <el-input v-model="form.orientation" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.contactPhone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="上架">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
          </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSubmit">保存修改</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
      <div v-else v-loading="true" style="height:300px"></div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import houseApi from '@/api/house'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const saving = ref(false)
const loaded = ref(false)
const form = reactive(
  { id: null, 
    title: '', 
    address: '', 
    district: '', 
    rent: '', 
    area: '', 
    houseType: '', 
    floorInfo: '', 
    decoration: '', 
    orientation: '', 
    contactPhone: '', 
    description: '', 
    status: 1 }
  )
const rules = { 
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }], 
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }], 
  rent: [{ required: true, message: '请输入月租金', trigger: 'blur' }] 
}

// 页面挂载预加载原有房源数据
onMounted(async () => {
  try {
    // 1. 获取路由路径里的房源id（/house/edit/123）
    const res = await houseApi.detail(route.params.id)
    // 2. 把后端返回的完整房源数据，覆盖填充到form表单对象
    Object.assign(form, res.data)
    // 3. 标记加载完成，渲染表单
    loaded.value = true
  } catch (e) { 
    // 拿房源失败，直接跳回房源列表
    router.push('/house') 
  }
})

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await houseApi.update(
      { id: form.id, 
        title: form.title, 
        address: form.address, 
        district: form.district, 
        rent: parseFloat(form.rent), 
        area: parseFloat(form.area) || null, 
        houseType: form.houseType, 
        floorInfo: form.floorInfo, 
        decoration: form.decoration, 
        orientation: form.orientation, 
        contactPhone: form.contactPhone, 
        description: form.description, 
        status: form.status }
      )
    ElMessage.success('修改成功')
    router.push('/house')
  } catch (e) {

  } finally { 
    saving.value = false 
  }
}
</script>

<style scoped>
.house-form {
  max-width: 800px;
  margin: 0 auto;
}
</style>
