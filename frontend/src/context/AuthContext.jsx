// authentication context used for the JWT and the user information
// global component which provides the context for each component that wants it

import React, { createContext, useContext, useState, useEffect, Children} from 'react';

// declare the the context object
const AuthContext = createContext(null);

// function for decoding the JWT payload
// JWT consists of 3 parts : header.payload.signature

function parseJwt(token){
    try{
        const base64URL = token.split('.')[1];
        const base64 = base64URL.replace(/-/g, '+').replace(/_/g, '/');
        const jsonPayload = decodeURIComponent(
            atob(base64)
            .split('')
            .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
            .join('')
        );

        return JSON.parse(jsonPayload);
    }catch(e){
        return null;
    }
}

// the AuthProvider wraps the app and supplies the authentication state
export const AuthProvider = ({children}) => {

    const [token, setToken] = useState(() => sessionStorage.getItem('token'));  // useState => when a state changes, REACT triggers
    const [user, setUser] = useState(() => {                                    // a render of that component
        const savedToken = sessionStorage.getItem('token');
        if(savedToken){
            // decode the token and extract the fields
            const decoded = parseJwt(savedToken);
            return decoded ? {username: decoded.sub, userId: decoded.userId, role:decoded.role} : null;
        }
        return null;
    });

    // login => stores token and decodes payload to extract userId and role
    const login = (jwtToken) => {

        sessionStorage.setItem('token', jwtToken);
        setToken(jwtToken);
        const decoded = parseJwt(jwtToken);
        if(decoded){
            const userData = {
                username: decoded.sub,
                userId: decoded.userId,
                role: decoded.role,
            };
            setUser(userData);
            return userData;
        }
        return null;
    };

    // logout => resets the session and clears the authentication fields
    const logout = () => {
        sessionStorage.removeItem('token');
        setUser(null);
        setToken(null);
    };

    // helpers for roles and auth check
    const isAuthenticated = !!token;
    const isAdmin = user?.role === 'ADMIN';
    const isClient = user?.role === 'CLIENT';

    return (
        <AuthContext.Provider value={{ token, user, isAuthenticated, isAdmin, isClient, login, logout}}>
            {children}
        </AuthContext.Provider>
    );

};

// hook for consuming the AuthContext easily
export const useAuth = () => {
    const context = useContext(AuthContext);
    if(!context){
        throw new Error('useAuth must be used withing an AuthProvider');
    }
    return context;
};
