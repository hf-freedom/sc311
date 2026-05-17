<template>
  <div>
    <h2 style="margin-bottom: 20px;">系统概览</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">门店总数</div>
          <div class="stat-value">{{ storeCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">巡店计划</div>
          <div class="stat-value">{{ planCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" style="background: #E6A23C; color: white;">
          <div class="stat-title">待整改</div>
          <div class="stat-value">{{ pendingCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" style="background: #67C23A; color: white;">
          <div class="stat-title">待复核</div>
          <div class="stat-value">{{ unreviewedCount }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>门店列表</span>
          </div>
          <el-table :data="stores" border size="small">
            <el-table-column prop="name" label="门店名称"></el-table-column>
            <el-table-column prop="area" label="区域"></el-table-column>
            <el-table-column prop="score" label="评分"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>最新整改项</span>
          </div>
          <el-table :data="rectifications" border size="small">
            <el-table-column prop="storeName" label="门店名称"></el-table-column>
            <el-table-column prop="problemDesc" label="问题描述" show-overflow-tooltip></el-table-column>
            <el-table-column prop="status" label="状态">
              <template slot-scope="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'Home',
  data() {
    return {
      storeCount: 0,
      planCount: 0,
      pendingCount: 0,
      unreviewedCount: 0,
      stores: [],
      rectifications: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.$axios.get('/api/store/list').then(res => {
        if (res.data.code === 200) {
          this.stores = res.data.data
          this.storeCount = res.data.data.length
        }
      })
      this.$axios.get('/api/plan/list').then(res => {
        if (res.data.code === 200) {
          this.planCount = res.data.data.length
        }
      })
      this.$axios.get('/api/rectification/list').then(res => {
        if (res.data.code === 200) {
          this.rectifications = res.data.data.slice(0, 5)
          this.pendingCount = res.data.data.filter(r => r.status === 'PENDING').length
          this.unreviewedCount = res.data.data.filter(r => r.status === 'SUBMITTED').length
        }
      })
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
    }
  }
}
</script>

<style scoped>
.stat-card {
  text-align: center;
}
.stat-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
}
</style>
