const express = require('express');
const { createProxyMiddleware } = require('http-proxy-middleware');
const session = require('express-session');
const path = require('path');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;
const API_URL = process.env.API_URL || 'http://localhost:8080';

// Session middleware
app.use(session({
  secret: process.env.SESSION_SECRET || 'smartparking-secret-2024',
  resave: false,
  saveUninitialized: false,
  cookie: { secure: false, maxAge: 24 * 60 * 60 * 1000 }
}));

// Serve static files
app.use(express.static(path.join(__dirname, 'public')));

// Proxy all /api requests to Spring Boot
app.use('/api', createProxyMiddleware({
  target: API_URL,
  changeOrigin: true,
  pathRewrite: { '^/api': '/api' },
  on: {
    error: (err, req, res) => {
      res.status(502).json({ error: 'Backend service unavailable. Start Spring Boot on port 8080.' });
    }
  }
}));

// Route all page requests to index (SPA-like)
app.get('/admin*', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'admin.html'));
});

app.get('*', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, () => {
  console.log(`\n🚗 Smart Parking UI running at http://localhost:${PORT}`);
  console.log(`📡 Proxying API calls to ${API_URL}\n`);
});
