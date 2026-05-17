<template>
  <div>
    <h2 style="margin-bottom: 20px;">门店管理</h2>
    
    <el-card>
      <el-table :data="stores" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="门店名称"></el-table-column>
        <el-table-column prop="area" label="区域"></el-table-column>
        <el-table-column prop="address" label="地址" show-overflow-tooltip></el-table-column>
        <el-table-column prop="manager" label="负责人"></el-table-column>
        <el-table-column prop="phone" label="联系电话"></el-table-column>
        <el-table-column prop="score" label="评分" width="100">
          <template slot-scope="scope">
            <el-tag :type="getScoreType(scope.row.score)">{{ scope.row.score }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectionFrequency" label="巡店频率(天)" width="120"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'StoreList',
  data() {
    return {
      stores: []
    }
  },
  mounted() {
    this.loadStores()
  },
  methods: {
    loadStores() {
      this.$axios.get('/api/store/list').then(res => {
        if (res.data.code === 200) {
          this.stores = res.data.data
        }
      })
    },
    getScoreType(score) {
      if (score >= 90) return 'success'
      if (score >= 70) return 'warning'
      return 'danger'
    }
  }
}
</script>
