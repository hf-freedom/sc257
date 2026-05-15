<template>
  <div class="question-manage">
    <div class="page-header">
      <h2>题目列表 - {{ examName }}</h2>
      <el-button v-if="examStatus === 'DRAFT'" type="primary" @click="showAddDialog">添加题目</el-button>
      <el-button @click="backToExamList">返回考试列表</el-button>
    </div>
    <el-table :data="questions" border stripe>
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
      <el-table-column v-if="examStatus === 'DRAFT'" label="操作" width="150">
        <template slot-scope="scope">
          <el-button size="mini" type="primary" @click="editQuestion(scope.row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="deleteQuestion(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑题目弹窗 -->
    <el-dialog :title="isEdit ? '编辑题目' : '添加题目'" :visible.sync="dialogVisible" width="700px">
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
        <el-form-item label="题目内容">
          <el-input v-model="questionForm.content" type="textarea" :rows="3"></el-input>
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
          <el-input v-model="questionForm.answer"></el-input>
        </el-form-item>
        <el-form-item label="分值">
          <el-input-number v-model="questionForm.score" :min="1" :max="100"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveQuestion">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      examId: '',
      examName: '',
      examStatus: '',
      questions: [],
      dialogVisible: false,
      isEdit: false,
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
    }
  },
  mounted() {
    this.examId = this.$route.params.id
    this.loadExamInfo()
    this.loadQuestions()
  },
  methods: {
    async loadExamInfo() {
      try {
        const res = await this.$http.get(`/exam/${this.examId}`)
        if (res.data.code === 200) {
          this.examName = res.data.data.name
          this.examStatus = res.data.data.status
        }
      } catch (e) {
        this.$message.error('加载考试信息失败')
      }
    },
    async loadQuestions() {
      try {
        const res = await this.$http.get(`/exam/questions/${this.examId}`)
        if (res.data.code === 200) {
          this.questions = res.data.data
        }
      } catch (e) {
        this.$message.error('加载题目失败')
      }
    },
    showAddDialog() {
      this.isEdit = false
      this.questionForm = {
        id: '',
        examId: this.examId,
        type: 'SINGLE_CHOICE',
        difficulty: 'EASY',
        content: '',
        options: ['', '', '', ''],
        answer: '',
        score: 10
      }
      this.dialogVisible = true
    },
    editQuestion(question) {
      this.isEdit = true
      this.questionForm = { ...question }
      if (!this.questionForm.options) {
        this.questionForm.options = ['', '', '', '']
      }
      this.dialogVisible = true
    },
    async deleteQuestion(question) {
      try {
        await this.$confirm('确定要删除这个题目吗？', '提示')
        const res = await this.$http.delete(`/exam/question/${this.examId}/${question.id}`)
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
      }
    },
    async saveQuestion() {
      try {
        let res
        if (this.isEdit) {
          res = await this.$http.put('/exam/question/update', this.questionForm)
        } else {
          res = await this.$http.post('/exam/question/add', this.questionForm)
        }
        if (res.data.code === 200) {
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.loadQuestions()
        }
      } catch (e) {
        this.$message.error('保存失败')
      }
    },
    backToExamList() {
      this.$router.push('/teacher/exams')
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
.question-manage {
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
</style>
