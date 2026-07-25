package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.config.AppConfig;
import com.garena.helpdesk.dao.EmailVerificationTokenDao;
import com.garena.helpdesk.dao.PasswordResetTokenDao;
import com.garena.helpdesk.dao.UserDao;
import com.garena.helpdesk.entity.EmailVerificationToken;
import com.garena.helpdesk.entity.PasswordResetToken;
import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.entity.UserStatus;
import com.garena.helpdesk.exception.ConflictException;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.exception.ValidationException;
import com.garena.helpdesk.service.AuthService;
import com.garena.helpdesk.service.EmailService;
import com.garena.helpdesk.service.WalletService;
import com.garena.helpdesk.util.PasswordUtil;
import com.garena.helpdesk.util.TokenUtil;
import com.garena.helpdesk.util.ValidationUtil;
import java.time.LocalDateTime;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
public class AuthServiceImpl implements AuthService {

    @EJB private UserDao userDao;
    @EJB private EmailVerificationTokenDao emailTokenDao;
    @EJB private PasswordResetTokenDao resetTokenDao;
    @EJB private EmailService emailService;
    @EJB private WalletService walletService;

    @Override
    public User register(String email, String rawPassword, String fullName) {
        if (!ValidationUtil.isValidEmail(email)) throw new ValidationException("Email khong hop le");
        if (!ValidationUtil.isStrongPassword(rawPassword))
            throw new ValidationException("Mat khau toi thieu 8 ky tu, gom chu va so");
        if (userDao.findByEmail(email).isPresent())
            throw new ConflictException("Email da duoc dang ky");

        User user = User.builder()
                .email(email)
                .passwordHash(PasswordUtil.hash(rawPassword))
                .fullName(fullName)
                .role(Role.USER)
                .status(UserStatus.PENDING_VERIFICATION)
                .build();
        userDao.save(user);
        walletService.ensureWalletExists(user.getId());

        String token = TokenUtil.randomToken();
        emailTokenDao.save(EmailVerificationToken.builder()
                .user(user)
                .token(token)
                .expiresAt(LocalDateTime.now().plusHours(AppConfig.EMAIL_VERIFICATION_EXPIRY_HOURS))
                .build());

        emailService.sendVerificationEmail(email, fullName, token);
        return user;
    }

    @Override
    public void verifyEmail(String token) {
        EmailVerificationToken evt = emailTokenDao.findByToken(token)
                .orElseThrow(() -> new NotFoundException("Ma xac minh khong hop le"));
        if (evt.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new ValidationException("Ma xac minh da het han");
        if (evt.getVerifiedAt() != null)
            return; // da xac minh roi, khong loi

        evt.setVerifiedAt(LocalDateTime.now());
        emailTokenDao.update(evt);

        User user = evt.getUser();
        user.setStatus(UserStatus.ACTIVE);
        userDao.update(user);
    }

    @Override
    public User login(String email, String rawPassword) {
        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Email hoac mat khau khong dung"));
        if (!PasswordUtil.matches(rawPassword, user.getPasswordHash()))
            throw new UnauthorizedException("Email hoac mat khau khong dung");
        if (user.getStatus() == UserStatus.BANNED || user.getStatus() == UserStatus.LOCKED)
            throw new UnauthorizedException("Tai khoan da bi khoa/cam - vui long lien he Admin");
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION)
            throw new UnauthorizedException("Tai khoan chua xac minh email");
        return user;
    }

    @Override
    public void forgotPassword(String email) {
        User user = userDao.findByEmail(email).orElse(null);
        if (user == null) return; // khong tiet lo email co ton tai hay khong (chong do tim tai khoan)

        String otp = TokenUtil.randomOtp();
        String token = TokenUtil.randomToken();
        resetTokenDao.save(PasswordResetToken.builder()
                .user(user)
                .otpCode(otp)
                .token(token)
                .expiresAt(LocalDateTime.now().plusMinutes(AppConfig.OTP_EXPIRY_MINUTES))
                .build());

        emailService.sendOtpEmail(email, user.getFullName(), otp);
    }

    @Override
    public String verifyOtp(String email, String otp) {
        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Tai khoan khong ton tai"));
        PasswordResetToken prt = resetTokenDao.findLatestValidByUserAndOtp(user.getId(), otp)
                .orElseThrow(() -> new ValidationException("OTP khong dung hoac da het han"));
        return prt.getToken();
    }

    @Override
    public void resetPassword(String resetToken, String newPassword) {
        if (!ValidationUtil.isStrongPassword(newPassword))
            throw new ValidationException("Mat khau toi thieu 8 ky tu, gom chu va so");

        PasswordResetToken prt = resetTokenDao.findByToken(resetToken)
                .orElseThrow(() -> new NotFoundException("Token khong hop le"));
        if (prt.getUsedAt() != null) throw new ValidationException("Token da duoc su dung");
        if (prt.getExpiresAt().isBefore(LocalDateTime.now())) throw new ValidationException("Token da het han");

        User user = prt.getUser();
        user.setPasswordHash(PasswordUtil.hash(newPassword));
        userDao.update(user);

        prt.setUsedAt(LocalDateTime.now());
        resetTokenDao.update(prt);
    }
}
