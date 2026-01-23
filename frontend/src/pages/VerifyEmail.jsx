import { useEffect, useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { authAPI } from '../services/api';

function VerifyEmail() {
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();
    const token = searchParams.get('token');

    const [status, setStatus] = useState('verifying'); // verifying, success, error
    const [message, setMessage] = useState('Verifying your email...');

    useEffect(() => {
        if (!token) {
            setStatus('error');
            setMessage('Invalid verification link.');
            return;
        }

        const verify = async () => {
            try {
                const response = await authAPI.verifyEmail(token);
                setStatus('success');
                setMessage(response.data.message);

                // Redirect to login after 3 seconds
                setTimeout(() => {
                    navigate('/login');
                }, 3000);
            } catch (err) {
                setStatus('error');
                setMessage(err.response?.data?.message || 'Verification failed. Link may be expired.');
            }
        };

        verify();
    }, [token, navigate]);

    return (
        <div className="container" style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <div className="card" style={{ maxWidth: '400px', width: '100%', textAlign: 'center', padding: '3rem' }}>
                <div style={{ fontSize: '3rem', marginBottom: '1.5rem' }}>
                    {status === 'verifying' && '⏳'}
                    {status === 'success' && '✅'}
                    {status === 'error' && '❌'}
                </div>

                <h2 style={{ marginBottom: '1rem' }}>
                    {status === 'verifying' && 'Verifying...'}
                    {status === 'success' && 'Email Verified!'}
                    {status === 'error' && 'Verification Failed'}
                </h2>

                <p className={status === 'error' ? 'text-error' : 'text-muted'}>
                    {message}
                </p>

                {status === 'success' && (
                    <p style={{ marginTop: '1.5rem', fontSize: '0.875rem' }}>
                        Redirecting to login page...
                    </p>
                )}

                {status === 'error' && (
                    <button
                        onClick={() => navigate('/login')}
                        className="btn btn-primary btn-full"
                        style={{ marginTop: '2rem' }}
                    >
                        Return to Login
                    </button>
                )}
            </div>
        </div>
    );
}

export default VerifyEmail;
