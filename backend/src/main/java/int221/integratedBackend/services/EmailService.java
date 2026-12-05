package int221.integratedBackend.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public void sendEmailVerification(String toEmail, String verificationToken, String nickname) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Email Verification - Integrated Project");

            String verificationUrl = frontendUrl + "/verify-email?token=" + verificationToken;
            
            String htmlContent = buildVerificationEmailHtml(nickname, verificationUrl);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send verification email: " + e.getMessage());
        }
    }

    public void sendPasswordResetEmail(String toEmail, String resetToken, String nickname) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Password Reset - Integrated Project");

            String resetUrl = frontendUrl + "/reset-password?token=" + resetToken;

            String htmlContent = buildPasswordResetEmailHtml(nickname, resetUrl);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send password reset email: " + e.getMessage());
        }
    }

    private String buildVerificationEmailHtml(String nickname, String verificationUrl) {
        return String.format("""
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Email Verification</title>
            <style>
                body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                .header { background-color: #FA4616; color: white; padding: 20px; text-align: center; }
                .content { padding: 20px; background-color: #fdf6e3; }
                .button { display: inline-block; padding: 12px 24px; background-color: #FFC72C; color: #FA4616; text-decoration: none; font-weight: bold; border-radius: 5px; margin: 20px 0; }
                .button:hover { background-color: #e5b71f; }
                .footer { text-align: center; padding: 20px; color: #7B8189; font-size: 12px; }
                .warning { background-color: #fff3cd; border: 1px solid #ffeaa7; padding: 15px; border-radius: 5px; margin: 20px 0; color: #856404; }
                a.link { color: #FA4616; word-break: break-all; }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header">
                    <h1>Email Verification</h1>
                </div>
                <div class="content">
                    <h2>Hello %s,</h2>
                    <p>Thank you for registering with our platform. To complete your registration, please verify your email address by clicking the button below:</p>
                    
                    <div style="text-align: center;">
                        <a href="%s" class="button">Verify Email Address</a>
                    </div>
                    
                    <p>If the button doesn't work, you can copy and paste the following link into your browser:</p>
                    <p><a href="%s" class="link">%s</a></p>
                    
                    <div class="warning">
                        <strong>Important:</strong> This verification link will expire in 24 Hours for security reasons.
                    </div>
                    
                    <p>If you didn't create an account with us, please ignore this email.</p>
                </div>
                <div class="footer">
                    <p>This is an automated message, please do not reply to this email.</p>
                    <p>&copy; 2025 TT-1 Integrated Project. All rights reserved.</p>
                </div>
            </div>
        </body>
        </html>
        """, nickname, verificationUrl, verificationUrl, verificationUrl);
    }

    private String buildPasswordResetEmailHtml(String nickname, String resetUrl) {
        return String.format("""
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Password Reset Request</title>
            <style>
                body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                .header { background-color: #1F2937; color: white; padding: 20px; text-align: center; }
                .content { padding: 20px; background-color: #f9fafb; }
                .button { display: inline-block; padding: 12px 24px; background-color: #2563EB; color: #ffffff; text-decoration: none; font-weight: bold; border-radius: 6px; margin: 20px 0; }
                .button:hover { background-color: #1d4ed8; }
                .footer { text-align: center; padding: 20px; color: #6b7280; font-size: 12px; }
                .warning { background-color: #fef3c7; border: 1px solid #fcd34d; padding: 15px; border-radius: 5px; margin: 20px 0; color: #92400e; }
                a.link { color: #2563EB; word-break: break-all; }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header">
                    <h1>Password Reset Request</h1>
                </div>
                <div class="content">
                    <h2>Hello %s,</h2>
                    <p>We received a request to reset your password. If you made this request, please click the button below to set a new password:</p>
                    
                    <div style="text-align: center;">
                        <a href="%s" class="button">Reset Password</a>
                    </div>
                    
                    <p>If the button doesn't work, you can copy and paste the following link into your browser:</p>
                    <p><a href="%s" class="link">%s</a></p>
                    
                    <div class="warning">
                        <strong>Important:</strong> This reset link will expire in 1 hour. If you did not request a password reset, you can safely ignore this email.
                    </div>
                </div>
                <div class="footer">
                    <p>This is an automated message, please do not reply to this email.</p>
                    <p>&copy; 2025 TT-1 Integrated Project. All rights reserved.</p>
                </div>
            </div>
        </body>
        </html>
        """, nickname, resetUrl, resetUrl, resetUrl);
    }

}
