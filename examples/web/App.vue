<script setup lang="ts">
import { ref } from "vue";
const count = ref(0);
</script>

<template>
  <button class="primary" @click="count++">Clicked {{ count }} times</button>
</template>

<style scoped>
.primary { color: #9ad5f5; }
</style>
