import axios from 'axios';
export const api=axios.create({baseURL:import.meta.env.VITE_API_BASE_URL||'http://localhost:8080/api/v1'});
api.interceptors.request.use(c=>{const auth=sessionStorage.getItem('presence-auth');if(auth)c.headers.Authorization=`Basic ${auth}`;return c;});
export const wsUrl=import.meta.env.VITE_WS_URL||'http://localhost:8080/ws';
