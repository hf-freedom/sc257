<template>
  <div class="take-exam" :class="{ 'fullscreen-mode': isFullscreen }">
    <div class="exam-header">
      <div class="exam-title">{{ exam?.name }}</div>
      <div class="exam-info">
        <el-tag type="danger" v-if="screenSwitchCount >= maxScreenSwitches">
          切屏次数已超限！当前: {{ screenSwitchCount }}/{{ maxScreenSwitches }}
        </el-tag>
        <el-tag v-else type="info">
          切屏次数: {{ screenSwitchCount }}/{{ maxScreenSwitches }}
        </el-tag>
        <el-tag type="warning">风险分: {{ riskScore }}</el-tag>
        <el-tag :type="remainingTime < 300 ? 'danger' : remainingTime < 600 ? 'warning' : 'success'">
          {{ remainingTime < 300 ? '⚠️ ' : '' }}剩余时间: {{ formatTime(remainingTime) }}
        </el-tag>
      </div>
    </div>

    <div class="exam-content">
      <div class="question-list">
        <div v-for="(question, idx) in questions" :key="question.id" class="question-item">
          <div class="question-header">
            <span class="question-number">第{{ idx + 1 }}题</span>
            <el-tag :type="getDifficultyType(question.difficulty)" size="small">
              {{ getDifficultyText(question.difficulty) }}
            </el-tag>
            <span class="question-score">({{ question.score }}分)</span>
          </div>
          <div class="question-content">{{ question.content }}</div>

          <div v-if="question.type === 'single_choice'" class="options">
            <div v-for="(opt, optIdx) in question.options" :key="optIdx" class="option">
              <el-radio v-model="answers[question.id]" :label="String.fromCharCode(65 + optIdx)">
                {{ String.fromCharCode(65 + optIdx) }}. {{ opt }}
              </el-radio>
            </div>
          </div>

          <div v-if="question.type === 'multiple_choice'" class="options">
            <div v-for="(opt, optIdx) in question.options" :key="optIdx" class="option">
              <el-checkbox v-model="selectedOptions[question.id]" :label="String.fromCharCode(65 + optIdx)">
                {{ String.fromCharCode(65 + optIdx) }}. {{ opt }}
              </el-checkbox>
            </div>
          </div>

          <div v-if="question.type === 'judgment'" class="options">
            <el-radio v-model="answers[question.id]" label="true">正确</el-radio>
            <el-radio v-model="answers[question.id]" label="false">错误</el-radio>
          </div>

          <div v-if="question.type === 'short_answer' || question.type === 'essay'" class="answer-area">
            <el-input
              v-model="answers[question.id]"
              type="textarea"
              :rows="question.type === 'essay' ? 8 : 4"
              placeholder="请输入答案"
            ></el-input>
          </div>
        </div>
      </div>
    </div>

    <div class="exam-footer">
      <el-button type="primary" size="large" @click="submitExam(false)">交卷</el-button>
    </div>

    <el-dialog
      title="交卷确认"
      :visible.sync="submitDialogVisible"
      width="400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <p>确定要交卷吗？提交后将无法修改答案。</p>
      <p>已答题数: {{ answeredCount }}/{{ questions.length }}</p>
      <span slot="footer">
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSubmit(false)">确认交卷</el-button>
      </span>
    </el-dialog>

    <el-dialog
      title="考试时间到"
      :visible.sync="timeoutDialogVisible"
      width="450px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div style="text-align: center; padding: 20px 0;">
        <i class="el-icon-time" style="font-size: 48px; color: #F56C6C;"></i>
        <h3 style="margin: 15px 0; color: #333;">考试时间已结束</h3>
        <p style="color: #666; margin-bottom: 10px;">系统将自动提交您的试卷</p>
        <p style="color: #F56C6C; font-size: 14px;">
          <i class="el-icon-warning"></i> 超时记录：本次超时将增加风险分
        </p>
      </div>
      <span slot="footer">
        <el-button type="danger" @click="confirmSubmit(true)">确认并提交</el-button>
      </span>
    </el-dialog>

    <el-dialog
      title="提交成功"
      :visible.sync="submitSuccessVisible"
      width="450px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div style="text-align: center; padding: 20px 0;">
        <i class="el-icon-success" style="font-size: 48px; color: #67C23A;"></i>
        <h3 style="margin: 15px 0; color: #333;">试卷提交成功</h3>
        <div v-if="submitResult" style="text-align: left; background: #f5f7fa; padding: 15px; border-radius: 8px; margin-top: 15px;">
          <p><strong>提交状态：</strong>{{ getSubmissionStatus(submitResult.status) }}</p>
          <p><strong>客观题得分：</strong>{{ submitResult.objectiveScore }}分</p>
          <p><strong>当前风险分：</strong>{{ submitResult.riskScore }}分</p>
          <p v-if="submitResult.riskScore >= 50" style="color: #F56C6C;"><i class="el-icon-warning"></i> 注意：风险分过高，试卷将进入人工复核队列</p>
        </div>
      </div>
      <span slot="footer">
        <el-button type="primary" @click="goToResults">查看成绩</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      examId: '',
      submissionId: '',
      exam: null,
      questions: [],
      answers: {},
      selectedOptions: {},
      remainingTime: 0,
      timer: null,
      screenSwitchCount: 0,
      riskScore: 0,
      maxScreenSwitches: 3,
      submitDialogVisible: false,
      timeoutDialogVisible: false,
      submitSuccessVisible: false,
      submitResult: null,
      isFullscreen: false,
      visibilityCheckTimer: null,
      hasWarned5Min: false,
      hasWarned1Min: false
    }
  },
  computed: {
    answeredCount() {
      return Object.keys(this.answers).filter(k => this.answers[k] && this.answers[k].toString().trim()).length
    }
  },
  mounted() {
    this.examId = this.$route.params.examId
    this.startExam()
    this.setupVisibilityDetection()
    this.requestFullscreen()
  },
  beforeDestroy() {
    if (this.timer) clearInterval(this.timer)
    if (this.visibilityCheckTimer) clearInterval(this.visibilityCheckTimer)
    this.exitFullscreen()
    document.removeEventListener('visibilitychange', this.handleVisibilityChange)
  },
  methods: {
    async startExam() {
      try {
        const studentId = this.$store.state.user.id
        const res = await this.$http.post('/student/exam/start', { examId: this.examId, studentId })
        if (res.data.code === 200) {
          this.exam = res.data.data.exam
          this.questions = res.data.data.questions
          this.submissionId = res.data.data.submissionId
          this.remainingTime = this.exam.duration * 60
          this.maxScreenSwitches = this.exam.maxScreenSwitches
          this.startTimer()
        } else {
          this.$message.error(res.data.message)
          this.$router.back()
        }
      } catch (e) {
        this.$message.error('开始考试失败')
        this.$router.back()
      }
    },
    startTimer() {
      this.timer = setInterval(() => {
        this.remainingTime--
        
        if (this.remainingTime <= 300 && !this.hasWarned5Min) {
          this.$message.warning('注意：考试还剩5分钟！')
          this.hasWarned5Min = true
        }
        if (this.remainingTime <= 60 && !this.hasWarned1Min) {
          this.$message.error('注意：考试还剩1分钟！请尽快完成作答')
          this.hasWarned1Min = true
        }
        
        if (this.remainingTime <= 0) {
          clearInterval(this.timer)
          this.timeoutDialogVisible = true
        }
      }, 1000)
    },
    formatTime(seconds) {
      const h = Math.floor(seconds / 3600)
      const m = Math.floor((seconds % 3600) / 60)
      const s = seconds % 60
      return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
    },
    setupVisibilityDetection() {
      document.addEventListener('visibilitychange', this.handleVisibilityChange)
      this.visibilityCheckTimer = setInterval(() => {
        if (document.hidden) {
          this.handleScreenSwitch()
        }
      }, 500)
    },
    handleVisibilityChange() {
      if (document.hidden) {
        this.handleScreenSwitch()
      }
    },
    async handleScreenSwitch() {
      try {
        const res = await this.$http.post('/student/exam/recordScreenSwitch', {
          submissionId: this.submissionId
        })
        if (res.data.code === 200) {
          this.screenSwitchCount = res.data.data.screenSwitchCount
          this.riskScore = res.data.data.riskScore
          if (res.data.data.exceeded) {
            this.$message.warning('注意：切屏次数已超过限制！风险分已增加')
          }
        }
      } catch (e) {}
    },
    requestFullscreen() {
      const docElm = document.documentElement
      if (docElm.requestFullscreen) {
        docElm.requestFullscreen()
      } else if (docElm.webkitRequestFullScreen) {
        docElm.webkitRequestFullScreen()
      } else if (docElm.mozRequestFullScreen) {
        docElm.mozRequestFullScreen()
      } else if (docElm.msRequestFullscreen) {
        docElm.msRequestFullscreen()
      }
      this.isFullscreen = true
    },
    exitFullscreen() {
      if (document.exitFullscreen) {
        document.exitFullscreen()
      } else if (document.webkitExitFullscreen) {
        document.webkitExitFullscreen()
      } else if (document.mozCancelFullScreen) {
        document.mozCancelFullScreen()
      } else if (document.msExitFullscreen) {
        document.msExitFullscreen()
      }
      this.isFullscreen = false
    },
    submitExam(isAbnormal) {
      this.submitDialogVisible = true
    },
    async confirmSubmit(isTimeout) {
      this.submitDialogVisible = false
      this.timeoutDialogVisible = false
      this.convertMultipleChoiceAnswers()
      try {
        const res = await this.$http.post('/student/exam/submit', {
          submissionId: this.submissionId,
          answers: this.answers,
          isTimeout: isTimeout,
          isAbnormal: false
        })
        if (res.data.code === 200) {
          this.submitResult = res.data.data
          this.submitSuccessVisible = true
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('提交失败')
      }
    },
    convertMultipleChoiceAnswers() {
      for (const q of this.questions) {
        if (q.type === 'multiple_choice' && this.selectedOptions[q.id]) {
          this.answers[q.id] = this.selectedOptions[q.id].sort().join(',')
        }
      }
    },
    getSubmissionStatus(status) {
      const map = {
        submitted: '正常提交',
        force_submitted: '超时强制提交',
        abnormal_submitted: '异常提交'
      }
      return map[status] || status
    },
    goToResults() {
      this.$router.push('/student/results')
    },
    getDifficultyType(diff) {
      const map = { easy: 'success', medium: 'warning', hard: 'danger' }
      return map[diff] || 'info'
    },
    getDifficultyText(diff) {
      const map = { easy: '简单', medium: '中等', hard: '困难' }
      return map[diff] || diff
    }
  }
}
</script>

<style scoped>
.take-exam {
  min-height: 100vh;
  background: #f0f2f5;
  display: flex;
  flex-direction: column;
}

.take-exam.fullscreen-mode {
  background: #fff;
}

.exam-header {
  background: #67C23A;
  color: white;
  padding: 15px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exam-title {
  font-size: 20px;
  font-weight: bold;
}

.exam-info {
  display: flex;
  gap: 10px;
}

.exam-content {
  flex: 1;
  padding: 20px 30px;
  overflow-y: auto;
}

.question-list {
  max-width: 1000px;
  margin: 0 auto;
}

.question-item {
  background: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.question-number {
  font-weight: bold;
  font-size: 16px;
}

.question-score {
  color: #999;
  font-size: 14px;
}

.question-content {
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 20px;
  color: #333;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option {
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 4px;
}

.option:hover {
  background: #e9ecef;
}

.answer-area {
  margin-top: 10px;
}

.exam-footer {
  padding: 20px 30px;
  background: white;
  border-top: 1px solid #ddd;
  display: flex;
  justify-content: center;
}
</style>
