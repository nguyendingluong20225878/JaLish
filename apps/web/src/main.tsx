import React from 'react';
import { createRoot } from 'react-dom/client';
import { App } from './App';
import { Workspace } from './Workspace';
import './styles.css';
import './theme-paper.css';

const workspaceRoutes = ['/account', '/verify', '/learn', '/vocabulary', '/cms'];
createRoot(document.getElementById('root')!).render(<React.StrictMode>{workspaceRoutes.includes(location.pathname) ? <Workspace /> : <App />}</React.StrictMode>);
if (import.meta.env.PROD && 'serviceWorker' in navigator) {
  window.addEventListener('load', () => navigator.serviceWorker.register('/service-worker.js'));
}
