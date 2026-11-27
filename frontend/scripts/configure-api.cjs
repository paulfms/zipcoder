const { writeFileSync } = require('node:fs');
const { resolve } = require('node:path');

const api = process.env.API_BASE_URL || '/api';
if (api !== '/api') {
  const url = new URL(api);
  if (url.protocol !== 'https:' || url.username || url.password || url.search || url.hash || !url.pathname.replace(/\/$/, '').endsWith('/api')) {
    throw new Error('API_BASE_URL deve ser uma URL HTTPS pública terminada em /api, sem credenciais ou parâmetros.');
  }
}
writeFileSync(resolve(__dirname, '../src/api-config.generated.ts'), `export const API_BASE_URL = ${JSON.stringify(api.replace(/\/$/, ''))};\n`);
