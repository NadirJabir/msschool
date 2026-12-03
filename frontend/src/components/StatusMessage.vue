<script setup lang="ts">
defineProps<{ error?: string; success?: string }>()
</script>
<template>
  <p v-if="error" role="alert" class="status-error">{{ error }}</p>
  <p v-else-if="success" role="status" class="status-success">{{ success }}</p>
</template>
