const { app, BrowserWindow, desktopCapturer, globalShortcut, ipcMain, screen } = require('electron');
const path = require('path');

let mainWindow;
let overlayWindow;

function createWindows() {
  const primaryDisplay = screen.getPrimaryDisplay();
  const { width, height } = primaryDisplay.workAreaSize;

  mainWindow = new BrowserWindow({
    width: 1120,
    height: 760,
    title: 'VeloDrop',
    backgroundColor: '#090d16',
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'),
      contextIsolation: true,
      nodeIntegration: false
    }
  });

  mainWindow.loadFile('index.html');

  overlayWindow = new BrowserWindow({
    width,
    height,
    x: 0,
    y: 0,
    transparent: true,
    frame: false,
    alwaysOnTop: true,
    skipTaskbar: true,
    focusable: false,
    webPreferences: { contextIsolation: true }
  });
  overlayWindow.setIgnoreMouseEvents(true);
  overlayWindow.loadURL('data:text/html;charset=utf-8,<html><body style="margin:0;overflow:hidden;background:transparent;"></body></html>');

  globalShortcut.register('CommandOrControl+Shift+X', () => {
    if (mainWindow) mainWindow.webContents.send('velodrop:emergency-stop');
  });
}

ipcMain.handle('velodrop:get-screen-sources', async () => {
  const sources = await desktopCapturer.getSources({ types: ['screen', 'window'] });
  return sources.map(s => ({ id: s.id, name: s.name }));
});

app.whenReady().then(createWindows);
app.on('will-quit', () => globalShortcut.unregisterAll());
