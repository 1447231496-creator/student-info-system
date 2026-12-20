import Vue from 'vue';
import * as authApi from '@/api/auth';
import {
  clearStoredUser,
  readStoredUser,
  saveStoredUser
} from '@/utils/auth-storage';

/**
 * Lightweight reactive auth state. Only the public user profile is stored in
 * localStorage; the actual session cookie is HttpOnly and handled by the browser.
 */
export const authState = Vue.observable({
  user: readStoredUser(),
  checked: false
});

export function setUser(user) {
  authState.user = user;
  authState.checked = true;
  saveStoredUser(user);
}

export function clearUser() {
  authState.user = null;
  authState.checked = true;
  clearStoredUser();
}

export async function ensureAuth() {
  if (!authState.user) {
    return false;
  }
  if (authState.checked) {
    return true;
  }
  try {
    const user = await authApi.me();
    setUser(user);
    return true;
  } catch (error) {
    clearUser();
    return false;
  }
}

export async function login(credentials) {
  const user = await authApi.login(credentials);
  setUser(user);
  return user;
}

export async function logout() {
  try {
    await authApi.logout();
  } catch (error) {
    // The local UI state must still be cleared if the session already expired.
  }
  clearUser();
}
