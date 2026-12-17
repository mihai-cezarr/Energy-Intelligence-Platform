import React, {useState} from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api from '../api/axiosConfig';

const RegisterPage = () => {

    const navigate = useNavigate();

    // form input state
    const [form, setForm] = useState({
        username: '',
        email: '',
        password: '',
        age: '',
        address: '',
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleRegisterSubmit = async (e) => {

        e.preventDefault();
        setError('');
        setLoading(true);

        try{
            // register a client => POST /api/auth/register
            const response = await api.post('/api/auth/register', {
                username: form.username,
                email: form.email,
                password: form.password,
                age: form.age ? parseInt(form.age) : null,
                address: form.address,
                role: 'CLIENT',     // all users who register gain the CLIENT role automatically
            });

            alert('Account created successfully ! Please sign in.');
            navigate('/login');
        }catch(err){
            console.error('Registration error: ', err);
            setError(err.response?.data?.message || 'Registration failed. Check constraints !');
        }finally{
            setLoading(false);
        }

    };

    // return the html page with instant updates
    return (
        <main className="auth-container">
            <div className="auth-card">
                <h1 className="auth-title">Create account</h1>
                <p className="auth-subtitle">Register for the energy dashboard.</p>
                {error && <div className="auth-error" role="alert">{error}</div>}
                <form onSubmit={handleRegisterSubmit} className="auth-form">
                    <div className="auth-formGroup">
                        <label className="auth-label" htmlFor="register-username">Username</label>
                        <input
                            type="text"
                            required
                            className="auth-input"
                            id="register-username"
                            autoComplete="username"
                            value={form.username}
                            onChange={(e) => setForm({ ...form, username: e.target.value })}
                            placeholder="Between 4 and 20 characters"
                        />
                    </div>
                    <div className="auth-formGroup">
                        <label className="auth-label" htmlFor="register-email">Email</label>
                        <input
                            type="email"
                            required
                            className="auth-input"
                            id="register-email"
                            autoComplete="email"
                            value={form.email}
                            onChange={(e) => setForm({ ...form, email: e.target.value })}
                            placeholder="Enter a valid email address"
                        />
                    </div>
                    <div className="auth-formGroup">
                        <label className="auth-label" htmlFor="register-password">Password(min 12 chars, 1 digit)</label>
                        <input
                            type="password"
                            required
                            className="auth-input"
                            id="register-password"
                            autoComplete="new-password"
                            value={form.password}
                            onChange={(e) => setForm({ ...form, password: e.target.value })}
                            placeholder="Enter a strong password"
                        />
                    </div>
                    <div className="auth-formGroup">
                        <label className="auth-label" htmlFor="register-age">Age</label>
                        <input
                            type="number"
                            className="auth-input"
                            id="register-age"
                            value={form.age}
                            onChange={(e) => setForm({ ...form, age: e.target.value })}
                            placeholder="Optional"
                        />
                    </div>
                    <div className="auth-formGroup">
                        <label className="auth-label" htmlFor="register-address">Address</label>
                        <input
                            type="text"
                            className="auth-input"
                            id="register-address"
                            autoComplete="street-address"
                            value={form.address}
                            onChange={(e) => setForm({ ...form, address: e.target.value })}
                            placeholder="Optional"
                        />
                    </div>
                    <button
                        type="submit"
                        disabled={loading}
                        className="primary-button"
                    >
                        {loading ? 'Registering...' : 'Register'}
                    </button>
                </form>
                <p className="auth-footer">
                    Already have an account? <Link to="/login">Sign in here</Link>  {/* already have account => redirect to /login page */}
                </p>
            </div>
        </main>
    );
};


export default RegisterPage;