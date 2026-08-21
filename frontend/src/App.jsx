import { useState } from 'react';
import './App.css';
import LoginPage from './components/LoginPage';
import Dashboard from './components/Dashboard';
import { clearAccessToken, setAccessToken } from './services/authService';

function App() {
  const [authState, setAuthState] = useState({ isAuthenticated: false, email: null });

  const handleLoginSuccess = (token, email) => {
    setAccessToken(token);
    setAuthState({ isAuthenticated: true, email });
  };

  const handleLogout = () => {
    clearAccessToken();
    setAuthState({ isAuthenticated: false, email: null });
  };

  if (authState.isAuthenticated) {
    return <Dashboard email={authState.email} onLogout={handleLogout} />;
  }

  return <LoginPage onLoginSuccess={handleLoginSuccess} />;
}

export default App;
