const { test, expect } = require('@playwright/test');

const DEMO_USER = {
  username: 'demo_user',
  password: 'demo1234',
};

const login = async (request) => {
  const response = await request.post('/api/auth/login', {
    data: DEMO_USER,
  });
  expect(response.status()).toBe(200);
  const body = await response.json();
  expect(body.data).toBeTruthy();
  return body.data.accessToken;
};

test('login returns tokens', async ({ request }) => {
  const response = await request.post('/api/auth/login', {
    data: DEMO_USER,
  });
  expect(response.status()).toBe(200);
  const body = await response.json();
  expect(body.data).toHaveProperty('accessToken');
  expect(body.data).toHaveProperty('refreshToken');
});

test('public notebooks include seeded public notebook', async ({ request }) => {
  const response = await request.get('/api/notebooks/public', {
    params: { page: 1, size: 6, sort: 'hot' },
  });
  expect(response.status()).toBe(200);
  const body = await response.json();
  const titles = body.data.items.map((item) => item.title);
  expect(titles).toContain('City Walks: Stories and Dialogues');
});

test('my notebooks include the seeded private notebook', async ({ request }) => {
  const token = await login(request);
  const response = await request.get('/api/notebooks', {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });
  expect(response.status()).toBe(200);
  const body = await response.json();
  const titles = body.data.items.map((item) => item.title);
  expect(titles).toContain('Private Journal: Morning Routine');
});

test('chapters are available for seeded notebooks', async ({ request }) => {
  const token = await login(request);
  const response = await request.get('/api/notebooks', {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });
  expect(response.status()).toBe(200);
  const body = await response.json();
  const notebook = body.data.items.find((item) => item.title === 'Private Journal: Morning Routine');
  expect(notebook).toBeTruthy();
  const chaptersResponse = await request.get(`/api/notebooks/${notebook.id}/chapters`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });
  expect(chaptersResponse.status()).toBe(200);
  const chaptersBody = await chaptersResponse.json();
  expect(chaptersBody.data.length).toBeGreaterThan(0);
});
