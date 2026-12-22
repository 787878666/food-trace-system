<template>
  <div class="login-container">
    <div class="login-card">
      <h2 class="login-title">食品溯源管理系统</h2>
      <p class="login-subtitle">FOOD TRACEABILITY SYSTEM</p>
      <el-form
        ref="formRef"
        :model="loginForm"
        :rules="rules"
        label-width="0"
        size="large"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            style="width: 100%"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
      <div style="text-align:center;margin-top:12px">
        <el-button link type="primary" @click="$router.push('/register')">还没有账号？立即注册</el-button>
      </div>
      <div class="login-tips">
        <p>高级管理员：andy  &nbsp;审核员：bao </p>
        <p>企业用户：zhang  &nbsp;普通用户: user </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/user'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await login(loginForm)
    if (res.code === 200) {
      sessionStorage.setItem('user', JSON.stringify(res.data))
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      ElMessage.error(res.msg || '登录失败')
    }
  } catch (e) {
    ElMessage.error('登录失败: ' + e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a2a6c, #2d4373, #4a69bd);
}
.login-card {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.2);
}
.login-title {
  text-align: center;
  font-size: 24px;
  color: #1a2a6c;
  margin-bottom: 4px;
}
.login-subtitle {
  text-align: center;
  font-size: 12px;
  color: #999;
  margin-bottom: 32px;
  letter-spacing: 2px;
}
.login-tips {
  text-align: center;
  color: #999;
  font-size: 12px;
  margin-top: 16px;
}
.login-tips p {
  margin: 4px 0;
}
</style>
