<template>
    <div>
      <h2>{{ student?.id ? '编辑' : '新增' }}学生</h2>
      <form @submit.prevent="submit">
        <div>
          <label>姓名：</label>
          <input v-model="form.name" required />
        </div>
        <button type="submit">保存</button>
        <button type="button" @click="$emit('cancel')">取消</button>
      </form>
    </div>
  </template>
  
  <script setup>
  import { reactive, watch } from 'vue';
  import { createStudent } from '../api/student';
  
  const props = defineProps({
    student: Object
  });
  const emit = defineEmits(['saved', 'cancel']);
  
  const form = reactive({ name: '' });
  
  watch(() => props.student, val => {
    form.name = val?.name || '';
  }, { immediate: true });
  
  function submit() {
    createStudent(form).then(() => emit('saved'));
  }
  </script>
  