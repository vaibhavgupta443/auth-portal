import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authAPI, userAPI } from '../services/api';

function Dashboard() {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [resendStatus, setResendStatus] = useState('');
    const navigate = useNavigate();

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const response = await userAPI.getProfile();
                setUser(response.data.data); // ApiResponse wraps data in { status, message, data }
            } catch (error) {
                console.error("Failed to fetch profile", error);
                // If 401, interceptor handles redirect, but we can double check
                navigate('/login');
            } finally {
                setLoading(false);
            }
        };

        fetchUser();
    }, [navigate]);

    const handleLogout = async () => {
        try {
            await authAPI.logout();
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            navigate('/login');
        } catch (error) {
            console.error("Logout failed", error);
        }
    };

    const handleResendVerification = async () => {
        setResendStatus('sending');
        try {
            await authAPI.resendVerification();
            setResendStatus('success');
            setTimeout(() => setResendStatus(''), 5000);
        } catch (error) {
            setResendStatus('error');
            setTimeout(() => setResendStatus(''), 5000);
        }
    };

    if (loading) return <div className="auth-container">Loading...</div>;

    return (
        <div className="auth-container">
            <div className="card" style={{ maxWidth: '600px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
                    <h1>Dashboard</h1>
                    <button onClick={handleLogout} className="btn" style={{ background: '#f1f5f9', color: '#475569' }}>
                        Sign Out
                    </button>
                </div>

                <div style={{ marginBottom: '2rem' }}>
                    <p style={{ color: '#64748b', fontSize: '0.9rem', marginBottom: '0.5rem' }}>Welcome back,</p>
                    <h2 style={{ fontSize: '1.5rem', fontWeight: '600' }}>{user?.email}</h2>
                </div>

                <div style={{
                    padding: '1.5rem',
                    borderRadius: '12px',
                    background: user?.isVerified ? '#f0fdf4' : '#fff7ed',
                    border: `1px solid ${user?.isVerified ? '#dcfce7' : '#ffedd5'}`
                }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: user?.isVerified ? 0 : '1rem' }}>
                        <span style={{ fontSize: '1.5rem' }}>
                            {user?.isVerified ? '✅' : '⚠️'}
                        </span>
                        <div>
                            <h3 style={{ fontSize: '1.1rem', fontWeight: '600', color: user?.isVerified ? '#15803d' : '#c2410c' }}>
                                {user?.isVerified ? 'Account Verified' : 'Action Required'}
                            </h3>
                            <p style={{ fontSize: '0.9rem', color: user?.isVerified ? '#166534' : '#9a3412' }}>
                                {user?.isVerified
                                    ? 'Your account is fully active and verified.'
                                    : 'Please check your email to verify your account.'}
                            </p>
                        </div>
                    </div>

                    {!user?.isVerified && (
                        <div style={{ borderTop: '1px solid #ffedd5', paddingTop: '1rem' }}>
                            <button
                                onClick={handleResendVerification}
                                className="btn"
                                style={{
                                    background: '#fff',
                                    border: '1px solid #fed7aa',
                                    color: '#c2410c',
                                    fontSize: '0.9rem',
                                    padding: '0.5rem 1rem'
                                }}
                                disabled={resendStatus === 'sending'}
                            >
                                {resendStatus === 'sending' ? 'Sending...' : 'Resend Verification Link'}
                            </button>

                            {resendStatus === 'success' && (
                                <span style={{ marginLeft: '1rem', color: '#15803d', fontSize: '0.9rem' }}>
                                    Email sent successfully!
                                </span>
                            )}
                            {resendStatus === 'error' && (
                                <span style={{ marginLeft: '1rem', color: '#ef4444', fontSize: '0.9rem' }}>
                                    Failed to send email.
                                </span>
                            )}
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}

export default Dashboard;
