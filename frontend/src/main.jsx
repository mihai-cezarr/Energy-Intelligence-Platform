// the main java script entry point for the React frontend
import './index.css';
import React from "react";
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from "react-router-dom";   // router for the browser html
import { AuthProvider } from "./context/AuthContext";   // authentication context
import App from './App';

// createRoot => finds the div with id='root' in index.html and takes control of it
ReactDOM.createRoot(document.getElementById('root')).render(
    <React.StrictMode>
        {/* browserRouter => enables URL routing via History API*/}
        <BrowserRouter>
        {/* authProvider => gives all components access to login, logout, user and token*/}
            <AuthProvider>
                <App />
            </AuthProvider>
        </BrowserRouter>
    </React.StrictMode>
);

// React.StrictMode => highlights potential problems (deprecated APIs or unintended side-effects)