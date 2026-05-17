import Vue from 'vue'
import Router from 'vue-router'
import Home from '../views/Home.vue'
import StoreList from '../views/StoreList.vue'
import PlanList from '../views/PlanList.vue'
import RectificationList from '../views/RectificationList.vue'

Vue.use(Router)

export default new Router({
  routes: [
    {
      path: '/',
      name: 'Home',
      component: Home
    },
    {
      path: '/store',
      name: 'StoreList',
      component: StoreList
    },
    {
      path: '/plan',
      name: 'PlanList',
      component: PlanList
    },
    {
      path: '/rectification',
      name: 'RectificationList',
      component: RectificationList
    }
  ]
})
