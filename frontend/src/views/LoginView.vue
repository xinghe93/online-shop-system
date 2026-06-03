<template>
  <section class="auth-page">
    <div class="auth-card">
      <h1>欢迎回来</h1>

      <el-tabs v-model="mode" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-position="top" @submit.prevent>
            <el-form-item label="用户名">
              <el-input
                v-model="loginForm.username"
                :prefix-icon="User"
                placeholder="请输入用户名"
                autocomplete="username"
              />
            </el-form-item>
            <el-form-item label="密码">
              <el-input
                v-model="loginForm.password"
                :prefix-icon="Lock"
                type="password"
                show-password
                placeholder="请输入密码"
                autocomplete="current-password"
              />
            </el-form-item>
            <el-button
              type="primary"
              class="full-button"
              size="large"
              :loading="loading"
              @click="handleLogin"
            >
              登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" label-position="top" @submit.prevent>
            <el-form-item label="用户名">
              <el-input
                v-model="registerForm.username"
                :prefix-icon="User"
                placeholder="请设置用户名"
                autocomplete="username"
              />
            </el-form-item>
            <el-form-item label="密码">
              <el-input
                v-model="registerForm.password"
                :prefix-icon="Lock"
                type="password"
                show-password
                placeholder="请设置密码"
                autocomplete="new-password"
              />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input
                v-model="registerForm.nickname"
                :prefix-icon="UserFilled"
                placeholder="怎么称呼您"
              />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input
                v-model="registerForm.phone"
                :prefix-icon="Phone"
                placeholder="请输入手机号"
              />
            </el-form-item>
            <el-button
              type="primary"
              class="full-button"
              size="large"
              :loading="loading"
              @click="handleRegister"
            >
              注册并登录
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </section>
</template>

<script setup>
import { inject, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Phone, User, UserFilled } from '@element-plus/icons-vue'
import { login, register } from '../api/shop'

const emit = defineEmits(['user-change'])
const router = useRouter()
const reloadUser = inject('reloadUser')

const mode = ref('login')
const loading = ref(false)
const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: ''
})

async function handleLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await login(loginForm)
    await reloadUser()
    emit('user-change')
    ElMessage.success('登录成功')
    router.push('/')
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.password) {
    ElMessage.warning('请至少填写用户名和密码')
    return
  }
  loading.value = true
  try {
    await register(registerForm)
    await reloadUser()
    emit('user-change')
    ElMessage.success('注册成功')
    router.push('/')
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>
