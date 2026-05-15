<template>
  <div class="grading-detail">
    <div class="page-header">
      <h2>试卷批阅</h2>
      <el-button type="primary" @click="completeGrading">完成批阅</el-button>
    </div>

    <el-card v-if="submission" class="submission-info">
      <div slot="header">
        <span>提交信息 - {{ submission.studentName }}</span>
        <el-tag :type="submission.riskScore >= 50 ? 'danger' : 'success'" style="margin-left: 20px">
          风险分: {{ submission.riskScore }}
        </el-tag>
      </div>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="考试ID">{{ submission.examId }}</el-descriptions-item>
        <el-descriptions-item label="第几次">{{ submission.attemptNumber }}</el-descriptions-item>
        <el-descriptions-item label="切屏次数">{{ submission.screenSwitchCount }}</el-descriptions-item>
        <el-descriptions-item label="客观题得分">{{ submission.objectiveScore || 0 }}</el-descriptions-item>
        <el-descriptions-item label="主观题得分">{{ submission.subjectiveScore || 0 }}</el-descriptions-item>
        <el-descriptions-item label="总分">{{ submission.totalScore || submission.objectiveScore }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <div v-for="(question, idx) in questions" :key="question.id" class="question-card">
      <el-card>
        <div slot="header">
          <span>第{{ idx + 1 }}题 ({{ question.score }}分)</span>
          <el-tag :type="getTypeColor(question.type)" size="small">{{ getTypeText(question.type) }}</el-tag>
        </div>
        <div class="question-content">{{ question.content }}</div>

        <div v-if="question.options && question.options.length" class="options">
          <div v-for="(opt, optIdx) in question.options" :key="optIdx" class="option">
            <span>{{ String.fromCharCode(65 + optIdx) }}. {{ opt }}</span>
          </div>
        </div>

        <el-divider content-position="left">学生答案</el-divider>
        <div class="student-answer">{{ answers[question.id] || '（未作答）' }}</div>

        <el-divider content-position="left" v-if="question.answer">正确答案</el-divider>
        <div class="correct-answer" v-if="question.answer">{{ question.answer }}</div>

        <div v-if="!question.type?.includes('choice') && question.type !== 'judgment'" class="grading-input">
          <el-divider content-position="left">评分</el-divider>
          <el-input-number v-model="subjectiveScores[question.id]" :min="0" :max="question.score" label="得分"></el-input-number>
          <span style="margin-left: 20px">满分: {{ question.score }}分</span>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      submissionId: '',
      submission: null,
      questions: [],
      answers: {},
      subjectiveScores: {}
    }
  },
  mounted() {
    this.submissionId = this.$route.params.submissionId
    this.loadDetail()
  },
  methods: {
    async loadDetail() {
      try {
        const res = await this.$http.get(`/grading/submission-detail/${this.submissionId}`)
        if (res.data.code === 200) {
          this.submission = res.data.data.submission
          this.questions = res.data.data.questions
          this.answers = this.submission.answers || {}
        }
      } catch (e) {
        this.$message.error('加载详情失败')
      }
    },
    async completeGrading() {
      try {
        let totalSubjective = 0
        for (const qid in this.subjectiveScores) {
          totalSubjective += this.subjectiveScores[qid] || 0
        }
        this.$message.success(`主观题总分: ${totalSubjective}分`)
        const res = await this.$http.post('/grading/complete-grading', {
          submissionId: this.submissionId
        })
        if (res.data.code === 200) {
          this.$message.success('批阅完成')
          this.$router.back()
        }
      } catch (e) {
        this.$message.error('操作失败')
      }
    },
    getTypeText(type) {
      const map = {
        single_choice: '单选题',
        multiple_choice: '多选题',
        judgment: '判断题',
        short_answer: '简答题',
        essay: '论述题'
      }
      return map[type] || type
    },
    getTypeColor(type) {
      if (type === 'short_answer' || type === 'essay') return 'warning'
      return 'info'
    }
  }
}
</script>

<style scoped>
.grading-detail {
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

.submission-info {
  margin-bottom: 20px;
}

.question-card {
  margin-bottom: 20px;
}

.question-content {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 10px;
}

.options {
  margin-bottom: 20px;
}

.option {
  padding: 5px 0;
}

.student-answer {
  padding: 15px;
  background: #f0f9ff;
  border-radius: 4px;
  border-left: 4px solid #409EFF;
}

.correct-answer {
  padding: 15px;
  background: #f0f9eb;
  border-radius: 4px;
  border-left: 4px solid #67C23A;
}

.grading-input {
  margin-top: 20px;
}
</style>
