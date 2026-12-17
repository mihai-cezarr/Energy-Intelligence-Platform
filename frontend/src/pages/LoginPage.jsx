// page with controlled components => validate inputs instantly
// user types => onChange event instantly calls the setter to update
// the field => setState renders again with the new value

import { useState } from 'react';
import { useNavigate , Link} from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../api/axiosConfig';

// declare the LoginPage
const LoginPage = () => {

    // controller components for username and password
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    // state for loading figure and error msg
    const [loading, setLoading] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');

    const {login} = useAuth();
    const navigate = useNavigate();

    // event handler for the login form that has been submitted
    const handleLoginSubmit = async (e) => {

        e.preventDefault(); // prevent page reloading when submitting the login
        setErrorMessage('');
        setLoading(true);

        try{
            // asynchronous HTTP Post to the auth-management via Axios through Traefik
            const response = await api.post('/api/auth/login', {
                username,   // the body to send
                password,
            });

            // extract the JWT from the response
            const {token} = response.data;

            // validate the token and save it to AuthContext and sessionStorage['token']
            const userData = login(token);

            // redirect the logged user based on its role
            if(userData && userData.role === 'ADMIN'){
                navigate('/admin/users');
            }else{  // CLIENT => redirect to my-devices page
                navigate('/my-devices');
            }
        }catch(error){
            console.error('Login error : ', error); // display the error in the console and set the errorMessage by the status code
            if(error.response && error.response.status === 401){
                setErrorMessage('Invalid username or password !');
            }else{
                setErrorMessage('Could not connect to the server. Please check if the services are running ...');
            }
        }finally{
            setLoading(false);
        }
    };

    // return the login html page with instant updates
    return (
        <main className="auth-container">
            <div className="auth-card">
                <h1 className="auth-title">Energy Management</h1>
                <p className="auth-subtitle">Sign in to your energy dashboard.</p>

                {errorMessage && <div className="auth-error" role="alert">{errorMessage}</div>}

                <form onSubmit={handleLoginSubmit} className="auth-form">

                    <div className="auth-formGroup">
                        <label className="auth-label" htmlFor="login-username">Username</label>
                        <input
                            type='text'
                            id='login-username'
                            autoComplete='username'
                            className="auth-input"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            required
                            placeholder='Enter your username'
                        />
                    </div>

                    <div className="auth-formGroup">
                        <label className="auth-label" htmlFor="login-password">Password</label>
                        <input
                            type='password'
                            id='login-password'
                            autoComplete='current-password'
                            className="auth-input"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                            placeholder='Enter your password'
                        />
                    </div>

                    <button
                        type='submit'
                        className="primary-button"
                        disabled={loading}
                    >
                        {loading ? 'Signing in ...' : 'Login'}
                    </button>
                </form>
                <p className="auth-footer">
                    Don't have an account ? <Link to={"/register"}>Register here</Link>
                </p>
            </div>
        </main>
    );

};


export default LoginPage;
