import { useState } from 'react';
import { sendOtp } from '../services/authService';

export default function EmailForm({ onOtpSent }) {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!email.trim()) {
      setMessage({ type: 'error', text: 'Please enter your email address.' });
      return;
    }

    setLoading(true);
    setMessage(null);

    try {
      const response = await sendOtp(email.trim());
      setMessage({ type: 'success', text: 'OTP sent to your email!' });
      // Small delay so the user sees the success message
      setTimeout(() => {
        onOtpSent(email.trim(), response);
      }, 600);
    } catch (error) {
      setMessage({ type: 'error', text: error.message });
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} id="email-form">
      {message && (
        <div
          className={`message ${message.type}`}
          id="email-message"
          role={message.type === 'error' ? 'alert' : 'status'}
          aria-live={message.type === 'error' ? 'assertive' : 'polite'}
        >
          {message.text}
        </div>
      )}

      <div className="form-group">
        <label className="form-label" htmlFor="email-input">
          Registered Email
        </label>
        <input
          id="email-input"
          className="form-input"
          type="email"
          placeholder="demo@logistics.com"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          disabled={loading}
          autoFocus
          autoComplete="email"
          aria-invalid={message?.type === 'error'}
          aria-describedby={message ? 'email-message' : undefined}
        />
      </div>

      <button
        id="send-otp-btn"
        type="submit"
        className={`submit-btn ${loading ? 'loading' : ''}`}
        disabled={loading}
      >
        Send OTP Code
      </button>
    </form>
  );
}
