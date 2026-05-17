<template>
  <div id="app">
    <el-container style="height: 100vh;">
      <el-header style="background: #409EFF; color: white; font-size: 20px; line-height: 60px; padding: 0 20px;">
        门店巡店整改系统
      </el-header>
      <el-container>
        <el-aside width="200px" style="background: #f5f5f5;">
          <el-menu router default-active="$route.path" style="border: none;">
            <el-menu-item index="/">
              <i class="el-icon-s-home"></i>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/store">
              <i class="el-icon-shop"></i>
              <span>门店管理</span>
            </el-menu-item>
            <el-menu-item index="/plan">
              <i class="el-icon-date"></i>
              <span>巡店计划</span>
            </el-menu-item>
            <el-menu-item index="/rectification">
              <i class="el-icon-document"></i>
              <span>整改管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main style="background: #fff; padding: 20px;">
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}
</style>
