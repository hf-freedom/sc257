<template>
  <div class="layout">
    <el-header class="header">
      <div class="header-content">
        <h3>在线考试防作弊系统 - 教师端</h3>
        <div class="user-info">
          <span>欢迎，{{ $store.getters.userName }}</span>
          <el-button type="text" @click="logout">退出</el-button>
        </div>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" class="aside">
        <el-menu
          :default-active="$route.path"
          class="menu"
          router
        >
          <el-menu-item index="/teacher/exams">
            <i class="el-icon-document"></i>
            <span>考试管理</span>
          </el-menu-item>
          <el-menu-item index="/teacher/review">
            <i class="el-icon-warning-outline"></i>
            <span>风险复核</span>
            <el-badge v-if="highRiskCount > 0" :value="highRiskCount" class="menu-badge"></el-badge>
          </el-menu-item>
          <el-menu-item index="/teacher/grading">
            <i class="el-icon-edit-outline"></i>
            <span>试卷批阅</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { mapActions } from 'vuex'

export default {
  data() {
    return {
      highRiskCount: 0
    }
  },
  mounted() {
    this.loadHighRiskCount()
  },
  methods: {
    ...mapActions(['logout']),
    async loadHighRiskCount() {
      try {
        const res = await this.$http.get('/grading/review-needed')
        if (res.data.code === 200) {
          this.highRiskCount = res.data.data.filter(s => s.needsManualReview).length
        }
      } catch (e) {
        console.error('加载高风险试卷数量失败')
      }
    },
    logout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.logout()
        this.$router.push('/login')
      })
    }
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #409EFF;
  color: white;
  padding: 0;
  height: 60px;
  line-height: 60px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-content h3 {
  margin: 0;
  color: white;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-info .el-button {
  color: white;
}

.aside {
  background: #fff;
  border-right: 1px solid #e6e6e6;
}

.main {
  background: #f0f2f5;
  overflow: auto;
}

.menu {
  border-right: none;
}

.menu-badge {
  margin-left: 10px;
}
</style>
