const express = require('express');
const router = express.Router();
const axios = require('axios');
const jwt = require('jsonwebtoken');
const emailService = require('../services/emailService');

const QUARKUS_URL = process.env.QUARKUS_URL || 'http://localhost:8080';

// Signup
router.post('/signup', async (req, res) => {
    try {
        // Forward to Quarkus
        const response = await axios.post(`${QUARKUS_URL}/api/auth/signup`, req.body);

        // Send verification email
        const { user, verificationToken } = response.data.data;
        await emailService.sendVerificationEmail(user.email, verificationToken);

        res.status(201).json(response.data);
    } catch (error) {
        if (error.response) {
            res.status(error.response.status).json(error.response.data);
        } else {
            res.status(500).json({
                status: 'error',
                message: 'Failed to connect to authentication service'
            });
        }
    }
});

// Login
router.post('/login', async (req, res) => {
    try {
        // Forward to Quarkus for authentication
        const response = await axios.post(`${QUARKUS_URL}/api/auth/login`, req.body);

        const user = response.data.data;

        // Generate JWT token
        const token = jwt.sign(
            {
                userId: user.id,
                email: user.email,
                isVerified: user.isVerified
            },
            process.env.JWT_SECRET || 'default-secret',
            { expiresIn: process.env.JWT_EXPIRES_IN || '24h' }
        );

        // Store session
        // Session storage removed - Pure JWT
        // Client will store token in localStorage

        res.json({
            status: 'success',
            message: 'Login successful',
            data: {
                user,
                token,
                expiresIn: 86400 // 24 hours in seconds
            }
        });
    } catch (error) {
        if (error.response) {
            res.status(error.response.status).json(error.response.data);
        } else {
            res.status(500).json({
                status: 'error',
                message: 'Failed to connect to authentication service'
            });
        }
    }
});

// Verify email
router.get('/verify', async (req, res) => {
    try {
        const { token } = req.query;
        const response = await axios.get(`${QUARKUS_URL}/api/auth/verify?token=${token}`);
        res.json(response.data);
    } catch (error) {
        if (error.response) {
            res.status(error.response.status).json(error.response.data);
        } else {
            res.status(500).json({
                status: 'error',
                message: 'Failed to verify email'
            });
        }
    }
});

// Logout
router.post('/logout', (req, res) => {
    // Stateless JWT logout - simply tell client to clear token
    res.json({
        status: 'success',
        message: 'Logged out successfully'
    });
});

// Resend verification email
router.post('/resend-verification', async (req, res) => {
    try {
        // Extract user ID from JWT
        const token = req.headers.authorization?.split(' ')[1];
        if (!token) {
            return res.status(401).json({
                status: 'error',
                message: 'Authentication required'
            });
        }

        const decoded = jwt.verify(token, process.env.JWT_SECRET || 'default-secret');

        // Call Quarkus to generate new token
        const response = await axios.post(
            `${QUARKUS_URL}/api/auth/resend-verification`,
            {},
            {
                headers: {
                    'X-User-Id': decoded.userId
                }
            }
        );

        // TODO: Send email with new token
        res.json(response.data);
    } catch (error) {
        if (error.name === 'JsonWebTokenError') {
            return res.status(401).json({
                status: 'error',
                message: 'Invalid token'
            });
        }
        if (error.response) {
            res.status(error.response.status).json(error.response.data);
        } else {
            res.status(500).json({
                status: 'error',
                message: 'Failed to resend verification email'
            });
        }
    }
});

module.exports = router;
