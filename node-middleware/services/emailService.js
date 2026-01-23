const nodemailer = require('nodemailer');

async function sendVerificationEmail(to, token) {
    // Generate URL
    const frontendUrl = process.env.FRONTEND_URL || 'http://localhost:5173';
    const verificationUrl = `${frontendUrl}/verify?token=${token}`;

    console.log('\n=============================================================');
    console.log('📧 EMAIL SERVICE MOCK');
    console.log('🔗 Verification URL:', verificationUrl);
    console.log('=============================================================\n');

    // We skip actual email sending to avoid configuration crashes
    // Use the console link!
    return { success: true, messageId: 'mock-id' };
}

module.exports = {
    sendVerificationEmail
};
