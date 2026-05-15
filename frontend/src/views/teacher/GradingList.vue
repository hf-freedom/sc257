<template>
  <div class="grading-list">
    <div class="page-header">
      <h2>试卷批阅</h2>
      <el-select
        v-model="filterExamId"
        placeholder="筛选考试"
        clearable
        style="width: 200px; margin-left: 20px;"
        @change="loadSubmissions"
      >
        <el-option
          v-for="exam in exams"
          :key="exam.id"
          :label="exam.name"
          :value="exam.id"
        ></el-option>
      </el-select>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="5">
        <el-card class="stat-card total">
          <div class="stat-content">
            <div class="stat-number">{{ stats.total }}</div>
            <div class="stat-label">待批阅</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="5">
        <el-card class="stat-card reviewed">
          <div class="stat-content">
            <div class="stat-number">{{ stats.reviewed }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="5">
        <el-card class="stat-card passed">
          <div class="stat-content">
            <div class="stat-number">{{ stats.passed }}</div>
            <div class="stat-label">通过人数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="5">
        <el-card class="stat-card highrisk">
          <div class="stat-content">
            <div class="stat-number">{{ stats.highRisk }}</div>
            <div class="stat-label">高风险</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card makeup">
          <div class="stat-content">
            <div class="stat-number">{{ stats.makeup }}</div>
            <div class="stat-label">可补考</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-alert
      title="补考资格判定标准"
      type="info"
      :closable="false"
      style="margin-bottom: 20px;"
    >
      <div slot="default">
        <el-tag type="success" style="margin-right: 10px;">成绩未通过</el-tag>
        <el-tag type="success" style="margin-right: 10px;">还有考试次数</el-tag>
        <el-tag type="success">风险分低于阈值80%</el-tag>
      </div>
    </el-alert>

    <el-card>
      <el-table :data="filteredSubmissions" border stripe>
        <el-table-column type="expand">
          <template slot-scope="scope">
            <div class="detail-info">
              <h4>基本信息</h4>
              <el-descriptions :column="4" border size="small">
                <el-descriptions-item label="学生">{{ scope.row.studentName }}</el-descriptions-item>
                <el-descriptions-item label="考试ID">{{ scope.row.examId }}</el-descriptions-item>
                <el-descriptions-item label="第几次考试">第 {{ scope.row.attemptNumber }} 次</el-descriptions-item>
                <el-descriptions-item label="提交时间">{{ formatTime(scope.row.submitTime) }}</el-descriptions-item>
              </el-descriptions>

              <h4 style="margin-top: 15px;">成绩信息</h4>
              <el-descriptions :column="3" border size="small">
                <el-descriptions-item label="客观题得分">{{ scope.row.objectiveScore }}分</el-descriptions-item>
                <el-descriptions-item label="主观题得分">{{ scope.row.subjectiveScore || 0 }}分</el-descriptions-item>
                <el-descriptions-item label="总分">
                  <span :style="{color: scope.row.passed ? '#67C23A' : '#F56C6C', fontWeight: 'bold'}">
                    {{ (scope.row.objectiveScore || 0) + (scope.row.subjectiveScore || 0) }}分
                  </span>
                </el-descriptions-item>
              </el-descriptions>

              <h4 style="margin-top: 15px;">违规记录</h4>
              <el-descriptions :column="3" border size="small">
                <el-descriptions-item label="切屏次数">
                  <el-tag :type="scope.row.screenSwitchCount > 0 ? 'warning' : 'info'" size="small">
                    {{ scope.row.screenSwitchCount }} 次
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="超时次数">
                  <el-tag :type="scope.row.timeoutCount > 0 ? 'danger' : 'info'" size="small">
                    {{ scope.row.timeoutCount }} 次
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="异常提交">
                  <el-tag :type="scope.row.abnormalSubmitCount > 0 ? 'danger' : 'info'" size="small">
                    {{ scope.row.abnormalSubmitCount }} 次
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>

              <h4 style="margin-top: 15px;">补考资格判定</h4>
              <div class="criteria-list">
                <div class="criteria-item">
                  <span class="criteria-label">成绩未通过：</span>
                  <el-tag :type="!scope.row.passed ? 'success' : 'info'" size="small">
                    {{ !scope.row.passed ? '是' : '否' }}
                  </el-tag>
                </div>
                <div class="criteria-item">
                  <span class="criteria-label">剩余考试次数：</span>
                  <el-tag :type="scope.row.attemptNumber < 2 ? 'success' : 'danger'" size="small">
                    {{ scope.row.attemptNumber < 2 ? '有' : '无' }}
                  </el-tag>
                </div>
                <div class="criteria-item">
                  <span class="criteria-label">风险分达标：</span>
                  <el-tag :type="scope.row.riskScore < 40 ? 'success' : 'danger'" size="small">
                    {{ scope.row.riskScore < 40 ? '是' : '否' }}
                  </el-tag>
                </div>
                <div class="criteria-item">
                  <span class="criteria-label">综合判定：</span>
                  <el-tag :type="scope.row.makeUpEligible ? 'success' : 'danger'" size="small">
                    {{ scope.row.makeUpEligible ? '具备补考资格' : '不具备补考资格' }}
                  </el-tag>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="studentName" label="学生姓名" width="120"></el-table-column>
        <el-table-column prop="examId" label="考试ID" width="120"></el-table-column>
        <el-table-column prop="attemptNumber" label="第几次" width="80"></el-table-column>
        <el-table-column label="风险情况" width="220">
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
              <span v-if="scope.row.status === 'force_submitted'">
                <i class="el-icon-warning"></i> 异常提交
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="objectiveScore" label="客观题" width="100"></el-table-column>
        <el-table-column prop="totalScore" label="总分" width="100">
          <template slot-scope="scope">
            <strong :style="{color: scope.row.passed ? '#67C23A' : '#F56C6C'}">
              {{ scope.row.totalScore || scope.row.objectiveScore || 0 }}
            </strong>
          </template>
        </el-table-column>
        <el-table-column label="补考资格" width="120">
          <template slot-scope="scope">
            <el-tag :type="getMakeUpType(scope.row)" size="small">
              {{ getMakeUpText(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="复核状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.needsManualReview ? 'danger' : 'success'" size="small">
              {{ scope.row.needsManualReview ? '待复核' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button size="small" type="primary" @click="goGrading(scope.row.id)">
              {{ scope.row.status === 'reviewed' ? '查看' : '批阅' }}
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
      exams: [],
      filterExamId: ''
    }
  },
  computed: {
    stats() {
      const data = this.filteredSubmissions
      return {
        total: data.filter(s => s.status !== 'reviewed').length,
        reviewed: data.filter(s => s.status === 'reviewed').length,
        passed: data.filter(s => s.passed).length,
        highRisk: data.filter(s => s.riskScore >= 50).length,
        makeup: data.filter(s => s.makeUpEligible).length
      }
    },
    filteredSubmissions() {
      if (this.filterExamId) {
        return this.submissions.filter(s => s.examId === this.filterExamId)
      }
      return this.submissions
    }
  },
  mounted() {
    this.loadExams()
    this.loadSubmissions()
    if (this.$route.query.examId) {
      this.filterExamId = this.$route.query.examId
    }
  },
  methods: {
    async loadExams() {
      try {
        const res = await this.$http.get('/exam/list')
        if (res.data.code === 200) {
          this.exams = res.data.data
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
        }
      } catch (e) {
        this.$message.error('加载试卷列表失败')
      }
    },
    getRiskType(score) {
      if (score >= 50) return 'danger'
      if (score >= 30) return 'warning'
      return 'success'
    },
    getMakeUpType(row) {
      if (row.makeUpEligible) return 'success'
      if (row.passed) return 'info'
      return 'danger'
    },
    getMakeUpText(row) {
      if (row.makeUpEligible) return '可补考'
      if (row.passed) return '已通过'
      if (row.attemptNumber >= 2) return '次数用尽'
      if (row.riskScore >= 40) return '风险过高'
      return '不符合'
    },
    getStatusType(status) {
      const map = {
        need_manual_check: 'danger',
        pending_review: 'warning',
        reviewed: 'success',
        force_submitted: 'danger',
        abnormal_submitted: 'danger'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        submitted: '已提交',
        force_submitted: '超时提交',
        abnormal_submitted: '异常提交',
        pending_review: '待批改',
        reviewed: '已批改',
        need_manual_check: '需人工复核'
      }
      return map[status] || status
    },
    formatTime(time) {
      if (!time) return '-'
      const date = new Date(time)
      return date.toLocaleString('zh-CN')
    },
    goGrading(submissionId) {
      this.$router.push(`/teacher/grading/${submissionId}`)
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
.grading-list {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
}

.detail-info {
  padding: 10px;
}

.detail-info h4 {
  margin: 0 0 10px 0;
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

.stat-card.reviewed {
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
}

.stat-card.passed {
  background: linear-gradient(135deg, #e6f7ff 0%, #b5e5ff 100%);
}

.stat-card.highrisk {
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
}

.stat-card.makeup {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
}

.stat-content {
  padding: 10px 0;
}

.stat-number {
  font-size: 28px;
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

.criteria-list {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.criteria-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.criteria-item:last-child {
  margin-bottom: 0;
}

.criteria-label {
  width: 120px;
  color: #666;
}
</style>
