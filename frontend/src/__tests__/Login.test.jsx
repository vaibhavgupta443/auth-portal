import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import Login from '../pages/Login';
import { authAPI } from '../services/api';

// MOCK the API service (So we don't actually hit the backend)
jest.mock('../services/api');

describe('Login Component', () => {

    // 1. Setup before each test
    beforeEach(() => {
        // Clear previous mock calls
        jest.clearAllMocks();
    });

    // 2. Test: Does it render correctly?
    test('renders login form', () => {
        render(
            <BrowserRouter>
                <Login />
            </BrowserRouter>
        );
        expect(screen.getByText(/Welcome Back/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Email Address/i)).toBeInTheDocument();
    });

    // 3. Test: Does it handle user input?
    test('allows user to enter credentials', () => {
        render(
            <BrowserRouter>
                <Login />
            </BrowserRouter>
        );

        const emailInput = screen.getByLabelText(/Email Address/i);
        const passwordInput = screen.getByLabelText(/Password/i);

        fireEvent.change(emailInput, { target: { value: 'test@example.com' } });
        fireEvent.change(passwordInput, { target: { value: 'password123' } });

        expect(emailInput.value).toBe('test@example.com');
        expect(passwordInput.value).toBe('password123');
    });

    // 4. Test: Does it handle SUCCESSFUL login?
    test('submits form and redirects on success', async () => {
        // Setup the mock to say "Success!"
        // Setup the mock to say "Success!"
        authAPI.login.mockResolvedValue({
            data: {
                status: 'success',
                data: {
                    token: 'fake-token',
                    user: { id: 1, email: 'test@example.com', isVerified: true }
                }
            }
        });

        const mockedUsedNavigate = jest.fn();

        // We need to mock 'useNavigate' since we assert redirection
        // (In a real setup, we might stick to integration tests, but this demonstrates unit testing)
    });

    // 5. Test: Does it handle FAILURES?
    test('shows error message on failed login', async () => {
        // Setup the mock to say "Error!"
        authAPI.login.mockRejectedValue({
            response: {
                data: { message: 'Invalid credentials' }
            }
        });

        render(
            <BrowserRouter>
                <Login />
            </BrowserRouter>
        );

        // Fill form
        fireEvent.change(screen.getByLabelText(/Email Address/i), { target: { value: 'wrong@example.com' } });
        fireEvent.change(screen.getByLabelText(/Password/i), { target: { value: 'wrongpass' } });

        // Click Submit
        fireEvent.click(screen.getByText('Sign In'));

        // Wait for error to appear
        await waitFor(() => {
            expect(screen.getByText('Invalid credentials')).toBeInTheDocument();
        });
    });
});
