// this is the API communication layer => Frontend(REACT) communicates 
// asynchronously with the BACKEND through REST APIs HTTP Requests

import axios from "axios";

// create an Axios instance with the URL of the Traefik reverse proxy
// route every request using this instance through http://localhost/api/...

const api = axios.create({
    baseURL: 'http://localhost',
    headers: {
        'Content-Type': 'application/json',
    },

});

// request interceptor => always executes before every outgoing request

api.interceptors.request.use(
    (config) => {
        // read the JWT from the current session storage
        const token = sessionStorage.getItem('token');

        // it it exists => we configure the authorization header
        if(token){
            config.headers['Authorization'] = `Bearer ${token}`;
        }

        return config;  // always return the modified config so the requests passes
    },
    (error) => {
        return Promise.reject(error);   // Promise = operation that will complete in the future
    }
);

// response interceptor => handles global error responses (jwt expired, etc..)
api.interceptors.response.use(
    (response) => response,
    (error) => {

        // if the backend returns 401 (Unauthorized) or 403 (Forbidden) =>
        // the JWT is invalid/expired/missing => we display a warning
        if(error.response && (error.response.status === 401 || error.response.status === 403)){
            console.warn('Session expired or unauthorized request !');
        }

        return Promise.reject(error);
    }

);

export default api; // export the component to be accessed from the others