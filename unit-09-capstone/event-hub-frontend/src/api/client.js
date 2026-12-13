/**
 * One axios instance for the whole app.
 *   request interceptor : adds "Authorization: Bearer <token>" when the user is logged in
 *   response interceptor: on 401 (token expired / invalid) logs the user out
 *   apiError()          : turns an axios error into a readable message from the Spring Boot error JSON
 * Author: sandeeprsuthar
 */
import axios from "axios";

const client = axios.create({ baseURL: "/api", timeout: 8000 });

let getToken = () => null;
let onUnauthorized = () => {};

export function connectStore(store, logoutAction) {
  getToken = () => store.getState().auth.token;
  onUnauthorized = () => store.dispatch(logoutAction());
}

client.interceptors.request.use(config => {
  const token = getToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

client.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401 && getToken() && !err.config.url.startsWith("/auth")) onUnauthorized();
    return Promise.reject(err);
  }
);

export function apiError(err) {
  const data = err.response?.data;
  if (data?.fieldErrors) return { message: data.message, fieldErrors: data.fieldErrors };
  return { message: data?.message || err.message || "Something went wrong", fieldErrors: {} };
}

export default client;
