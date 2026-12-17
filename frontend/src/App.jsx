// the Root of UI components and routings
// ProtectedRoute => used for allowing the authenticated user access only permitted routes based on the role
// Route path = "*" => wild card, redirects any unknown URL to login page
import React from 'react';
import { useAuth } from './context/AuthContext';
import { Routes, Route, Navigate, NavLink } from 'react-router-dom';
import LoginPage from './pages/LoginPage';
import ProtectedRoute from './guards/ProtectedRoute';
import UserManagement from './pages/admin/UserManagement';
import MyDevices from './pages/client/MyDevices';
import RegisterPage from './pages/RegisterPage';
import DeviceManagement from './pages/admin/DeviceManagement';
import MyDevicesConsumption from './pages/client/MyDevicesConsumption';
import ClientRealTime from './components/ClientRealTime';

function App() {
    const { isAuthenticated, isAdmin, isClient, token, user, logout } = useAuth();

    return (
        <div className={isAuthenticated ? "app-shell" : "public-shell"}>
            <header className="console-header">
                <div className="console-brand">
                    <span className="brand-mark" aria-hidden="true" />
                    Energy Management
                </div>
                {isAuthenticated && (
                    <>
                        <nav className="console-nav" aria-label="Main navigation">
                            {isAdmin ? (
                                <>
                                    <NavLink to="/admin/users">Users</NavLink>
                                    <NavLink to="/admin/devices">Devices</NavLink>
                                </>
                            ) : (
                                <>
                                    <NavLink to="/my-devices">My devices</NavLink>
                                    <NavLink to="/my-devices-consumption">Consumption</NavLink>
                                </>
                            )}
                        </nav>
                        <div className="console-account">
                            <span>{user?.username}</span>
                            <button type="button" onClick={logout}>Sign out</button>
                        </div>
                    </>
                )}
            </header>
            {isAuthenticated && <div className="console-masthead" aria-hidden="true" />}
            <div className={isAuthenticated ? "console-layout" : undefined}>
                <div className="route-content">
                    <Routes>
                        {/* public route for login*/}
                        <Route
                            path='/login'
                            element={
                                // if already logged in => redirect to the respective home page, or else to the LoginPage
                                isAuthenticated ? (
                                    <Navigate to={isAdmin ? "/admin/users" : "/my-devices"} replace />
                                ) : <LoginPage />
                            }
                        />

                        {/* public route for registration (for CLIENT)*/}
                        <Route
                            path='/register'
                            element={<RegisterPage />}
                        />

                        {/* restricted route for ADMIN only*/}
                        <Route
                            path='/admin/users'
                            element={
                                <ProtectedRoute allowedRoles={['ADMIN']}>
                                    <UserManagement />
                                </ProtectedRoute>
                            }
                        />

                        {/* restricted route for ADMIN only*/}
                        <Route
                            path='/admin/devices'
                            element={
                                <ProtectedRoute allowedRoles={['ADMIN']}>
                                    <DeviceManagement />
                                </ProtectedRoute>
                            }
                        />

                        {/* restricted route for CLIENT, and ADMIN can view it if necessary*/}
                        <Route
                            path='/my-devices'
                            element={
                                <ProtectedRoute allowedRoles={['CLIENT', 'ADMIN']}>
                                    <MyDevices />
                                </ProtectedRoute>
                            }
                        />

                        {/* restricted route for CLIENT user to view its devices consumption */}
                        <Route
                            path='/my-devices-consumption'
                            element={
                                <ProtectedRoute allowedRoles={['CLIENT']}>
                                    <MyDevicesConsumption />
                                </ProtectedRoute>
                            }
                        />

                        {/* default root path*/}
                        <Route
                            path='/'
                            element={<Navigate to={"/login"} replace />}
                        />

                        {/* catch all => redirect to /login*/}
                        <Route
                            path='*'
                            element={<Navigate to={"/login"} replace />}
                        />

                    </Routes>
                </div>
                {isAuthenticated && (isClient || isAdmin) && (
                    <aside className="console-rail" aria-label="Alerts and support">
                        <ClientRealTime key={token} />
                    </aside>
                )}
            </div>
        </div>
    );
}

export default App;
