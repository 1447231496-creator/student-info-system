import http from './http';

export function login(data) {
  return http.post('/auth/login', data);
}

export function logout() {
  return http.post('/auth/logout', null, {
    skipAuthRedirect: true,
    skipErrorMessage: true
  });
}

export function me() {
  return http.get('/auth/me', {
    skipAuthRedirect: true,
    skipErrorMessage: true
  });
}
