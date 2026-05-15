<template>
  <div class="risk-review">
    <div class="page-header">
      <h2>高风险试卷复核队列</h2>
      <el-alert
        title="高风险试卷指考试过程中存在异常行为的试卷，需要教师人工复核确认成绩有效性"
        type="warning"
        :closable="false"
        style="margin-left: 20px; flex: 1;"
      ></el-alert>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card risk-high">
          <div class="stat-content">
            <div class="stat-number">{{ stats.highRiskCount }}</div>
            <div class="stat-label">待复核高风险</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card risk-medium">
          <div class="stat-content">
            <div class="stat-number">{{ stats.mediumRiskCount }}</div>
            <div class="stat-label">中风险试卷</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card reviewed">
          <div class="stat-content">
            <div class="stat-number">{{ stats.reviewedCount }}</div>
            <div class="stat-label">已完成复核</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card total">
          <div class="stat-content">
            <div class="stat-number">{{ stats.totalCount }}</div>
            <div class="stat-label">提交总数量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选条件 -->
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="风险等级">
          <el-select v-model="filterForm.riskLevel" placeholder="全部" style="width: 120px;">
            <el-option label="全部" value=""></el-option>
            <el-option label="高风险" value="high"></el-option>
            <el-option label="中风险" value="medium"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="考试">
          <el-select v-model="filterForm.examId" placeholder="全部考试" style="width: 200px;">
            <el-option label="全部考试" value=""></el-option>
            <el-option
              v-for="exam in examList"
              :key="exam.id"
              :label="exam.name"
              :value="exam.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadSubmissions">筛选</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 高风险试卷列表 -->
    <el-card>
      <el-table :data="filteredSubmissions" border stripe>
        <el-table-column type="index" label="序号" width="60"></el-table-column>
        <el-table-column prop="studentName" label="学生姓名" width="120"></el-table-column>
        <el-table-column prop="examId" label="考试ID" width="120"></el-table-column>
        <el-table-column label="风险情况" width="200">
          <template slot-scope="scope">
            <div class="risk-info">
              <el-tag :type="getRiskType(scope.row.riskScore)" size="small">
                风险分: {{ scope.row.riskScore }}
              </el-tag>
            </div>
            <div class="risk-details">
              <span v-if="scope.row.screenSwitchCount > 0">
                <i class="el-icon-monitor"></i> 切屏{{ scope.row.screenSwitchCount }}次
              </span>
              <span v-if="scope.row.timeoutCount > 0">
                <i class="el-icon-time"></i> 超时{{ scope.row.timeoutCount }}次
              </span>
              <span v-if="scope.row.status === 'ABNORMAL_SUBMITTED'">
                <i class="el-icon-warning"></i> 异常提交
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="objectiveScore" label="客观题得分" width="100"></el-table-column>
        <el-table-column prop="totalScore" label="当前总分" width="100"></el-table-column>
        <el-table-column label="提交时间" width="180">
          <template slot-scope="scope">
            {{ formatTime(scope.row.submitTime) }}
          </template>
        </el-table-column>
        <el-table-column label="复核状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.needsManualReview ? 'danger' : 'success'" size="small">
              {{ scope.row.needsManualReview ? '待复核' : '已复核' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button size="small" type="primary" @click="goReview(scope.row)">
              {{ scope.row.needsManualReview ? '开始复核' : '查看详情' }}
            </el-button>
            <el-button
              v-if="scope.row.needsManualReview"
              size="small"
              type="success"
              @click="approveScore(scope.row)"
            >
              通过
            </el-button>
            <el-button
              v-if="scope.row.needsManualReview"
              size="small"
              type="danger"
              @click="rejectScore(scope.row)"
            >
              作废
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      submissions: [],
      examList: [],
      filterForm: {
        riskLevel: '',
        examId: ''
      },
      stats: {
        highRiskCount: 0,
        mediumRiskCount: 0,
        reviewedCount: 0,
        totalCount: 0
      }
    }
  },
  computed: {
    filteredSubmissions() {
      let list = this.submissions.filter(s => s.riskScore >= 30 || s.needsManualReview)
      
      if (this.filterForm.riskLevel === 'high') {
        list = list.filter(s => s.riskScore >= 50)
      } else if (this.filterForm.riskLevel === 'medium') {
        list = list.filter(s => s.riskScore >= 30 && s.riskScore < 50)
      }
      
      if (this.filterForm.examId) {
        list = list.filter(s => s.examId === this.filterForm.examId)
      }
      
      return list.sort((a, b) => {
        if (a.needsManualReview && !b.needsManualReview) return -1
        if (!a.needsManualReview && b.needsManualReview) return 1
        return b.riskScore - a.riskScore
      })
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
          this.examList = res.data.data
        }
      } catch (e) {
        console.error('加载考试列表失败')
      }
    },
    async loadSubmissions() {
      try {
        const res = await this.$http.get('/grading/review-needed')
        if (res.data.code === 200) {
          this.submissions = res.data.data
          this.calculateStats()
        }
      } catch (e) {
        this.$message.error('加载试卷列表失败')
      }
    },
    calculateStats() {
      const riskSubmissions = this.submissions.filter(s => s.riskScore >= 30)
      this.stats.highRiskCount = riskSubmissions.filter(s => s.riskScore >= 50 && s.needsManualReview).length
      this.stats.mediumRiskCount = riskSubmissions.filter(s => s.riskScore >= 30 && s.riskScore < 50).length
      this.stats.reviewedCount = this.submissions.filter(s => !s.needsManualReview && s.riskScore >= 30).length
      this.stats.totalCount = this.submissions.length
    },
    resetFilter() {
      this.filterForm = {
        riskLevel: '',
        examId: ''
      }
      this.loadSubmissions()
    },
    getRiskType(score) {
      if (score >= 50) return 'danger'
      if (score >= 30) return 'warning'
      return 'success'
    },
    formatTime(time) {
      if (!time) return '-'
      const date = new Date(time)
      return date.toLocaleString('zh-CN')
    },
    goReview(submission) {
      this.$router.push(`/teacher/grading/${submission.id}`)
    },
    async approveScore(submission) {
      try {
        await this.$confirm('确认该试卷成绩有效，复核通过？', '确认通过', {
          type: 'success'
        })
        const res = await this.$http.post('/grading/approve', {
          submissionId: submission.id
        })
        if (res.data.code === 200) {
          this.$message.success('已通过复核')
          this.loadSubmissions()
        }
      } catch (e) {}
    },
    async rejectScore(submission) {
      try {
        await this.$prompt('请输入作废原因：', '确认作废', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputType: 'textarea',
          inputPlaceholder: '请输入作废原因...'
        })
        const res = await this.$http.post('/grading/reject', {
          submissionId: submission.id
        })
        if (res.data.code === 200) {
          this.$message.success('已作废该试卷')
          this.loadSubmissions()
        }
      } catch (e) {}
    }
  }
}
</script>

<style scoped>
.risk-review {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  white-space: nowrap;
}

.stat-card {
  text-align: center;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.stat-card.risk-high {
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
}

.stat-card.risk-medium {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
}

.stat-card.reviewed {
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
}

.stat-card.total {
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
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

.risk-info {
  margin-bottom: 5px;
}

.risk-details {
  font-size: 12px;
  color: #999;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.risk-details span {
  display: flex;
  align-items: center;
  gap: 3px;
}
</style>
