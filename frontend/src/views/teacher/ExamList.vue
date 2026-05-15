<template>
  <div class="exam-list">
    <div class="page-header">
      <h2>考试管理</h2>
      <el-button type="primary" @click="createExam">创建考试</el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card total">
          <div class="stat-content">
            <div class="stat-number">{{ exams.length }}</div>
            <div class="stat-label">考试总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card published">
          <div class="stat-content">
            <div class="stat-number">{{ publishedCount }}</div>
            <div class="stat-label">已发布</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card submitted">
          <div class="stat-content">
            <div class="stat-number">{{ totalSubmissions }}</div>
            <div class="stat-label">提交总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card makeup">
          <div class="stat-content">
            <div class="stat-number">{{ makeupEligibleCount }}</div>
            <div class="stat-label">可补考人数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-table :data="exams" border stripe>
      <el-table-column type="expand">
        <template slot-scope="scope">
          <div class="exam-detail">
            <el-descriptions :column="3" border size="small">
              <el-descriptions-item label="考试时长">{{ scope.row.duration }}分钟</el-descriptions-item>
              <el-descriptions-item label="最大考试次数">{{ scope.row.maxAttempts }}次</el-descriptions-item>
              <el-descriptions-item label="切屏限制">{{ scope.row.maxScreenSwitches }}次</el-descriptions-item>
              <el-descriptions-item label="及格分数">{{ scope.row.passingScore }}分</el-descriptions-item>
              <el-descriptions-item label="风险阈值">{{ scope.row.riskThreshold }}分</el-descriptions-item>
              <el-descriptions-item label="难度比例">
                简单{{ scope.row.difficultyRatio?.easy || 0 }}% /
                中等{{ scope.row.difficultyRatio?.medium || 0 }}% /
                困难{{ scope.row.difficultyRatio?.hard || 0 }}%
              </el-descriptions-item>
            </el-descriptions>

            <h4 style="margin: 15px 0 10px 0;">提交统计</h4>
            <el-row :gutter="20">
              <el-col :span="4">
                <div class="mini-stat">
                  <div class="mini-stat-number">{{ getExamStats(scope.row.id).total }}</div>
                  <div class="mini-stat-label">总提交</div>
                </div>
              </el-col>
              <el-col :span="4">
                <div class="mini-stat">
                  <div class="mini-stat-number success">{{ getExamStats(scope.row.id).passed }}</div>
                  <div class="mini-stat-label">通过</div>
                </div>
              </el-col>
              <el-col :span="4">
                <div class="mini-stat">
                  <div class="mini-stat-number danger">{{ getExamStats(scope.row.id).failed }}</div>
                  <div class="mini-stat-label">未通过</div>
                </div>
              </el-col>
              <el-col :span="4">
                <div class="mini-stat">
                  <div class="mini-stat-number warning">{{ getExamStats(scope.row.id).highRisk }}</div>
                  <div class="mini-stat-label">高风险</div>
                </div>
              </el-col>
              <el-col :span="4">
                <div class="mini-stat">
                  <div class="mini-stat-number info">{{ getExamStats(scope.row.id).makeup }}</div>
                  <div class="mini-stat-label">可补考</div>
                </div>
              </el-col>
              <el-col :span="4">
                <div class="mini-stat">
                  <div class="mini-stat-number">{{ getExamStats(scope.row.id).avgScore }}</div>
                  <div class="mini-stat-label">平均分</div>
                </div>
              </el-col>
            </el-row>

            <h4 style="margin: 15px 0 10px 0;">补考资格标准</h4>
            <el-tag type="info" style="margin-right: 10px;">成绩 < {{ scope.row.passingScore }}分</el-tag>
            <el-tag type="info" style="margin-right: 10px;">次数 < {{ scope.row.maxAttempts }}次</el-tag>
            <el-tag type="info">风险分 < {{ Math.floor(scope.row.riskThreshold * 0.8) }}分</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="考试名称" width="180"></el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
      <el-table-column prop="duration" label="时长" width="80"></el-table-column>
      <el-table-column prop="maxAttempts" label="次数" width="80"></el-table-column>
      <el-table-column prop="passingScore" label="及格分" width="80"></el-table-column>
      <el-table-column label="提交情况" width="180">
        <template slot-scope="scope">
          <el-tag size="small" type="info" style="margin-right: 5px;">
            {{ getExamStats(scope.row.id).total }}份提交
          </el-tag>
          <el-tag size="small" type="success" style="margin-right: 5px;" v-if="getExamStats(scope.row.id).passed > 0">
            {{ getExamStats(scope.row.id).passed }}通过
          </el-tag>
          <el-tag size="small" type="warning" v-if="getExamStats(scope.row.id).highRisk > 0">
            {{ getExamStats(scope.row.id).highRisk }}高风险
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="editExam(scope.row)">编辑</el-button>
          <el-button v-if="scope.row.status === 'DRAFT'" size="small" type="success" @click="publishExam(scope.row)">发布</el-button>
          <el-button v-if="scope.row.status === 'PUBLISHED'" size="small" type="warning" @click="viewQuestions(scope.row)">查看题目</el-button>
          <el-button size="small" type="info" @click="viewSubmissions(scope.row)">查看提交</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  data() {
    return {
      exams: [],
      submissions: []
    }
  },
  computed: {
    publishedCount() {
      return this.exams.filter(e => e.status === 'PUBLISHED').length
    },
    totalSubmissions() {
      return this.submissions.length
    },
    makeupEligibleCount() {
      return this.submissions.filter(s => s.makeUpEligible).length
    }
  },
  mounted() {
    this.loadExams()
    this.loadSubmissions()
  },
  methods: {
    async loadExams() {
      try {
        const res = await this.$http.get('/exam/list')
        if (res.data.code === 200) {
          this.exams = res.data.data
        }
      } catch (e) {
        this.$message.error('加载考试列表失败')
      }
    },
    async loadSubmissions() {
      try {
        const res = await this.$http.get('/grading/review-needed')
        if (res.data.code === 200) {
          this.submissions = res.data.data
        }
      } catch (e) {
        console.error('加载提交记录失败')
      }
    },
    getExamStats(examId) {
      const examSubmissions = this.submissions.filter(s => s.examId === examId)
      const total = examSubmissions.length
      const passed = examSubmissions.filter(s => s.passed).length
      const failed = examSubmissions.filter(s => s.passed === false).length
      const highRisk = examSubmissions.filter(s => s.riskScore >= 50).length
      const makeup = examSubmissions.filter(s => s.makeUpEligible).length
      const avgScore = total > 0 ? Math.round(examSubmissions.reduce((sum, s) => sum + (s.totalScore || 0), 0) / total) : 0

      return { total, passed, failed, highRisk, makeup, avgScore }
    },
    createExam() {
      this.$router.push('/teacher/exam/create')
    },
    editExam(exam) {
      this.$router.push(`/teacher/exam/edit/${exam.id}`)
    },
    viewQuestions(exam) {
      this.$router.push(`/teacher/exam/${exam.id}/questions`)
    },
    viewSubmissions(exam) {
      this.$router.push({ path: '/teacher/grading', query: { examId: exam.id } })
    },
    async publishExam(exam) {
      try {
        const res = await this.$http.put(`/exam/publish/${exam.id}`)
        if (res.data.code === 200) {
          this.$message.success('发布成功')
          this.loadExams()
        }
      } catch (e) {
        this.$message.error('发布失败')
      }
    },
    getStatusType(status) {
      const map = { DRAFT: 'info', PUBLISHED: 'success', FINISHED: 'danger' }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = { DRAFT: '草稿', PUBLISHED: '已发布', FINISHED: '已结束' }
      return map[status] || status
    }
  }
}
</script>

<style scoped>
.exam-list {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
}

.exam-detail {
  padding: 10px;
}

.exam-detail h4 {
  margin: 0;
  color: #333;
  font-size: 14px;
}

.stat-card {
  text-align: center;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-card.total {
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
}

.stat-card.published {
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
}

.stat-card.submitted {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
}

.stat-card.makeup {
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
}

.stat-content {
  padding: 10px 0;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.mini-stat {
  text-align: center;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.mini-stat-number {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.mini-stat-number.success {
  color: #67C23A;
}

.mini-stat-number.danger {
  color: #F56C6C;
}

.mini-stat-number.warning {
  color: #E6A23C;
}

.mini-stat-number.info {
  color: #909399;
}

.mini-stat-label {
  font-size: 12px;
  color: #666;
}
</style>
