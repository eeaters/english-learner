const { test, expect } = require('@playwright/test');

test('public notebooks featured returns 200', async ({ request }) => {
  const response = await request.get('/api/notebooks/public/featured?limit=1');
  expect(response.status()).toBe(200);
  const body = await response.json();
  expect(body).toHaveProperty('code');
});
