const backendPort = process.env.BACKEND_PORT || '8083';
const backendHost = process.env.BACKEND_HOST || 'localhost';

module.exports = {
  '/api': {
    target: `http://${backendHost}:${backendPort}`,
    secure: false,
  },
};
