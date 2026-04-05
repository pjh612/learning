import http from 'k6/http';
import { check } from 'k6';

const rate = Number(__ENV.RATE || 300);
const duration = __ENV.DURATION || '20s';
const baseUrl = __ENV.BASE_URL || 'http://127.0.0.1:8081';

export const options = {
  scenarios: {
    random_problem_constant: {
      executor: 'constant-arrival-rate',
      rate,
      timeUnit: '1s',
      duration,
      preAllocatedVUs: 100,
      maxVUs: 800,
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<1000'],
  },
};

export default function () {
  const payload = JSON.stringify({
    chapter_id: 1,
    user_id: 1,
  });

  const response = http.post(`${baseUrl}/api/problems/random`, payload, {
    headers: {
      'Content-Type': 'application/json',
    },
  });

  check(response, {
    'status is 200': (r) => r.status === 200,
  });
}
