import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/teacher',
    name: 'teacher',
    component: () => import('@/views/TeacherLayout.vue'),
    meta: { requiresAuth: true, role: 'teacher' },
    children: [
      {
        path: 'exams',
        name: 'teacher-exams',
        component: () => import('@/views/teacher/ExamList.vue')
      },
      {
        path: 'exam/create',
        name: 'create-exam',
        component: () => import('@/views/teacher/ExamForm.vue')
      },
      {
        path: 'exam/edit/:id',
        name: 'edit-exam',
        component: () => import('@/views/teacher/ExamForm.vue')
      },
      {
        path: 'exam/:id/questions',
        name: 'manage-questions',
        component: () => import('@/views/teacher/QuestionManage.vue')
      },
      {
        path: 'review',
        name: 'risk-review',
        component: () => import('@/views/teacher/RiskReview.vue')
      },
      {
        path: 'grading',
        name: 'grading',
        component: () => import('@/views/teacher/GradingList.vue')
      },
      {
        path: 'grading/:submissionId',
        name: 'grading-detail',
        component: () => import('@/views/teacher/GradingDetail.vue')
      }
    ]
  },
  {
    path: '/student',
    name: 'student',
    component: () => import('@/views/StudentLayout.vue'),
    meta: { requiresAuth: true, role: 'student' },
    children: [
      {
        path: 'exams',
        name: 'student-exams',
        component: () => import('@/views/student/ExamList.vue')
      },
      {
        path: 'exam/:examId',
        name: 'take-exam',
        component: () => import('@/views/student/TakeExam.vue')
      },
      {
        path: 'results',
        name: 'exam-results',
        component: () => import('@/views/student/ExamResults.vue')
      }
    ]
  },
  {
    path: '*',
    redirect: '/login'
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  const isLoggedIn = store.getters.isLoggedIn
  const userRole = store.getters.userRole

  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/login')
  } else if (to.meta.role && to.meta.role !== userRole) {
    next('/login')
  } else if (to.path === '/login' && isLoggedIn) {
    next(userRole === 'teacher' ? '/teacher/exams' : '/student/exams')
  } else {
    next()
  }
})

export default router
