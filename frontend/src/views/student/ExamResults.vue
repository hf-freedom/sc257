<template>
  <div class="exam-results">
    <div class="page-header">
      <h2>考试成绩</h2>
    </div>

    <el-alert
      title="补考资格说明"
      type="info"
      :closable="false"
      style="margin-bottom: 20px;"
    >
      <div slot="default">
        <p>补考资格综合判断依据：</p>
        <ul>
          <li>✅ 成绩未通过（低于及格线）</li>
          <li>✅ 剩余考试次数（未达到最大考试次数）</li>
          <li>✅ 风险分低于阈值（无严重违规记录）</li>
        </ul>
      </div>
    </el-alert>

    <el-table :data="submissions" border stripe>
      <el-table-column type="expand">
        <template slot-scope="scope">
          <div class="detail-info">
            <h4>补考资格综合分析</h4>
            <el-descriptions :column="3" border size="small">
              <el-descriptions-item label="考试成绩">
                <span :style="{color: scope.row.passed ? '#67C23A' : '#F56C6C'}">
                  {{ scope.row.totalScore || 0 }}分
                  <el-tag :type="scope.row.passed ? 'success' : 'danger'" size="small" style="margin-left: 10px;">
                    {{ scope.row.passed ? '通过' : '未通过' }}
                  </el-tag>
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="当前次数">
                第 {{ scope.row.attemptNumber }} 次
              </el-descriptions-item>
              <el-descriptions-item label="风险状态">
                <el-tag :type="getRiskType(scope.row.riskScore)" size="small">
                  风险分: {{ scope.row.riskScore || 0 }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <h4 style="margin-top: 15px;">资格判定明细</h4>
            <div class="criteria-list">
              <div class="criteria-item">
                <span class="criteria-label">成绩未通过：</span>
                <el-tag :type="!scope.row.passed ? 'success' : 'info'" size="small">
                  {{ !scope.row.passed ? '符合要求' : '已通过，无需补考' }}
                </el-tag>
              </div>
              <div class="criteria-item">
                <span class="criteria-label">剩余考试次数：</span>
                <el-tag :type="scope.row.attemptNumber < 2 ? 'success' : 'danger'" size="small">
                  {{ scope.row.attemptNumber < 2 ? '还有补考机会' : '已达到最大次数' }}
                </el-tag>
              </div>
              <div class="criteria-item">
                <span class="criteria-label">风险分达标：</span>
                <el-tag :type="scope.row.riskScore < 40 ? 'success' : 'danger'" size="small">
                  {{ scope.row.riskScore < 40 ? '风险分较低' : '风险分过高，需人工复核' }}
                </el-tag>
              </div>
            </div>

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
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="examId" label="考试ID" width="120"></el-table-column>
      <el-table-column prop="attemptNumber" label="第几次" width="80"></el-table-column>
      <el-table-column label="提交情况" width="220">
        <template slot-scope="scope">
          <div v-if="scope.row.screenSwitchCount > 0 || scope.row.timeoutCount > 0 || scope.row.abnormalSubmitCount > 0">
            <el-tag v-if="scope.row.timeoutCount > 0" size="small" type="danger" style="margin-right: 5px;">
              超时{{ scope.row.timeoutCount }}次
            </el-tag>
            <el-tag v-if="scope.row.screenSwitchCount > 0" size="small" type="warning" style="margin-right: 5px;">
              切屏{{ scope.row.screenSwitchCount }}次
            </el-tag>
            <el-tag v-if="scope.row.abnormalSubmitCount > 0" size="small" type="danger">
              异常提交
            </el-tag>
          </div>
          <span v-else style="color: #999;">正常提交</span>
        </template>
      </el-table-column>
      <el-table-column prop="objectiveScore" label="客观题得分" width="120"></el-table-column>
      <el-table-column prop="subjectiveScore" label="主观题得分" width="120"></el-table-column>
      <el-table-column prop="totalScore" label="总分" width="100">
        <template slot-scope="scope">
          <strong :style="{color: scope.row.passed ? '#67C23A' : '#F56C6C'}">
            {{ scope.row.totalScore || 0 }}
          </strong>
        </template>
      </el-table-column>
      <el-table-column prop="riskScore" label="风险分" width="100">
        <template slot-scope="scope">
          <el-tag :type="getRiskType(scope.row.riskScore)" size="small">
            {{ scope.row.riskScore || 0 }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="是否通过" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.passed ? 'success' : 'danger'" size="small">
            {{ scope.row.passed ? '通过' : '未通过' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="补考资格" width="120">
        <template slot-scope="scope">
          <el-tag :type="getMakeUpType(scope.row)" size="small">
            {{ getMakeUpText(scope.row) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="small">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  data() {
    return {
      submissions: []
    }
  },
  mounted() {
    this.loadSubmissions()
  },
  methods: {
    async loadSubmissions() {
      try {
        const studentId = this.$store.state.user.id
        const res = await this.$http.get(`/student/exam/submissions/${studentId}`)
        if (res.data.code === 200) {
          this.submissions = res.data.data.sort((a, b) => new Date(b.submitTime) - new Date(a.submitTime))
        }
      } catch (e) {
        this.$message.error('加载成绩失败')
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
      return '不符合条件'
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
        force_submitted: '超时强制提交',
        abnormal_submitted: '异常提交',
        pending_review: '待批改',
        reviewed: '已批改',
        need_manual_check: '需人工复核'
      }
      return map[status] || status
    }
  }
}
</script>

<style scoped>
.exam-results {
  padding: 20px;
}

.page-header h2 {
  margin: 0 0 20px 0;
}

.detail-info {
  padding: 10px;
}

.detail-info h4 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 14px;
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
