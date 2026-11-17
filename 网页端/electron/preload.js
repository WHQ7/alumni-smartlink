const { contextBridge, ipcRenderer } = require('electron')

// 暴露 Electron 环境标识
contextBridge.exposeInMainWorld('__IS_ELECTRON__', true)

// 暴露安全的 API 给渲染进程
contextBridge.exposeInMainWorld('electronAPI', {
  // 平台信息
  platform: process.platform,

  // 应用版本
  getVersion: () => ipcRenderer.invoke('get-version'),

  // 窗口控制
  minimize: () => ipcRenderer.send('window-minimize'),
  maximize: () => ipcRenderer.send('window-maximize'),
  close: () => ipcRenderer.send('window-close'),

  // 服务器地址配置
  getServerUrl: () => ipcRenderer.invoke('get-server-url'),
  setServerUrl: (url) => ipcRenderer.invoke('set-server-url', url)
})
