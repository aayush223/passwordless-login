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

  const selectTab = (tab) => {
    setActiveTab(tab);
    if (tab === 'otp') {
      setStep('email');
    }
  };

  const handleTabKeyDown = (event) => {
    if (!['ArrowLeft', 'ArrowRight', 'Home', 'End'].includes(event.key)) return;

    event.preventDefault();
    const nextTab = event.key === 'ArrowLeft' || event.key === 'Home' ? 'otp' : 'org';
    selectTab(nextTab);
    requestAnimationFrame(() => document.getElementById(`tab-${nextTab}`)?.focus());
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
      <div className="tab-bar" id="tab-bar" role="tablist" aria-label="Sign-in method">
        <button
          id="tab-otp"
          type="button"
          role="tab"
          className={`tab-button ${activeTab === 'otp' ? 'active' : ''}`}
          aria-selected={activeTab === 'otp'}
          aria-controls="panel-otp"
          tabIndex={activeTab === 'otp' ? 0 : -1}
          onClick={() => selectTab('otp')}
          onKeyDown={handleTabKeyDown}
        >
          <span className="tab-icon">🔐</span>
          Passwordless OTP
        </button>
        <button
          id="tab-org"
          type="button"
          role="tab"
          className={`tab-button ${activeTab === 'org' ? 'active' : ''}`}
          aria-selected={activeTab === 'org'}
          aria-controls="panel-org"
          tabIndex={activeTab === 'org' ? 0 : -1}
          onClick={() => selectTab('org')}
          onKeyDown={handleTabKeyDown}
        >
          <span className="tab-icon">🏢</span>
          Org & BU Login
        </button>
      </div>

      {/* Tab Content */}
      {activeTab === 'otp' ? (
        <section id="panel-otp" role="tabpanel" aria-labelledby="tab-otp">
          {step === 'email' ? (
            <EmailForm onOtpSent={handleOtpSent} />
          ) : (
            <OtpForm
              email={email}
              expiresInSeconds={otpTiming?.expiresInSeconds}
              resendAvailableInSeconds={otpTiming?.resendAvailableInSeconds}
              onVerified={onLoginSuccess}
              onBack={handleBack}
            />
          )}
        </section>
      ) : (
        <section id="panel-org" role="tabpanel" aria-labelledby="tab-org">
          <OrgBuLogin />
        </section>
      )}
    </div>
  );
}
