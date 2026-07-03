<template>
  <div class="house-form">
    <el-card shadow="never">
      <template #header><span style="font-weight:600">新增房源</span></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px" style="max-width:700px"> 
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" placeholder="如：朝阳区精装两居室" /></el-form-item>
        <el-form-item label="详细地址" prop="address"><el-input v-model="form.address"
            placeholder="省/市/区+街道+小区+门牌号" /></el-form-item>
        <el-form-item label="所属区域"><el-input v-model="form.district" placeholder="如：朝阳区" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="月租金" prop="rent"><el-input v-model.number="form.rent"
                placeholder="元/月"><template #append>元</template></el-input></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="面积"><el-input v-model.number="form.area" placeholder="㎡"><template
                  #append>㎡</template></el-input></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="户型"><el-input v-model="form.houseType"
                placeholder="如：2室1厅1卫" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="楼层"><el-input v-model="form.floorInfo"
                placeholder="如：中层/共18层" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="装修"><el-select v-model="form.decoration" placeholder="选择"><el-option
                  label="精装" value="精装" /><el-option label="简装" value="简装" /><el-option label="毛坯"
                  value="毛坯" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="朝向"><el-input v-model="form.orientation"
                placeholder="如：朝南" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="联系电话"><el-input v-model="form.contactPhone"
                placeholder="11位手机号" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="4"
            placeholder="房源描述..." /></el-form-item>
        <el-form-item label="上架"><el-switch v-model="form.status" :active-value="1"
            :inactive-value="0" /></el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSubmit">发布房源</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import houseApi from '@/api/house'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const saving = ref(false)

// 表单默认数据对象
const form = reactive({
  title: route.query.address || '', 
  address: route.query.address || '', 
  district: '', 
  rent: route.query.rent || '',
  area: '', 
  houseType: '', 
  floorInfo: '', 
  decoration: '', 
  orientation: '', 
  contactPhone: route.query.contactPhone || '',
  description: '', 
  status: 1
})

//表单校验规则 rules
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  rent: [{ required: true, message: '请输入月租金', trigger: 'blur' }]
}

//提交函数
async function handleSubmit() {
  // 1. 全局校验整个表单
  const valid = await formRef.value.validate().catch(() => false)
  // 校验不通过直接终止，不发请求
  if (!valid) return
  // 开启按钮加载锁
  saving.value = true
  try {
    // 拷贝表单，把租金、面积转数字，空面积转为null
    const data = { ...form, rent: parseFloat(form.rent) || 0, area: parseFloat(form.area) || null }
    await houseApi.add(data)
    ElMessage.success('房源发布成功')
    router.push('/house')
  } catch (e) { 

  } finally { 
    // 无论成功失败，关闭加载锁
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
