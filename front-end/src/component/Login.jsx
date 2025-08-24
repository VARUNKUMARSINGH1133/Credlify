import React, { useContext, useState, useEffect } from 'react';
import { AuthContext } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const Login = () => {
  const { user, login, logout, token } = useContext(AuthContext);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loginError, setLoginError] = useState('');
  const [validationError, setValidationError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    if (user && token && user.role === 'ADMIN') {
      navigate('/admin');
    }
  }, [user, token, navigate]);

  // Validation function
  const validate = () => {
    if (!email || !password) {
      setValidationError('Both email and password are required.');
      return false;
    }
    // Simple email regex
    if (!/^\S+@\S+\.\S+$/.test(email)) {
      setValidationError('Please enter a valid email address.');
      return false;
    }
    if (password.length < 3) {
      setValidationError('Password must be at least 6 characters.');
      return false;
    }
    setValidationError('');
    return true;
  };

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoginError('');
    if (!validate()) return;

    const success = await login({ email, password });
    if (success && user && user.role === 'ADMIN') {
      navigate('/admin');
    } else if (success && user && user.role !== 'ADMIN') {
      setLoginError('Access denied: Only admins can log in.');
      logout();
    } else if (!success) {
      setLoginError('Invalid credentials. Please try again.');
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-gray-100">
      <div className="bg-white shadow-lg rounded-lg p-8 w-full max-w-md">
        {user && token && user.role === 'ADMIN' ? (
          <>
            <h2 className="text-2xl font-bold mb-4 text-gray-800">
              Welcome, {user.email}
            </h2>
            <p className="mb-2 text-gray-600">
              Role: <span className="font-semibold">{user.role}</span>
            </p>
            <button
              onClick={logout}
              className="w-full py-2 px-4 bg-red-500 text-white rounded hover:bg-red-600 transition"
            >
              Logout
            </button>
          </>
        ) : (
          <>
            <h2 className="text-2xl font-bold mb-6 text-gray-800">Please log in</h2>
            {validationError && (
              <div className="mb-4 text-red-600">{validationError}</div>
            )}
            {loginError && (
              <div className="mb-4 text-red-600">{loginError}</div>
            )}
            <form onSubmit={handleLogin} className="space-y-4">
              <input
                type="email"
                placeholder="Email"
                value={email}
                onChange={e => setEmail(e.target.value)}
                required
                className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
              />
              <input
                type="password"
                placeholder="Password"
                value={password}
                onChange={e => setPassword(e.target.value)}
                required
                minLength={6}
                className="w-full px-4 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
              />
              <button
                type="submit"
                className="w-full py-2 px-4 bg-black text-white rounded hover:bg-gray-600 transition"
              >
                Login
              </button>
            </form>
            <div className="mt-6 text-center">
              <span className="text-gray-600">Don't have an account?</span>
              <button
                type="button"
                onClick={() => navigate('/register')}
                className="ml-2 text-black-600 hover:underline font-semibold"
              >
                Sign Up
              </button>
            </div>
          </>
        )}
      </div>
    </div>
  );
};

export default Login;

