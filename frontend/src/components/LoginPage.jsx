import { useState } from 'react';
import EmailForm from './EmailForm';
import OtpForm from './OtpForm';
import OrgBuLogin from './OrgBuLogin';

export default function LoginPage({ onLoginSuccess }) {
  const [activeTab, setActiveTab] = useState('otp');
  const [step, setStep] = useState('email'); // 'email' | 'otp'
  const [email, setEmail] = useState('');
  const [otpTiming, setOtpTiming] = useState(null);

  const handleOtpSent = (submittedEmail, timing) => {
    setEmail(submittedEmail);
    setOtpTiming(timing);
    setStep('otp');
  };

  const handleBack = () => {
    setStep('email');
  };

  return (
    <div className="login-card" id="login-card">
      {/* Logo */}
      <div className="logo-avatar" id="logo-avatar" />

      {/* Title */}
      <h1 className="login-title" id="login-title">Sign in</h1>
      <p className="login-subtitle" id="login-subtitle">
        Sign in to continue to Dev-Logistic
      </p>

      {/* Tab Bar */}
      <div className="tab-bar" id="tab-bar">
        <button
          id="tab-otp"
          className={`tab-button ${activeTab === 'otp' ? 'active' : ''}`}
          onClick={() => { setActiveTab('otp'); setStep('email'); }}
        >
          <span className="tab-icon">🔐</span>
          Passwordless OTP
        </button>
        <button
          id="tab-org"
          className={`tab-button ${activeTab === 'org' ? 'active' : ''}`}
          onClick={() => setActiveTab('org')}
        >
          <span className="tab-icon">🏢</span>
          Org & BU Login
        </button>
      </div>

      {/* Tab Content */}
      {activeTab === 'otp' ? (
        step === 'email' ? (
          <EmailForm onOtpSent={handleOtpSent} />
        ) : (
          <OtpForm
            email={email}
            expiresInSeconds={otpTiming?.expiresInSeconds}
            resendAvailableInSeconds={otpTiming?.resendAvailableInSeconds}
            onVerified={onLoginSuccess}
            onBack={handleBack}
          />
        )
      ) : (
        <OrgBuLogin />
      )}
    </div>
  );
}
