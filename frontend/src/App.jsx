import { useState } from 'react';
import './App.css';
import LoginPage from './components/LoginPage';
import Dashboard from './components/Dashboard';

function App() {
  const [authState, setAuthState] = useState(() => {
    const token = localStorage.getItem('jwt_token');
    const email = localStorage.getItem('user_email');
    if (token && email) {
      return { isAuthenticated: true, token, email };
    }
    return { isAuthenticated: false, token: null, email: null };
  });

  const handleLoginSuccess = (token, email) => {
    localStorage.setItem('jwt_token', token);
    localStorage.setItem('user_email', email);
    setAuthState({ isAuthenticated: true, token, email });
  };

  const handleLogout = () => {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_email');
    setAuthState({ isAuthenticated: false, token: null, email: null });
  };

  if (authState.isAuthenticated) {
    return <Dashboard email={authState.email} onLogout={handleLogout} />;
  }

  return <LoginPage onLoginSuccess={handleLoginSuccess} />;
}

export default App;
