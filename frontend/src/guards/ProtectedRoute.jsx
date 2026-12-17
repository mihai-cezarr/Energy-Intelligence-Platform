// a Protected Route is a component that checks the useAuth for authentication context
// to see who is authenticated and if it's allowed to access a specific route

import React from 'react';
import {Navigate} from 'react-router-dom';
import {useAuth} from '../context/AuthContext';

// ProtectedRoute fields:
// {ReactNode} children => The child component to render if allowed
// {Array<String>} allowedRoles => Optional list of roles allowed to view the route

const ProtectedRoute = ({children, allowedRoles}) => {

    const {isAuthenticated, user} = useAuth();

    // if user is not logged in => redirect to login page
    if(!isAuthenticated){
        return <Navigate to="/login" replace/>;
    }

    // if the route's allowedRoles list is specified and the 
    // authenticated user's role doesn't match with any => deny access
    if(allowedRoles && (!user || !allowedRoles.includes(user.role))){
        // if client wants to access ADMIN page => redirect to My Devices Page
        if(user?.role === 'CLIENT'){
            return <Navigate to="/my-devices" replace />;
        }

        // return others to login
        return <Navigate to="/login" replace />;
    }

    return children;    // return the entire component if the user is authenticated 
                        // and has the role to do so

};

export default ProtectedRoute;