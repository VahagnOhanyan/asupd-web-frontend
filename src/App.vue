<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
// Auth check is now handled in main.js before router initialization
// This ensures token is validated before any routing occurs
</script>

<style>
html,
body {
  height: 100%;
  margin: 0;
  padding: 0;
  overflow-y: scroll; /* always show vertical scrollbar to avoid layout jump */
}

#app {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  height: 100%;
  margin: 0;
  padding: 0;
}

* {
  box-sizing: border-box;
}
</style>
