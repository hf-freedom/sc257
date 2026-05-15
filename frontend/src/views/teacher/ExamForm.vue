<template>
  <div class="exam-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑考试' : '创建考试' }}</h2>
    </div>

    <el-steps :active="activeStep" align-center style="margin-bottom: 30px;">
      <el-step title="基本设置" description="配置考试基本信息"></el-step>
      <el-step title="题库配置" description="添加和管理考试题目"></el-step>
      <el-step title="完成" description="预览并发布考试"></el-step>
    </el-steps>

    <!-- 步骤1: 基本设置 -->
    <el-card v-show="activeStep === 0">
      <el-form :model="form" label-width="120px">
        <el-form-item label="考试名称" required>
          <el-input v-model="form.name" style="width: 400px" placeholder="请输入考试名称"></el-input>
        </el-form-item>
        <el-form-item label="考试描述">
          <el-input v-model="form.description" type="textarea" :rows="3" style="width: 400px" placeholder="请输入考试描述"></el-input>
        </el-form-item>
        <el-form-item label="考试时长(分钟)" required>
          <el-input-number v-model="form.duration" :min="1" :max="480" style="width: 150px"></el-input-number>
        </el-form-item>
        <el-form-item label="最大考试次数" required>
          <el-input-number v-model="form.maxAttempts" :min="1" :max="5" style="width: 150px"></el-input-number>
        </el-form-item>
        <el-form-item label="切屏限制次数" required>
          <el-input-number v-model="form.maxScreenSwitches" :min="0" :max="20" style="width: 150px"></el-input-number>
        </el-form-item>
        <el-form-item label="风险阈值" required>
          <el-input-number v-model="form.riskThreshold" :min="0" :max="100" style="width: 150px"></el-input-number>
        </el-form-item>
        <el-form-item label="及格分数" required>
          <el-input-number v-model="form.passingScore" :min="0" :max="100" style="width: 150px"></el-input-number>
        </el-form-item>
        <el-form-item label="难度比例">
          <span style="margin-right: 10px">简单:</span>
          <el-input-number v-model="difficultyRatio.easy" :min="0" :max="100" style="width: 100px"></el-input-number>
          <span style="margin: 0 10px">中等:</span>
          <el-input-number v-model="difficultyRatio.medium" :min="0" :max="100" style="width: 100px"></el-input-number>
          <span style="margin: 0 10px">困难:</span>
          <el-input-number v-model="difficultyRatio.hard" :min="0" :max="100" style="width: 100px"></el-input-number>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="goToStep(1)">下一步: 配置题库</el-button>
          <el-button @click="cancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 步骤2: 题库配置 -->
    <el-card v-show="activeStep === 1">
      <div slot="header" class="card-header">
        <span>题目列表</span>
        <el-button type="primary" size="small" @click="showAddQuestion">添加题目</el-button>
      </div>

      <el-table :data="questions" border stripe style="margin-bottom: 20px;">
        <el-table-column type="index" label="序号" width="60"></el-table-column>
        <el-table-column prop="type" label="题型" width="100">
          <template slot-scope="scope">{{ getTypeText(scope.row.type) }}</template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template slot-scope="scope">
            <el-tag :type="getDifficultyType(scope.row.difficulty)" size="small">{{ getDifficultyText(scope.row.difficulty) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="score" label="分值" width="80"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="editQuestion(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="deleteQuestion(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="question-stats">
        <el-statistic title="题目总数" :value="questions.length"></el-statistic>
        <el-statistic title="总分" :value="totalScore"></el-statistic>
      </div>

      <div class="step-actions">
        <el-button @click="goToStep(0)">上一步</el-button>
        <el-button type="primary" @click="goToStep(2)">下一步: 预览并发布</el-button>
      </div>
    </el-card>

    <!-- 步骤3: 预览与完成 -->
    <el-card v-show="activeStep === 2">
      <div slot="header">考试预览</div>
      <el-descriptions :column="2" border style="margin-bottom: 30px;">
        <el-descriptions-item label="考试名称">{{ form.name }}</el-descriptions-item>
        <el-descriptions-item label="考试时长">{{ form.duration }}分钟</el-descriptions-item>
        <el-descriptions-item label="最大考试次数">{{ form.maxAttempts }}次</el-descriptions-item>
        <el-descriptions-item label="切屏限制">{{ form.maxScreenSwitches }}次</el-descriptions-item>
        <el-descriptions-item label="风险阈值">{{ form.riskThreshold }}分</el-descriptions-item>
        <el-descriptions-item label="及格分数">{{ form.passingScore }}分</el-descriptions-item>
        <el-descriptions-item label="题目数量">{{ questions.length }}道</el-descriptions-item>
        <el-descriptions-item label="总分">{{ totalScore }}分</el-descriptions-item>
      </el-descriptions>

      <h4>难度比例</h4>
      <el-progress :percentage="difficultyRatio.easy" :format="() => `简单: ${difficultyRatio.easy}%`" style="margin-bottom: 10px;"></el-progress>
      <el-progress :percentage="difficultyRatio.medium" color="#E6A23C" :format="() => `中等: ${difficultyRatio.medium}%`" style="margin-bottom: 10px;"></el-progress>
      <el-progress :percentage="difficultyRatio.hard" color="#F56C6C" :format="() => `困难: ${difficultyRatio.hard}%`"></el-progress>

      <div class="step-actions" style="margin-top: 30px;">
        <el-button @click="goToStep(1)">上一步</el-button>
        <el-button type="success" @click="saveAndPublish">保存并发布</el-button>
        <el-button type="primary" @click="save">保存草稿</el-button>
      </div>
    </el-card>

    <!-- 添加/编辑题目弹窗 -->
    <el-dialog :title="isQuestionEdit ? '编辑题目' : '添加题目'" :visible.sync="questionDialogVisible" width="700px">
      <el-form :model="questionForm" label-width="100px">
        <el-form-item label="题型">
          <el-select v-model="questionForm.type" style="width: 200px">
            <el-option label="单选题" value="SINGLE_CHOICE"></el-option>
            <el-option label="多选题" value="MULTIPLE_CHOICE"></el-option>
            <el-option label="判断题" value="JUDGMENT"></el-option>
            <el-option label="简答题" value="SHORT_ANSWER"></el-option>
            <el-option label="论述题" value="ESSAY"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="questionForm.difficulty" style="width: 200px">
            <el-option label="简单" value="EASY"></el-option>
            <el-option label="中等" value="MEDIUM"></el-option>
            <el-option label="困难" value="HARD"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" required>
          <el-input v-model="questionForm.content" type="textarea" :rows="3" placeholder="请输入题目内容"></el-input>
        </el-form-item>
        <el-form-item v-if="isChoiceType" label="选项">
          <div v-for="(opt, idx) in questionForm.options" :key="idx" style="margin-bottom: 10px; display: flex; align-items: center;">
            <span style="width: 30px; font-weight: bold;">{{ String.fromCharCode(65 + idx) }}.</span>
            <el-input v-model="questionForm.options[idx]" style="flex: 1; margin-right: 10px;"></el-input>
            <el-button size="mini" type="danger" icon="el-icon-delete" @click="removeOption(idx)"></el-button>
          </div>
          <el-button size="small" @click="addOption">添加选项</el-button>
        </el-form-item>
        <el-form-item label="正确答案" v-if="questionForm.type !== 'SHORT_ANSWER' && questionForm.type !== 'ESSAY'">
          <el-input v-model="questionForm.answer" placeholder="如: A 或 A,B 或 true"></el-input>
        </el-form-item>
        <el-form-item label="分值" required>
          <el-input-number v-model="questionForm.score" :min="1" :max="100"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="questionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveQuestion">保存题目</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      isEdit: false,
      activeStep: 0,
      form: {
        id: '',
        name: '',
        description: '',
        duration: 60,
        maxAttempts: 2,
        maxScreenSwitches: 3,
        riskThreshold: 50,
        passingScore: 60,
        teacherId: 't1'
      },
      difficultyRatio: {
        easy: 50,
        medium: 30,
        hard: 20
      },
      questions: [],
      questionDialogVisible: false,
      isQuestionEdit: false,
      questionForm: {
        id: '',
        examId: '',
        type: 'SINGLE_CHOICE',
        difficulty: 'EASY',
        content: '',
        options: ['', '', '', ''],
        answer: '',
        score: 10
      }
    }
  },
  computed: {
    isChoiceType() {
      return this.questionForm.type === 'SINGLE_CHOICE' || this.questionForm.type === 'MULTIPLE_CHOICE'
    },
    totalScore() {
      return this.questions.reduce((sum, q) => sum + (q.score || 0), 0)
    }
  },
  mounted() {
    if (this.$route.params.id) {
      this.isEdit = true
      this.loadExam(this.$route.params.id)
    }
  },
  methods: {
    goToStep(step) {
      if (step === 1 && !this.form.name) {
        this.$message.warning('请先填写考试名称')
        return
      }
      this.activeStep = step
    },
    async loadExam(id) {
      try {
        const res = await this.$http.get(`/exam/${id}`)
        if (res.data.code === 200) {
          Object.assign(this.form, res.data.data)
          if (res.data.data.difficultyRatio) {
            this.difficultyRatio = { ...res.data.data.difficultyRatio }
          }
          this.loadQuestions()
        }
      } catch (e) {
        this.$message.error('加载考试信息失败')
      }
    },
    async loadQuestions() {
      try {
        const res = await this.$http.get(`/exam/questions/${this.form.id}`)
        if (res.data.code === 200) {
          this.questions = res.data.data
        }
      } catch (e) {
        this.$message.error('加载题目失败')
      }
    },
    showAddQuestion() {
      if (!this.form.id) {
        this.$message.warning('请先保存考试基本信息')
        return
      }
      this.isQuestionEdit = false
      this.questionForm = {
        id: '',
        examId: this.form.id,
        type: 'SINGLE_CHOICE',
        difficulty: 'EASY',
        content: '',
        options: ['', '', '', ''],
        answer: '',
        score: 10
      }
      this.questionDialogVisible = true
    },
    editQuestion(question) {
      this.isQuestionEdit = true
      this.questionForm = { ...question }
      if (!this.questionForm.options) {
        this.questionForm.options = ['', '', '', '']
      }
      this.questionDialogVisible = true
    },
    async deleteQuestion(question) {
      try {
        await this.$confirm('确定要删除这个题目吗？', '提示')
        const res = await this.$http.delete(`/exam/question/${this.form.id}/${question.id}`)
        if (res.data.code === 200) {
          this.$message.success('删除成功')
          this.loadQuestions()
        }
      } catch (e) {}
    },
    addOption() {
      this.questionForm.options.push('')
    },
    removeOption(idx) {
      if (this.questionForm.options.length > 2) {
        this.questionForm.options.splice(idx, 1)
      } else {
        this.$message.warning('至少需要2个选项')
      }
    },
    async saveQuestion() {
      if (!this.questionForm.content) {
        this.$message.warning('请输入题目内容')
        return
      }
      try {
        let res
        if (this.isQuestionEdit) {
          res = await this.$http.put('/exam/question/update', this.questionForm)
        } else {
          res = await this.$http.post('/exam/question/add', this.questionForm)
        }
        if (res.data.code === 200) {
          this.$message.success('保存成功')
          this.questionDialogVisible = false
          this.loadQuestions()
        }
      } catch (e) {
        this.$message.error('保存失败')
      }
    },
    async save() {
      this.form.difficultyRatio = { ...this.difficultyRatio }
      try {
        let res
        if (this.isEdit) {
          res = await this.$http.put('/exam/update', this.form)
        } else {
          res = await this.$http.post('/exam/create', this.form)
          if (res.data.code === 200) {
            this.form.id = res.data.data.id
            this.isEdit = true
          }
        }
        if (res.data.code === 200) {
          this.$message.success('保存成功')
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('保存失败')
      }
    },
    async saveAndPublish() {
      if (this.questions.length === 0) {
        this.$message.warning('请至少添加一道题目')
        return
      }
      this.form.difficultyRatio = { ...this.difficultyRatio }
      this.form.totalScore = this.totalScore
      try {
        let res
        if (this.isEdit) {
          res = await this.$http.put('/exam/update', this.form)
        } else {
          res = await this.$http.post('/exam/create', this.form)
          if (res.data.code === 200) {
            this.form.id = res.data.data.id
          }
        }
        if (res.data.code === 200) {
          const publishRes = await this.$http.put(`/exam/publish/${this.form.id}`)
          if (publishRes.data.code === 200) {
            this.$message.success('考试发布成功！')
            this.$router.push('/teacher/exams')
          }
        }
      } catch (e) {
        this.$message.error('发布失败')
      }
    },
    cancel() {
      this.$router.back()
    },
    getTypeText(type) {
      const map = {
        SINGLE_CHOICE: '单选题',
        MULTIPLE_CHOICE: '多选题',
        JUDGMENT: '判断题',
        SHORT_ANSWER: '简答题',
        ESSAY: '论述题',
        single_choice: '单选题',
        multiple_choice: '多选题',
        judgment: '判断题',
        short_answer: '简答题',
        essay: '论述题'
      }
      return map[type] || type
    },
    getDifficultyText(diff) {
      const map = { EASY: '简单', MEDIUM: '中等', HARD: '困难', easy: '简单', medium: '中等', hard: '困难' }
      return map[diff] || diff
    },
    getDifficultyType(diff) {
      const map = { EASY: 'success', easy: 'success', MEDIUM: 'warning', medium: 'warning', HARD: 'danger', hard: 'danger' }
      return map[diff] || 'info'
    }
  }
}
</script>

<style scoped>
.exam-form {
  padding: 20px;
}

.page-header h2 {
  margin: 0 0 20px 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-stats {
  display: flex;
  gap: 40px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
}

.step-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

h4 {
  margin: 20px 0 15px 0;
  color: #333;
}
</style>
