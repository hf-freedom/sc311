<template>
  <div>
    <h2 style="margin-bottom: 20px;">整改管理</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-label">门店总数</div>
            <div class="stat-value">{{ storeStats.total }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-label">平均评分</div>
            <div class="stat-value" :style="{ color: getScoreColor(storeStats.avgScore) }">{{ storeStats.avgScore.toFixed(1) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-label">待整改</div>
            <div class="stat-value" style="color: #E6A23C;">{{ getCountByStatus('PENDING') }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-label">待复核</div>
            <div class="stat-value" style="color: #409EFF;">{{ getCountByStatus('SUBMITTED') }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-bottom: 20px;">
      <div style="display: flex; align-items: center; justify-content: space-between;">
        <div style="display: flex; align-items: center; gap: 20px;">
          <span><strong>严重程度与截止时间规则：</strong></span>
          <el-tag type="success">低：24小时 (-1分)</el-tag>
          <el-tag type="warning">中：72小时 (-3分)</el-tag>
          <el-tag type="danger">高：168小时 (-5分)</el-tag>
          <el-tag type="danger">严重：168小时 (-10分) + 升级</el-tag>
        </div>
        <el-button size="small" type="primary" @click="showRuleDialog">查看详情</el-button>
      </div>
    </el-card>

    <el-card style="margin-bottom: 20px;">
      <div style="display: flex; align-items: center; gap: 40px;">
        <div style="display: flex; align-items: center; gap: 10px;">
          <span><strong>状态流转：</strong></span>
          <div class="status-flow">
            <el-tag type="warning" size="small">待整改</el-tag>
            <span class="arrow">→</span>
            <el-tag type="primary" size="small">提交整改</el-tag>
            <span class="arrow">→</span>
            <el-tag type="success" size="small">待复核</el-tag>
            <span class="arrow">→</span>
            <el-tag type="success" size="small">复核通过</el-tag>
          </div>
        </div>
        <div v-if="statusFlowMessage" class="flow-message">
          <i class="el-icon-info"></i>
          {{ statusFlowMessage }}
        </div>
      </div>
    </el-card>
    
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <el-tab-pane label="全部" name="all"></el-tab-pane>
      <el-tab-pane label="待整改" name="pending"></el-tab-pane>
      <el-tab-pane label="待复核" name="submitted"></el-tab-pane>
      <el-tab-pane label="已完成" name="done"></el-tab-pane>
    </el-tabs>
    
    <el-card style="margin-top: 20px;">
      <el-table :data="filteredRectifications" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="storeName" label="门店名称"></el-table-column>
        <el-table-column prop="supervisorName" label="督导"></el-table-column>
        <el-table-column prop="problemDesc" label="问题描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="severity" label="严重程度" width="100">
          <template slot-scope="scope">
            <el-tag :type="getSeverityType(scope.row.severity)">
              {{ getSeverityText(scope.row.severity) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态流转" width="200">
          <template slot-scope="scope">
            <div class="status-timeline">
              <div class="timeline-step" :class="{ active: scope.row.status !== 'PENDING' }">
                <div class="step-dot"></div>
                <div class="step-label">待整改</div>
              </div>
              <div class="timeline-line" :class="{ active: scope.row.status !== 'PENDING' }"></div>
              <div class="timeline-step" :class="{ active: ['SUBMITTED', 'REVIEW_PASSED', 'REVIEW_FAILED', 'OVERDUE'].includes(scope.row.status) }">
                <div class="step-dot"></div>
                <div class="step-label">已提交</div>
              </div>
              <div class="timeline-line" :class="{ active: ['REVIEW_PASSED', 'REVIEW_FAILED'].includes(scope.row.status) }"></div>
              <div class="timeline-step" :class="{ active: ['REVIEW_PASSED', 'REVIEW_FAILED'].includes(scope.row.status) }">
                <div class="step-dot" :class="{ success: scope.row.status === 'REVIEW_PASSED', danger: scope.row.status === 'REVIEW_FAILED' }"></div>
                <div class="step-label">已复核</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="截止时间" width="170">
          <template slot-scope="scope">
            <div :style="{ color: getDeadlineColor(scope.row) }">
              {{ formatDateTime(scope.row.deadline) }}
              <div v-if="scope.row.status === 'PENDING'" style="font-size: 12px;">
                {{ getRemainingTime(scope.row) }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分扣除" width="100">
          <template slot-scope="scope">
            <el-tag type="danger" size="small" v-if="getScoreDeduction(scope.row.severity) > 0">
              -{{ getScoreDeduction(scope.row.severity) }}分
            </el-tag>
            <span v-else style="color: #999;">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="当前状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="重试次数" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.retryCount > 0" type="danger" size="small">{{ scope.row.retryCount }} 次</el-tag>
            <span v-else style="color: #999;">0</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template slot-scope="scope">
            <el-button size="small" type="info" @click="viewDetail(scope.row)">
              详情
            </el-button>
            <el-button v-if="scope.row.status === 'PENDING'" size="small" type="primary" @click="submitRectification(scope.row)">
              提交整改
            </el-button>
            <el-button v-if="scope.row.status === 'SUBMITTED'" size="small" type="success" @click="reviewRectification(scope.row, true)">
              通过
            </el-button>
            <el-button v-if="scope.row.status === 'SUBMITTED'" size="small" type="danger" @click="reviewRectification(scope.row, false)">
              驳回
            </el-button>
            <el-tag v-if="scope.row.escalated" type="danger" size="small">已升级</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="整改规则说明" :visible.sync="ruleDialogVisible" width="600px">
      <el-table :data="ruleList" border>
        <el-table-column prop="severity" label="严重程度" width="120">
          <template slot-scope="scope">
            <el-tag :type="scope.row.type">{{ scope.row.severity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间"></el-table-column>
        <el-table-column prop="scoreDeduction" label="复核失败扣分"></el-table-column>
        <el-table-column prop="escalation" label="是否升级"></el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="ruleDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <el-dialog title="整改详情" :visible.sync="detailDialogVisible" width="600px">
      <div v-if="currentRectification">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ currentRectification.id }}</el-descriptions-item>
          <el-descriptions-item label="门店名称">{{ currentRectification.storeName }}</el-descriptions-item>
          <el-descriptions-item label="督导">{{ currentRectification.supervisorName }}</el-descriptions-item>
          <el-descriptions-item label="严重程度">
            <el-tag :type="getSeverityType(currentRectification.severity)">
              {{ getSeverityText(currentRectification.severity) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(currentRectification.status)">
              {{ getStatusText(currentRectification.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="截止时间">
            <span :style="{ color: getDeadlineColor(currentRectification) }">
              {{ formatDateTime(currentRectification.deadline) }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="评分扣除">
            <el-tag type="danger" size="small" v-if="getScoreDeduction(currentRectification.severity) > 0">
              -{{ getScoreDeduction(currentRectification.severity) }}分
            </el-tag>
            <span v-else style="color: #999;">无</span>
          </el-descriptions-item>
          <el-descriptions-item label="是否升级">
            <el-tag v-if="currentRectification.escalated" type="danger">已升级</el-tag>
            <span v-else style="color: #999;">否</span>
          </el-descriptions-item>
          <el-descriptions-item label="重试次数">
            <el-tag v-if="currentRectification.retryCount > 0" type="danger">{{ currentRectification.retryCount }} 次</el-tag>
            <span v-else style="color: #999;">0</span>
          </el-descriptions-item>
          <el-descriptions-item label="问题描述" :span="2">
            {{ currentRectification.problemDesc }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间" :span="2" v-if="currentRectification.submitTime">
            {{ formatDateTime(currentRectification.submitTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="整改说明" :span="2" v-if="currentRectification.rectificationDesc">
            {{ currentRectification.rectificationDesc }}
          </el-descriptions-item>
          <el-descriptions-item label="复核时间" :span="2" v-if="currentRectification.reviewTime">
            {{ formatDateTime(currentRectification.reviewTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="复核意见" :span="2" v-if="currentRectification.reviewRemark">
            {{ currentRectification.reviewRemark }}
          </el-descriptions-item>
        </el-descriptions>

        <div style="margin-top: 20px;">
          <h4>状态流转记录</h4>
          <el-steps :active="getCurrentStep(currentRectification.status)" finish-status="success" size="small">
            <el-step title="创建整改" :description="formatDateTime(currentRectification.createTime)"></el-step>
            <el-step title="提交整改" :description="currentRectification.submitTime ? formatDateTime(currentRectification.submitTime) : '未提交'"></el-step>
            <el-step title="复核完成" :description="currentRectification.reviewTime ? formatDateTime(currentRectification.reviewTime) : '未复核'"></el-step>
          </el-steps>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <el-dialog title="提交整改" :visible.sync="submitDialogVisible" width="550px">
      <div v-if="currentRectification" style="margin-bottom: 20px;">
        <el-alert :title="'严重程度：' + getSeverityText(currentRectification.severity) + '，需在 ' + formatDateTime(currentRectification.deadline) + ' 前完成'" 
          :type="getSeverityType(currentRectification.severity)" show-icon>
        </el-alert>
      </div>
      <div v-if="currentRectification && currentRectification.retryCount > 0" style="margin-bottom: 20px;">
        <el-alert title="这是第 {{ currentRectification.retryCount }} 次提交整改，请确保问题已完全解决" type="warning" show-icon></el-alert>
      </div>
      <el-form :model="submitForm" label-width="100px">
        <el-form-item label="整改说明">
          <el-input type="textarea" v-model="submitForm.desc" placeholder="请详细描述整改措施和结果"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSubmit">提交整改</el-button>
      </div>
    </el-dialog>

    <el-dialog title="复核整改" :visible.sync="reviewDialogVisible" width="600px">
      <div v-if="currentRectification" style="margin-bottom: 20px;">
        <el-alert 
          :title="(reviewPassed ? '复核通过' : '复核驳回') + '，严重程度：' + getSeverityText(currentRectification.severity) + 
                  (reviewPassed ? '' : '，将扣除门店 ' + getScoreDeduction(currentRectification.severity) + ' 分并重新开放整改')" 
          :type="reviewPassed ? 'success' : 'warning'" show-icon>
        </el-alert>
      </div>
      <div v-if="currentRectification && !reviewPassed" style="margin-bottom: 20px;">
        <el-card class="result-preview-card">
          <div slot="header"><strong>复核驳回后果预览</strong></div>
          <div class="result-preview">
            <div class="result-item">
              <span class="result-label">门店评分扣除：</span>
              <el-tag type="danger" size="medium">-{{ getScoreDeduction(currentRectification.severity) }} 分</el-tag>
            </div>
            <div class="result-item">
              <span class="result-label">整改状态：</span>
              <el-tag type="warning" size="medium">重新开放（待整改）</el-tag>
            </div>
            <div class="result-item">
              <span class="result-label">新截止时间：</span>
              <span style="color: #E6A23C; font-weight: bold;">24小时内</span>
            </div>
            <div class="result-item">
              <span class="result-label">重试次数：</span>
              <el-tag type="danger" size="medium">+1 次</el-tag>
            </div>
          </div>
        </el-card>
      </div>
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="复核意见" required>
          <el-input type="textarea" v-model="reviewForm.remark" :placeholder="reviewPassed ? '请输入复核通过意见' : '请详细输入驳回原因，帮助门店了解问题所在'"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button :type="reviewPassed ? 'success' : 'danger'" @click="confirmReview">
          {{ reviewPassed ? '确认通过' : '确认驳回' }}
        </el-button>
      </div>
    </el-dialog>

    <el-dialog title="复核结果" :visible.sync="resultDialogVisible" width="500px">
      <div v-if="reviewResult" style="text-align: center;">
        <el-result :icon="reviewResult.passed ? 'success' : 'warning'" :title="reviewResult.title" :sub-title="reviewResult.subtitle">
          <template slot="extra">
            <div class="result-detail">
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="门店名称">{{ reviewResult.storeName }}</el-descriptions-item>
                <el-descriptions-item label="严重程度">
                  <el-tag :type="getSeverityType(reviewResult.severity)">{{ getSeverityText(reviewResult.severity) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="扣除评分" v-if="!reviewResult.passed">
                  <el-tag type="danger">-{{ reviewResult.scoreDeducted }} 分</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="当前状态">
                  <el-tag :type="getStatusType(reviewResult.status)">{{ getStatusText(reviewResult.status) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="新截止时间" v-if="!reviewResult.passed">
                  {{ formatDateTime(reviewResult.newDeadline) }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
        </el-result>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="resultDialogVisible = false">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'RectificationList',
  data() {
    return {
      activeTab: 'all',
      rectifications: [],
      stores: [],
      storeStats: { total: 0, avgScore: 0 },
      ruleDialogVisible: false,
      detailDialogVisible: false,
      submitDialogVisible: false,
      reviewDialogVisible: false,
      resultDialogVisible: false,
      currentRectification: null,
      reviewPassed: true,
      submitForm: { desc: '' },
      reviewForm: { remark: '' },
      statusFlowMessage: '',
      reviewResult: null,
      ruleList: [
        { severity: '低', type: 'success', deadline: '24小时', scoreDeduction: '1分', escalation: '否' },
        { severity: '中', type: 'warning', deadline: '72小时', scoreDeduction: '3分', escalation: '否' },
        { severity: '高', type: 'danger', deadline: '168小时(7天)', scoreDeduction: '5分', escalation: '否' },
        { severity: '严重', type: 'danger', deadline: '168小时(7天)', scoreDeduction: '10分', escalation: '是，自动升级区域经理' }
      ],
      severityRules: {
        'LOW': { deadline: 24, score: 1 },
        'MEDIUM': { deadline: 72, score: 3 },
        'HIGH': { deadline: 168, score: 5 },
        'CRITICAL': { deadline: 168, score: 10 }
      }
    }
  },
  computed: {
    filteredRectifications() {
      if (this.activeTab === 'all') return this.rectifications
      if (this.activeTab === 'pending') return this.rectifications.filter(r => r.status === 'PENDING')
      if (this.activeTab === 'submitted') return this.rectifications.filter(r => r.status === 'SUBMITTED')
      if (this.activeTab === 'done') return this.rectifications.filter(r => r.status === 'REVIEW_PASSED')
      return this.rectifications
    }
  },
  mounted() {
    this.loadRectifications()
    this.loadStores()
  },
  methods: {
    handleTabClick(tab) {
      const messages = {
        'all': '显示所有整改项',
        'pending': '待整改：门店需要提交整改方案',
        'submitted': '待复核：门店已提交，等待督导复核',
        'done': '已完成：复核通过的整改项'
      }
      this.statusFlowMessage = messages[tab.name] || ''
    },
    loadRectifications() {
      this.$axios.get('/api/rectification/list').then(res => {
        if (res.data.code === 200) {
          this.rectifications = res.data.data
        }
      })
    },
    loadStores() {
      this.$axios.get('/api/store/list').then(res => {
        if (res.data.code === 200) {
          this.stores = res.data.data
          this.calculateStoreStats()
        }
      })
    },
    calculateStoreStats() {
      const total = this.stores.length
      const avgScore = total > 0 ? this.stores.reduce((sum, s) => sum + s.score, 0) / total : 0
      this.storeStats = { total, avgScore }
    },
    getCountByStatus(status) {
      return this.rectifications.filter(r => r.status === status).length
    },
    getScoreColor(score) {
      if (score >= 90) return '#67C23A'
      if (score >= 70) return '#E6A23C'
      return '#F56C6C'
    },
    showRuleDialog() {
      this.ruleDialogVisible = true
    },
    viewDetail(rectification) {
      this.currentRectification = rectification
      this.detailDialogVisible = true
    },
    submitRectification(rectification) {
      this.currentRectification = rectification
      this.submitForm = { desc: '' }
      this.submitDialogVisible = true
    },
    confirmSubmit() {
      if (!this.submitForm.desc || this.submitForm.desc.trim() === '') {
        this.$message.warning('请填写整改说明')
        return
      }
      this.$axios.post(`/api/rectification/submit/${this.currentRectification.id}`, this.submitForm).then(res => {
        if (res.data.code === 200) {
          this.$message({
            message: '整改提交成功，已进入待复核状态',
            type: 'success',
            duration: 3000
          })
          this.submitDialogVisible = false
          this.loadRectifications()
          this.statusFlowMessage = `门店「${this.currentRectification.storeName}」已提交整改，等待督导复核`
        }
      })
    },
    reviewRectification(rectification, passed) {
      this.currentRectification = rectification
      this.reviewPassed = passed
      this.reviewForm = { remark: '' }
      this.reviewDialogVisible = true
    },
    confirmReview() {
      if (!this.reviewForm.remark || this.reviewForm.remark.trim() === '') {
        this.$message.warning('请填写复核意见')
        return
      }
      const data = {
        passed: this.reviewPassed,
        remark: this.reviewForm.remark
      }
      this.$axios.post(`/api/rectification/review/${this.currentRectification.id}`, data).then(res => {
        if (res.data.code === 200) {
          const updatedRect = res.data.data
          const scoreDeducted = this.getScoreDeduction(this.currentRectification.severity)
          
          if (this.reviewPassed) {
            this.reviewResult = {
              passed: true,
              title: '复核通过',
              subtitle: '整改已完成，无需进一步操作',
              storeName: this.currentRectification.storeName,
              severity: this.currentRectification.severity,
              status: 'REVIEW_PASSED'
            }
            this.statusFlowMessage = `门店「${this.currentRectification.storeName}」的整改已复核通过`
          } else {
            this.reviewResult = {
              passed: false,
              title: '复核驳回',
              subtitle: `已扣除门店 ${scoreDeducted} 分，整改已重新开放`,
              storeName: this.currentRectification.storeName,
              severity: this.currentRectification.severity,
              scoreDeducted: scoreDeducted,
              status: 'PENDING',
              newDeadline: updatedRect.deadline
            }
            this.statusFlowMessage = `门店「${this.currentRectification.storeName}」的整改被驳回，已扣 ${scoreDeducted} 分，需重新整改`
          }
          
          this.reviewDialogVisible = false
          this.resultDialogVisible = true
          this.loadRectifications()
          this.loadStores()
        }
      })
    },
    getSeverityType(severity) {
      const map = { 'LOW': 'success', 'MEDIUM': 'warning', 'HIGH': 'danger', 'CRITICAL': 'danger' }
      return map[severity] || 'info'
    },
    getSeverityText(severity) {
      const map = { 'LOW': '低', 'MEDIUM': '中', 'HIGH': '高', 'CRITICAL': '严重' }
      return map[severity] || severity
    },
    getStatusType(status) {
      const map = {
        'PENDING': 'warning',
        'SUBMITTED': 'primary',
        'REVIEW_PASSED': 'success',
        'REVIEW_FAILED': 'danger',
        'OVERDUE': 'danger'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'PENDING': '待整改',
        'SUBMITTED': '待复核',
        'REVIEW_PASSED': '已通过',
        'REVIEW_FAILED': '未通过',
        'OVERDUE': '已逾期'
      }
      return map[status] || status
    },
    getScoreDeduction(severity) {
      const rule = this.severityRules[severity]
      return rule ? rule.score : 0
    },
    formatDateTime(datetime) {
      if (!datetime) return '-'
      const d = new Date(datetime)
      const pad = n => n.toString().padStart(2, '0')
      return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
    },
    getDeadlineColor(rectification) {
      if (rectification.status === 'REVIEW_PASSED') return '#67C23A'
      if (rectification.status === 'OVERDUE') return '#F56C6C'
      
      const now = new Date().getTime()
      const deadline = new Date(rectification.deadline).getTime()
      const hoursLeft = (deadline - now) / (1000 * 60 * 60)
      
      if (hoursLeft <= 0) return '#F56C6C'
      if (hoursLeft <= 24) return '#E6A23C'
      return '#303133'
    },
    getRemainingTime(rectification) {
      const now = new Date().getTime()
      const deadline = new Date(rectification.deadline).getTime()
      const diff = deadline - now
      
      if (diff <= 0) return '已逾期'
      
      const hours = Math.floor(diff / (1000 * 60 * 60))
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
      
      if (hours >= 24) {
        const days = Math.floor(hours / 24)
        const remainingHours = hours % 24
        return `剩余 ${days}天${remainingHours > 0 ? remainingHours + '小时' : ''}`
      }
      return `剩余 ${hours}小时${minutes}分钟`
    },
    getCurrentStep(status) {
      if (status === 'PENDING' || status === 'OVERDUE') return 0
      if (status === 'SUBMITTED') return 1
      return 2
    }
  }
}
</script>

<style scoped>
.status-flow {
  display: flex;
  align-items: center;
  gap: 8px;
}
.status-flow .arrow {
  color: #909399;
  font-weight: bold;
}
.flow-message {
  color: #409EFF;
  font-size: 14px;
  padding: 8px 12px;
  background: #ecf5ff;
  border-radius: 4px;
}
.status-timeline {
  display: flex;
  align-items: center;
  gap: 4px;
}
.timeline-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 50px;
}
.step-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #c0c4cc;
  margin-bottom: 4px;
}
.timeline-step.active .step-dot {
  background: #409EFF;
}
.step-dot.success {
  background: #67C23A !important;
}
.step-dot.danger {
  background: #F56C6C !important;
}
.step-label {
  font-size: 11px;
  color: #909399;
  white-space: nowrap;
}
.timeline-step.active .step-label {
  color: #303133;
  font-weight: bold;
}
.timeline-line {
  flex: 1;
  height: 2px;
  background: #c0c4cc;
  min-width: 20px;
  margin: 0 2px 16px 2px;
}
.timeline-line.active {
  background: #409EFF;
}
.result-preview-card {
  background: #fdf6ec;
  border: 1px solid #e6a23c;
}
.result-preview {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.result-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px dashed #e6a23c;
}
.result-item:last-child {
  border-bottom: none;
}
.result-label {
  font-weight: 500;
  color: #606266;
}
.result-detail {
  margin-top: 20px;
  text-align: left;
}
.stat-card {
  text-align: center;
}
.stat-content {
  padding: 10px 0;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}
</style>
