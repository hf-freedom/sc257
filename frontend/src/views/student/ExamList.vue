<template>
  <div class="exam-list">
    <div class="page-header">
      <h2>可参加的考试</h2>
    </div>
    <el-table :data="exams" border stripe>
      <el-table-column prop="name" label="考试名称" width="200"></el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column prop="duration" label="时长(分钟)" width="120"></el-table-column>
      <el-table-column prop="maxAttempts" label="可考次数" width="100"></el-table-column>
      <el-table-column prop="passingScore" label="及格分" width="100"></el-table-column>
      <el-table-column label="操作" width="120">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="startExam(scope.row)">开始考试</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  data() {
    return {
      exams: []
    }
  },
  mounted() {
    this.loadExams()
  },
  methods: {
    async loadExams() {
      try {
        const studentId = this.$store.state.user.id
        const res = await this.$http.get(`/student/exam/available/${studentId}`)
        if (res.data.code === 200) {
          this.exams = res.data.data
        }
      } catch (e) {
        this.$message.error('加载考试列表失败')
      }
    },
    startExam(exam) {
      this.$confirm(`确定要开始"${exam.name}"吗？开始后将无法暂停`, '提示', {
        confirmButtonText: '开始',
        cancelButtonText: '取消'
      }).then(() => {
        this.$router.push(`/student/exam/${exam.id}`)
      })
    }
  }
}
</script>

<style scoped>
.exam-list {
  padding: 20px;
}

.page-header h2 {
  margin: 0 0 20px 0;
}
</style>
