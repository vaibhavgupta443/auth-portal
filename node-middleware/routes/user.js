const express = require('express');
const router = express.Router();
const axios = require('axios');
const jwt = require('jsonwebtoken');

const QUARKUS_URL = process.env.QUARKUS_URL || 'http://localhost:8080';

// Middleware to verify JWT
const authMiddleware = (req, res, next) => {
    const token = req.headers.authorization?.split(' ')[1];

    if (!token) {
        return res.status(401).json({
            status: 'error',
            message: 'Authentication required'
        });
    }

    try {
        const decoded = jwt.verify(token, process.env.JWT_SECRET || 'default-secret');
        req.userId = decoded.userId;
        next();
    } catch (error) {
        return res.status(401).json({
            status: 'error',
            message: 'Invalid or expired token'
        });
    }
};

// Get user profile
router.get('/profile', authMiddleware, async (req, res) => {
    try {
        const response = await axios.get(`${QUARKUS_URL}/api/user/profile`, {
            headers: {
                'X-User-Id': req.userId
            }
        });
        res.json(response.data);
    } catch (error) {
        if (error.response) {
            res.status(error.response.status).json(error.response.data);
        } else {
            res.status(500).json({
                status: 'error',
                message: 'Failed to fetch profile'
            });
        }
    }
});

// Get user verification status
router.get('/status', authMiddleware, async (req, res) => {
    try {
        const response = await axios.get(`${QUARKUS_URL}/api/user/status`, {
            headers: {
                'X-User-Id': req.userId
            }
        });
        res.json(response.data);
    } catch (error) {
        if (error.response) {
            res.status(error.response.status).json(error.response.data);
        } else {
            res.status(500).json({
                status: 'error',
                message: 'Failed to fetch status'
            });
        }
    }
});

module.exports = router;
