<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="title">在线考试防作弊系统</h2>
      <el-form ref="loginForm" :model="loginForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" @keyup.enter.native="handleLogin"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" style="width: 100%">登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="tips">
        <p>教师账号：teacher1 / 123456</p>
        <p>学生账号：student1 / 123456</p>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions } from 'vuex'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      }
    }
  },
  methods: {
    ...mapActions(['login']),
    async handleLogin() {
      try {
        const res = await this.$http.post('/user/login', this.loginForm)
        if (res.data.code === 200) {
          this.login(res.data.data)
          this.$message.success('登录成功')
          if (res.data.data.role === 'teacher') {
            this.$router.push('/teacher/exams')
          } else {
            this.$router.push('/student/exams')
          }
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('登录失败，请检查服务是否启动')
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.tips {
  margin-top: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 5px;
  font-size: 12px;
  color: #666;
}

.tips p {
  margin: 5px 0;
}
</style>
