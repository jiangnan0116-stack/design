import { createRouter, createWebHistory } from 'vue-router';
import Students from '../views/Students.vue';
import Classes from '../views/Classes.vue';
import Majors from '../views/Majors.vue';
import Statistics from '../views/Statistics.vue';
import Courses from '../views/Courses.vue';
import Scores from '../views/Scores.vue';
import Admins from '../views/Admins.vue';
import Login from '../views/Login.vue';

const routes = [
  { 
    path: '/', 
    redirect: '/login' 
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  { 
    path: '/students', 
    name: 'Students', 
    component: Students 
  },
  { 
    path: '/classes', 
    name: 'Classes', 
    component: Classes 
  },
  { 
    path: '/majors', 
    name: 'Majors', 
    component: Majors 
  },
  { 
    path: '/statistics', 
    name: 'Statistics', 
    component: Statistics 
  },
  {
    path: '/courses',
    name: 'Courses',
    component: Courses
  },
  {
    path: '/scores',
    name: 'Scores',
    component: Scores
  },
  {
    path: '/admins',
    name: 'Admins',
    component: Admins
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const role = localStorage.getItem('role')
  if (!role && to.path !== '/login') {
    next('/login')
    return
  }
  if (role && to.path === '/login') {
    next('/students')
    return
  }
  if (to.path === '/admins' && role !== 'ADMIN') {
    next('/students')
    return
  }
  next()
})

export default router;
