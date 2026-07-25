package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.config.AppConfig;
import com.garena.helpdesk.service.EmailService;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.ejb.Stateless;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * Gui email qua JavaMail (SMTP). Mac dinh AppConfig.EMAIL_DEV_MODE = true => CHI log ra console,
 * khong gui that - tranh demo bi loi vi chua cau hinh SMTP/App Password/tuong lua truong hoc.
 * Doi EMAIL_DEV_MODE = false va dien SMTP_USERNAME/SMTP_APP_PASSWORD that khi trien khai that.
 */
@Stateless
public class EmailServiceImpl implements EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailServiceImpl.class.getName());

    @Override
    public void sendVerificationEmail(String toEmail, String fullName, String token) {
        String subject = "[Garena Helpdesk] Xac minh tai khoan";
        String body = "Xin chao " + fullName + ",\n\nMa xac minh cua ban: " + token
                + "\nMa co hieu luc trong " + AppConfig.EMAIL_VERIFICATION_EXPIRY_HOURS + " gio.";
        send(toEmail, subject, body);
    }

    @Override
    public void sendOtpEmail(String toEmail, String fullName, String otp) {
        String subject = "[Garena Helpdesk] Ma OTP khoi phuc mat khau";
        String body = "Xin chao " + fullName + ",\n\nMa OTP cua ban: " + otp
                + "\nMa co hieu luc trong " + AppConfig.OTP_EXPIRY_MINUTES + " phut.";
        send(toEmail, subject, body);
    }

    private void send(String toEmail, String subject, String body) {
        if (AppConfig.EMAIL_DEV_MODE) {
            LOGGER.info("[DEV_MODE EMAIL] to=" + toEmail + " subject=" + subject + " body=" + body);
            return;
        }
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", AppConfig.SMTP_HOST);
            props.put("mail.smtp.port", String.valueOf(AppConfig.SMTP_PORT));

            Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(AppConfig.SMTP_USERNAME, AppConfig.SMTP_APP_PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(AppConfig.SMTP_USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
        } catch (MessagingException e) {
            LOGGER.log(Level.WARNING, "Gui email that bai, fallback log console", e);
            LOGGER.info("[EMAIL FALLBACK] to=" + toEmail + " subject=" + subject + " body=" + body);
        }
    }
}
