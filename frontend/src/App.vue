<template>
  <div id="app">
    <div class="route-progress" aria-hidden="true"></div>
    <router-view v-slot="{ Component }">
      <transition name="page-fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'

onMounted(() => {
  // 添加页面加载动画
  document.body.classList.add('page-loaded')
})
</script>

<style lang="scss">
body {
  opacity: 0;
  transition: opacity 0.5s ease;

  &.page-loaded {
    opacity: 1;
  }
}

#app {
  min-height: 100%;
}

.route-progress {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
  transform: scaleX(0);
  transform-origin: left;
  background: linear-gradient(90deg, #6366f1, #8b5cf6, #22d3ee);
  z-index: 9999;
  pointer-events: none;
  transition: transform 0.35s ease;
}

body.route-loading .route-progress {
  transform: scaleX(1);
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.22s ease, transform 0.22s ease;
}

.page-fade-enter-from,
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(6px);
}

@media (prefers-reduced-motion: reduce) {
  .page-fade-enter-active,
  .page-fade-leave-active,
  .route-progress {
    transition: none;
  }
}
</style>
