const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('velodropNative', {
  getScreenSources: () => ipcRenderer.invoke('velodrop:get-screen-sources'),
  onEmergencyStop: (cb) => ipcRenderer.on('velodrop:emergency-stop', cb)
});
