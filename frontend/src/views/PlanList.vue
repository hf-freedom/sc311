<template>
  <div>
    <h2 style="margin-bottom: 20px;">巡店计划管理</h2>
    
    <el-button type="primary" @click="showCreateDialog" style="margin-bottom: 20px;">
      创建巡店计划
    </el-button>
    
    <el-card>
      <el-table :data="plans" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="planName" label="计划名称"></el-table-column>
        <el-table-column prop="supervisorName" label="督导"></el-table-column>
        <el-table-column prop="area" label="区域"></el-table-column>
        <el-table-column label="分配门店" width="200">
          <template slot-scope="scope">
            <div v-if="getAssignedStores(scope.row).length > 0">
              <el-tag size="small" type="info" style="margin-right: 3px; margin-bottom: 3px;"
                v-for="store in getAssignedStores(scope.row).slice(0, 2)" :key="store.id">
                {{ store.name }}
              </el-tag>
              <el-tag size="small" v-if="getAssignedStores(scope.row).length > 2">
                +{{ getAssignedStores(scope.row).length - 2 }}
              </el-tag>
            </div>
            <el-tag size="small" type="danger" v-else>未分配</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="门店数" width="80">
          <template slot-scope="scope">
            {{ getAssignedStores(scope.row).length }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 'CREATED' ? 'primary' : 'success'">
              {{ scope.row.status === 'CREATED' ? '已创建' : '已完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template slot-scope="scope">
            <el-button size="small" type="primary" @click="viewAssignment(scope.row)">
              查看分配
            </el-button>
            <el-button size="small" type="success" @click="createRectification(scope.row)">
              创建整改
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="创建巡店计划" :visible.sync="planDialogVisible" width="600px">
      <el-form :model="planForm" label-width="100px">
        <el-form-item label="计划名称">
          <el-input v-model="planForm.planName"></el-input>
        </el-form-item>
        <el-form-item label="督导">
          <el-select v-model="planForm.supervisorId" placeholder="请选择" style="width: 100%;"
            @change="onSupervisorChange">
            <el-option v-for="s in supervisors" :key="s.id" :label="s.name" :value="s.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="区域">
          <el-select v-model="planForm.area" placeholder="请选择" style="width: 100%;" @change="onAreaChange">
            <el-option v-for="area in areaList" :key="area" :label="area" :value="area"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分配门店">
          <el-select v-model="planForm.storeIds" multiple placeholder="请选择门店" style="width: 100%;">
            <el-option v-for="s in filteredStores" :key="s.id" :label="s.name" :value="s.id"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="planDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createPlan">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="分配详情" :visible.sync="detailDialogVisible" width="500px">
      <div v-if="currentPlan">
        <p><strong>计划名称：</strong>{{ currentPlan.planName }}</p>
        <p><strong>督导：</strong>{{ currentPlan.supervisorName }}</p>
        <p><strong>区域：</strong>{{ currentPlan.area }}</p>
        <p style="margin-top: 10px;"><strong>分配门店：</strong></p>
        <el-table :data="getAssignedStores(currentPlan)" border size="small" style="margin-top: 10px;">
          <el-table-column prop="name" label="门店名称"></el-table-column>
          <el-table-column prop="address" label="地址" show-overflow-tooltip></el-table-column>
          <el-table-column prop="manager" label="负责人"></el-table-column>
          <el-table-column prop="phone" label="联系电话"></el-table-column>
        </el-table>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <el-dialog title="创建整改项" :visible.sync="rectificationDialogVisible" width="500px">
      <el-form :model="rectificationForm" label-width="100px">
        <el-form-item label="门店">
          <el-select v-model="rectificationForm.storeId" placeholder="请选择" style="width: 100%;">
            <el-option v-for="s in currentPlanStores" :key="s.id" :label="s.name" :value="s.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="问题描述">
          <el-input type="textarea" v-model="rectificationForm.problemDesc"></el-input>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="rectificationForm.severity" placeholder="请选择" style="width: 100%;">
            <el-option label="低" value="LOW"></el-option>
            <el-option label="中" value="MEDIUM"></el-option>
            <el-option label="高" value="HIGH"></el-option>
            <el-option label="严重" value="CRITICAL"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rectificationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRectification">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'PlanList',
  data() {
    return {
      plans: [],
      supervisors: [],
      stores: [],
      planDialogVisible: false,
      detailDialogVisible: false,
      rectificationDialogVisible: false,
      currentPlan: null,
      areaList: [],
      planForm: {
        planName: '',
        supervisorId: null,
        area: '',
        storeIds: []
      },
      rectificationForm: {
        storeId: null,
        problemDesc: '',
        severity: 'LOW',
        supervisorId: null
      }
    }
  },
  computed: {
    filteredStores() {
      if (!this.planForm.area) return this.stores
      return this.stores.filter(s => s.area === this.planForm.area)
    },
    currentPlanStores() {
      if (!this.currentPlan) return this.stores
      return this.getAssignedStores(this.currentPlan)
    }
  },
  mounted() {
    this.loadPlans()
    this.loadSupervisors()
    this.loadStores()
  },
  methods: {
    loadPlans() {
      this.$axios.get('/api/plan/list').then(res => {
        if (res.data.code === 200) {
          this.plans = res.data.data
        }
      })
    },
    loadSupervisors() {
      this.$axios.get('/api/supervisor/list').then(res => {
        if (res.data.code === 200) {
          this.supervisors = res.data.data
        }
      })
    },
    loadStores() {
      this.$axios.get('/api/store/list').then(res => {
        if (res.data.code === 200) {
          this.stores = res.data.data
          this.areaList = [...new Set(res.data.data.map(s => s.area))]
        }
      })
    },
    getAssignedStores(plan) {
      if (!plan.storeIds || plan.storeIds.length === 0) return []
      return this.stores.filter(s => plan.storeIds.includes(s.id))
    },
    showCreateDialog() {
      this.planDialogVisible = true
    },
    onSupervisorChange(supervisorId) {
      const supervisor = this.supervisors.find(s => s.id === supervisorId)
      if (supervisor && supervisor.responsibleAreas && supervisor.responsibleAreas.length > 0) {
        this.planForm.area = supervisor.responsibleAreas[0]
        this.planForm.storeIds = []
      }
    },
    onAreaChange(area) {
      this.planForm.storeIds = []
    },
    createPlan() {
      this.$axios.post('/api/plan/create', this.planForm).then(res => {
        if (res.data.code === 200) {
          this.$message.success('创建成功，已分配 ' + this.planForm.storeIds.length + ' 家门店')
          this.planDialogVisible = false
          this.loadPlans()
          this.planForm = { planName: '', supervisorId: null, area: '', storeIds: [] }
        }
      })
    },
    viewAssignment(plan) {
      this.currentPlan = plan
      this.detailDialogVisible = true
    },
    createRectification(plan) {
      this.currentPlan = plan
      this.rectificationForm.supervisorId = plan.supervisorId
      this.rectificationDialogVisible = true
    },
    submitRectification() {
      this.$axios.post('/api/rectification/create', this.rectificationForm).then(res => {
        if (res.data.code === 200) {
          this.$message.success('整改项创建成功')
          this.rectificationDialogVisible = false
          this.rectificationForm = { storeId: null, problemDesc: '', severity: 'LOW', supervisorId: null }
        }
      })
    }
  }
}
</script>
