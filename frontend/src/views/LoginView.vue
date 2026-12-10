<script setup lang="ts">
// 登录/注册页：表单校验、密码可见切换。AI 辅助生成，作者已阅读理解并对代码负责。
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, ShieldCheck, UserPlus, Eye, EyeOff } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useAppStore } from '../stores/app'

const store = useAppStore()
const router = useRouter()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)
const loginPwdVisible = ref(false)
const regPwdVisible = ref(false)

const loginForm = reactive({ email: 'demo@shiguang.shop', password: 'Demo@123' })
const registerForm = reactive({ nickname: '', email: '', password: '', confirm: '' })

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PWD_RE = /^(?=.*[A-Za-z])(?=.*\d).{8,32}$/

async function submitLogin() {
  loading.value = true
  try {
    await store.login(loginForm.email, loginForm.password)
    ElMessage.success('欢迎回来')
    router.push(store.user?.role === 'admin' ? '/admin' : '/')
  } catch (e: any) { ElMessage.error(e.message) }
  finally { loading.value = false }
}

async function submitRegister() {
  if (!registerForm.nickname.trim()) return ElMessage.error('请输入昵称')
  if (!EMAIL_RE.test(registerForm.email.trim())) return ElMessage.error('邮箱格式不正确')
  if (!PWD_RE.test(registerForm.password)) return ElMessage.error('密码需为 8-32 位且同时包含字母和数字')
  if (registerForm.password !== registerForm.confirm) return ElMessage.error('两次输入的密码不一致')
  loading.value = true
  try {
    await store.register(registerForm.email, registerForm.password, registerForm.nickname)
    ElMessage.success('注册成功，请登录')
    loginForm.email = registerForm.email
    mode.value = 'login'
  } catch (e: any) { ElMessage.error(e.message) }
  finally { loading.value = false }
}
</script>

<template>
  <section class="auth-page">
    <div class="auth-visual"><div><span>MEMBERSHIP</span><h1>好物常在，<br>日子常新。</h1><p>登录后管理购物袋、订单与专属收藏。</p></div></div>

    <form class="auth-form" @submit.prevent="mode === 'login' ? submitLogin() : submitRegister()">
      <template v-if="mode === 'login'">
        <span class="eyebrow">WELCOME BACK</span><h2>登录拾光账户</h2>
        <p class="muted">演示可使用顾客账号，也可将邮箱改为 admin@shiguang.shop 进入后台。</p>
        <label>邮箱地址<input v-model="loginForm.email" type="email" required /></label>
        <label>密码
          <div class="pwd-input">
            <input v-model="loginForm.password" :type="loginPwdVisible ? 'text' : 'password'" required />
            <button type="button" class="pwd-toggle" @click="loginPwdVisible = !loginPwdVisible" :title="loginPwdVisible ? '隐藏密码' : '显示密码'">
              <Eye v-if="!loginPwdVisible" :size="17" /><EyeOff v-else :size="17" />
            </button>
          </div>
        </label>
        <button class="primary-button" :disabled="loading">{{ loading ? '登录中...' : '登录' }}<ArrowRight :size="18" /></button>
        <p class="switch-line">还没有账户？<a href="#" @click.prevent="mode='register'">立即注册</a></p>
      </template>

      <template v-else>
        <span class="eyebrow">CREATE ACCOUNT</span><h2>注册新账户</h2>
        <p class="muted">密码需 8-32 位，同时包含字母和数字。</p>
        <label>昵称<input v-model="registerForm.nickname" maxlength="20" required /></label>
        <label>邮箱地址<input v-model="registerForm.email" type="email" required /></label>
        <label>密码
          <div class="pwd-input">
            <input v-model="registerForm.password" :type="regPwdVisible ? 'text' : 'password'" minlength="8" required />
            <button type="button" class="pwd-toggle" @click="regPwdVisible = !regPwdVisible" :title="regPwdVisible ? '隐藏密码' : '显示密码'">
              <Eye v-if="!regPwdVisible" :size="17" /><EyeOff v-else :size="17" />
            </button>
          </div>
        </label>
        <label>确认密码
          <div class="pwd-input">
            <input v-model="registerForm.confirm" :type="regPwdVisible ? 'text' : 'password'" minlength="8" required />
          </div>
        </label>
        <button class="primary-button" :disabled="loading">{{ loading ? '提交中...' : '注册' }}<UserPlus :size="18" /></button>
        <p class="switch-line">已有账户？<a href="#" @click.prevent="mode='login'">返回登录</a></p>
      </template>

      <div class="secure-note"><ShieldCheck :size="17" />密码使用 BCrypt 加密，登录状态由 JWT 维护</div>
    </form>
  </section>
</template>

<style scoped>
.pwd-input { position: relative; }
.pwd-input input { width: 100%; }
.pwd-toggle { position: absolute; right: 12px; top: 50%; transform: translateY(-50%); border: none; background: none; cursor: pointer; color: #8a8172; padding: 4px; }
</style>
