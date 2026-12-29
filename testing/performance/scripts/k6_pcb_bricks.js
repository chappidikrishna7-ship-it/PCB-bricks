// k6 Load Test Script for PCB Bricks (Local / Staging Only)
// Run with: k6 run testing/performance/scripts/k6_pcb_bricks.js
import http from 'k6/http';
import { check, sleep } from 'k6';

const API_BASE = __ENV.PCB_API_BASE_URL || 'http://localhost/Bricks/';
const WEB_BASE = __ENV.PCB_WEB_BASE_URL || 'http://localhost/PCBricksWeb/';

export const options = {
  stages: [
    { duration: '15s', target: 5 },
    { duration: '30s', target: 15 },
    { duration: '15s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<1500'],
    http_req_failed: ['rate<0.05'],
  },
};

export default function () {
  const webRes = http.get(WEB_BASE);
  check(webRes, { 'web 200': (r) => r.status === 200 });

  const prodRes = http.get(`${API_BASE}api/products/list.php`);
  check(prodRes, { 'products 200': (r) => r.status === 200 });

  const catRes = http.get(`${API_BASE}api/categories/list.php`);
  check(catRes, { 'categories 200': (r) => r.status === 200 });

  sleep(1);
}
