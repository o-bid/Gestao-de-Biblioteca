const fs = require('node:fs');
const path = require('node:path');

// Lê o .env da raiz do projeto (se existir) para descobrir a porta do backend.
// Variáveis de ambiente exportadas no terminal têm prioridade sobre o .env.
function readRootEnv() {
  const envPath = path.resolve(__dirname, '..', '.env');
  if (!fs.existsSync(envPath)) {
    return {};
  }

  const values = {};
  for (const line of fs.readFileSync(envPath, 'utf8').split(/\r?\n/)) {
    const match = line.match(/^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*)\s*$/);
    if (match && !line.trimStart().startsWith('#')) {
      values[match[1]] = match[2].replace(/^['"]|['"]$/g, '');
    }
  }
  return values;
}

const rootEnv = readRootEnv();
const backendPort = process.env.SERVER_PORT || rootEnv.SERVER_PORT || rootEnv.BACKEND_PORT || '8083';
const backendHost = process.env.BACKEND_HOST || rootEnv.BACKEND_HOST || 'localhost';

module.exports = {
  '/api': {
    target: `http://${backendHost}:${backendPort}`,
    secure: false,
  },
};
