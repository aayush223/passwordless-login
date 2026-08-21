import { useState, useEffect, useRef, useCallback } from 'react';
import { verifyOtp, sendOtp } from '../services/authService';

const OTP_LENGTH = 6;
const DEFAULT_EXPIRY_SECONDS = 60;
const DEFAULT_RESEND_SECONDS = 30;

export default function OtpForm({
  email,
  expiresInSeconds = DEFAULT_EXPIRY_SECONDS,
  resendAvailableInSeconds = DEFAULT_RESEND_SECONDS,
  onVerified,
  onBack,
}) {
  const [otpDigits, setOtpDigits] = useState(Array(OTP_LENGTH).fill(''));
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState(null);
  const [secondsLeft, setSecondsLeft] = useState(expiresInSeconds);
  const [resendSecondsLeft, setResendSecondsLeft] = useState(resendAvailableInSeconds);
  const [isResending, setIsResending] = useState(false);
  const inputRefs = useRef([]);

  // Countdown timer
  useEffect(() => {
    if (secondsLeft <= 0 && resendSecondsLeft <= 0) return;

    const interval = setInterval(() => {
      setSecondsLeft((prev) => Math.max(0, prev - 1));
      setResendSecondsLeft((prev) => Math.max(0, prev - 1));
    }, 1000);

    return () => clearInterval(interval);
  }, [secondsLeft, resendSecondsLeft]);

  // Focus first input on mount
  useEffect(() => {
    inputRefs.current[0]?.focus();
  }, []);

  const handleDigitChange = useCallback((index, value) => {
    // Only accept single digits
    if (value && !/^\d$/.test(value)) return;

    setOtpDigits((prev) => {
      const next = [...prev];
      next[index] = value;
      return next;
    });

    // Auto-advance to next field
    if (value && index < OTP_LENGTH - 1) {
      inputRefs.current[index + 1]?.focus();
    }
  }, []);

  const handleKeyDown = useCallback((index, e) => {
    if (e.key === 'Backspace' && !otpDigits[index] && index > 0) {
      inputRefs.current[index - 1]?.focus();
    }
  }, [otpDigits]);

  const handlePaste = useCallback((e) => {
    e.preventDefault();
    const pasted = e.clipboardData.getData('text').replace(/\D/g, '').slice(0, OTP_LENGTH);
    if (!pasted) return;

    const digits = pasted.split('');
    setOtpDigits((prev) => {
      const next = [...prev];
      digits.forEach((d, i) => {
        next[i] = d;
      });
      return next;
    });

    // Focus the field after the last pasted digit
    const focusIndex = Math.min(digits.length, OTP_LENGTH - 1);
    inputRefs.current[focusIndex]?.focus();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const otp = otpDigits.join('');

    if (otp.length !== OTP_LENGTH) {
      setMessage({ type: 'error', text: 'Please enter all 6 digits.' });
      return;
    }

    setLoading(true);
    setMessage(null);

    try {
      const data = await verifyOtp(email, otp);
      setMessage({ type: 'success', text: 'Login successful! Redirecting...' });
      setTimeout(() => {
        onVerified(data.token, data.email);
      }, 800);
    } catch (error) {
      setMessage({ type: 'error', text: error.message });
      // Clear the OTP fields on error
      setOtpDigits(Array(OTP_LENGTH).fill(''));
      inputRefs.current[0]?.focus();
    } finally {
      setLoading(false);
    }
  };

  const handleResend = async () => {
    setIsResending(true);
    setMessage(null);

    try {
      const response = await sendOtp(email);
      setSecondsLeft(response.expiresInSeconds);
      setResendSecondsLeft(response.resendAvailableInSeconds);
      setOtpDigits(Array(OTP_LENGTH).fill(''));
      setMessage({ type: 'info', text: 'A new OTP has been sent to your email.' });
      inputRefs.current[0]?.focus();
    } catch (error) {
      setMessage({ type: 'error', text: error.message });
    } finally {
      setIsResending(false);
    }
  };

  const timerPercent = (secondsLeft / expiresInSeconds) * 100;
  const isExpiring = secondsLeft <= 10 && secondsLeft > 0;

  return (
    <form onSubmit={handleSubmit} id="otp-form">
      {message && (
        <div
          className={`message ${message.type}`}
          id="otp-message"
          role={message.type === 'error' ? 'alert' : 'status'}
          aria-live={message.type === 'error' ? 'assertive' : 'polite'}
        >
          {message.text}
        </div>
      )}

      <div className="message info" id="otp-instructions" style={{ marginBottom: 20 }}>
        Enter the 6-digit code sent to <strong>{email}</strong>
      </div>

      {/* Timer */}
      <div className="timer-bar" id="timer-bar" aria-live="off">
        <span>Time remaining:</span>
        <span className={`timer-value ${isExpiring ? 'expiring' : ''}`} id="timer-value">
          {secondsLeft > 0 ? `${secondsLeft}s` : 'Expired'}
        </span>
      </div>

      <div className="timer-progress" id="timer-progress">
        <div
          className={`timer-progress-bar ${isExpiring ? 'expiring' : ''}`}
          style={{ width: `${timerPercent}%` }}
        />
      </div>

      {/* OTP Digit Inputs */}
      <div
        className="otp-input-group"
        id="otp-input-group"
        onPaste={handlePaste}
        role="group"
        aria-label="Six-digit verification code"
      >
        {otpDigits.map((digit, index) => (
          <input
            key={index}
            ref={(el) => (inputRefs.current[index] = el)}
            id={`otp-digit-${index}`}
            className={`otp-digit ${digit ? 'filled' : ''}`}
            type="text"
            inputMode="numeric"
            maxLength={1}
            value={digit}
            onChange={(e) => handleDigitChange(index, e.target.value)}
            onKeyDown={(e) => handleKeyDown(index, e)}
            disabled={loading}
            autoComplete="one-time-code"
            aria-label={`Verification code digit ${index + 1} of ${OTP_LENGTH}`}
            aria-invalid={message?.type === 'error'}
            aria-describedby={message ? 'otp-message' : 'otp-instructions'}
          />
        ))}
      </div>

      {/* Submit */}
      <button
        id="verify-otp-btn"
        type="submit"
        className={`submit-btn ${loading ? 'loading' : ''}`}
        disabled={loading || secondsLeft === 0}
      >
        Verify OTP
      </button>

      {/* Resend */}
      <button
        id="resend-otp-btn"
        type="button"
        className="resend-link"
        onClick={handleResend}
        disabled={resendSecondsLeft > 0 || isResending}
      >
        {isResending
          ? 'Sending...'
          : resendSecondsLeft > 0
            ? `Resend available in ${resendSecondsLeft}s`
            : 'Resend OTP'}
      </button>

      {/* Back */}
      <button
        id="back-btn"
        type="button"
        className="back-link"
        onClick={onBack}
      >
        ← Change email
      </button>
    </form>
  );
}
