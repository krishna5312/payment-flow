import http from 'k6/http';
import {check} from 'k6';
import {uuidv4} from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';

// Load your existing payload.json once at startup
const payload = open('./payload.json');

export const options = {
    vus: 100,          // 100 concurrent virtual users (matches -c 30)
    duration: '60s',  // Run for 60 seconds (matches -z 30s)
};

export default function () {
    const params = {
        headers: {
            'Content-Type': 'application/json',
            'Idempotency-Key': `load-test-${uuidv4()}`, // Unique key per request
        },
    };

    const res = http.post('http://localhost:8080/payments', payload, params);

    check(res, {
        'status is 200 or 201': (r) => r.status === 200 || r.status === 201,
    });
}
