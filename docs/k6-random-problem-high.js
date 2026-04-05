import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    random_problem_high_ramp: {
      executor: 'ramping-arrival-rate',
      startRate: 200,
      timeUnit: '1s',
      preAllocatedVUs: 100,
      maxVUs: 800,
      stages: [
        { target: 200, duration: '10s' },
        { target: 400, duration: '10s' },
        { target: 600, duration: '10s' },
      ],
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<1000'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://127.0.0.1:8081';

export default function () {
  const payload = JSON.stringify({
    chapter_id: 1,
    user_id: 1,
  });

  const response = http.post(`${BASE_URL}/api/problems/random`, payload, {
    headers: {
      'Content-Type': 'application/json',
    },
  });

  check(response, {
    'status is 200': (r) => r.status === 200,
  });
}
