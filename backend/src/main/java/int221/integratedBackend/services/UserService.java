package int221.integratedBackend.services;

import int221.integratedBackend.dtos.request.AuthenticationRequest;
import int221.integratedBackend.dtos.request.ChangePasswordRequest;
import int221.integratedBackend.dtos.request.ForgotPasswordRequest;
import int221.integratedBackend.dtos.request.ResetPasswordRequest;
import int221.integratedBackend.dtos.request.UpdateUserProfileRequest;
import int221.integratedBackend.dtos.request.UserRegistrationRequest;
import int221.integratedBackend.dtos.response.*;
import int221.integratedBackend.entities.PasswordResetToken;
import int221.integratedBackend.entities.Users;
import int221.integratedBackend.enums.UserStatus;
import int221.integratedBackend.enums.UserTypes;
import int221.integratedBackend.exceptions.*;
import int221.integratedBackend.repositories.PasswordResetTokenRepository;
import int221.integratedBackend.repositories.UsersRepository;
import int221.integratedBackend.utils.JwtUtil;
import jakarta.validation.Validator;
import jakarta.validation.Validation;
import jakarta.validation.ConstraintViolation;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
 
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class UserService {

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    private final ModelMapper modelMapper;
    private final UsersRepository usersRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    @Value("${jwt.password-reset.expiration:3600000}")
    private Long passwordResetExpiration;

    private static final int PASSWORD_RESET_REQUEST_LIMIT = 3;
    private static final long PASSWORD_RESET_WINDOW_MINUTES = 15;

    public Object getUserProfileById(Long pathUserId, Long tokenUserId) {
        if (!pathUserId.equals(tokenUserId)) {
            throw new ForbiddenException("User id not matched with id in access token");
        }

        Users user = usersRepository.findById(pathUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("User is not active");
        }

        if (user.getUserType() == UserTypes.SELLER) {
            return modelMapper.map(user, SellerProfileResponse.class);
        } else {
            return modelMapper.map(user, BuyerProfileResponse.class);
        }
    }

    @Transactional
    public Object updateUserProfile(Long pathUserId, Long tokenUserId, UpdateUserProfileRequest request) {
        if (!pathUserId.equals(tokenUserId)) {
            throw new ForbiddenException("User id not matched with id in access token");
        }

        Users user = usersRepository.findById(pathUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("User is not active");
        }

        // Apply allowed updates
        if (request.getNickName() != null) {
            user.setNickName(request.getNickName());
        }
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        Users updated = usersRepository.save(user);

        if (updated.getUserType() == UserTypes.SELLER) {
            return modelMapper.map(updated, SellerProfileResponse.class);
        } else {
            return modelMapper.map(updated, BuyerProfileResponse.class);
        }
    }

    @Transactional
    public Users registerUser(UserRegistrationRequest request) {
        try {
            Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
            Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                StringBuilder errorMessage = new StringBuilder();
                for (ConstraintViolation<UserRegistrationRequest> violation : violations) {
                    errorMessage.append(violation.getMessage());
                }
                throw new BadRequestException(errorMessage.toString());
            }
            
            if (usersRepository.findByEmail(request.getEmail()) != null) {
                throw new CreateFailedException("Email already registered");
            }

            Users user = new Users();
            user.setEmail(request.getEmail());
            user.setNickName(request.getNickName());
            user.setFullName(request.getFullName());
            user.setUserType(UserTypes.valueOf(request.getUserType()));

            String encryptedPassword = passwordEncoder.encode(request.getPassword());
            user.setPassword(encryptedPassword);

            if ("SELLER".equals(request.getUserType())) {
                if (request.getPhoneNumber() == null || request.getBankAccount() == null ||
                    request.getBankName() == null || request.getIdCardNumber() == null ||
                    request.getNationalIdPhotoFront() == null || request.getNationalIdPhotoBack() == null) {
                    throw new MissingRequestBodyException("Missing required fields for seller registration");
                }

                user.setPhoneNumber(request.getPhoneNumber());
                user.setBankAccount(request.getBankAccount());
                user.setBankName(request.getBankName());
                user.setIdCardNumber(request.getIdCardNumber());

                if (request.getNationalIdPhotoFront() != null) {
                    byte[] frontPhotoBytes = saveNationalIdPhoto(request.getNationalIdPhotoFront());
                    user.setNationalIdPhotoFront(frontPhotoBytes);
                }

                if (request.getNationalIdPhotoBack() != null) {
                    byte[] backPhotoBytes = saveNationalIdPhoto(request.getNationalIdPhotoBack());
                    user.setNationalIdPhotoBack(backPhotoBytes);
                }
            }

            Users savedUser = usersRepository.save(user);

            String verificationToken = jwtUtil.generateEmailVerificationToken(savedUser.getEmail(), savedUser.getId());
            savedUser.setLatestVerificationToken(verificationToken);
            usersRepository.save(savedUser);

            CompletableFuture.runAsync(() -> {
                emailService.sendEmailVerification(savedUser.getEmail(), verificationToken, savedUser.getNickName());
            });

            return savedUser;

        } catch (Exception e) {
            throw new CreateFailedException("User registration failed: " + e.getMessage());
        }
    }

    private byte[] saveNationalIdPhoto(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        return file.getBytes();
    }

    @Transactional
    public UserRegistrationResponse verifyEmail(String token) {
        if (!jwtUtil.isEmailVerificationToken(token) || jwtUtil.isTokenExpired(token)) {
            throw new EmailVerificationException(
                    "An error occurred, or the verification link has expired. Please request a new verification email."
            );
        }

        String email = jwtUtil.getEmailFromToken(token);
        Long userId = jwtUtil.getUserIdFromToken(token);

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (UserStatus.ACTIVE.equals(user.getIsActive())) {
            throw new ConflictException("This email is already verified");
        }

        if (user.getLatestVerificationToken() == null || !token.equals(user.getLatestVerificationToken())) {
            throw new EmailVerificationException(
                    "An error occurred, or the verification link has expired. Please request a new verification email."
            );
        }

        if (!user.getEmail().equals(email)) {
            throw new EmailVerificationException("Email mismatch. Please check the verification link.");
        }

        user.setIsActive(UserStatus.ACTIVE);
        user.setLatestVerificationToken(null);
        usersRepository.save(user);

        return modelMapper.map(user, UserRegistrationResponse.class);
    }   


    @Transactional
    public void resendVerificationEmail(Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getIsActive() == UserStatus.ACTIVE) {
            throw new CreateFailedException("This email is already verified");
        }

        String verificationToken = jwtUtil.generateEmailVerificationToken(user.getEmail(), user.getId());
        user.setLatestVerificationToken(verificationToken);
        usersRepository.save(user);

        emailService.sendEmailVerification(user.getEmail(), verificationToken, user.getNickName());
    }

    public AuthenticationResponse authenticateUser(AuthenticationRequest request) {
        Users user = usersRepository.findByEmail(request.getEmail());
        
        if (user == null) {
            throw new UnauthorizedException("Email or Password is incorrect.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Email or Password is incorrect.");
        }

        if (user.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("You need to activate your account before signing in.");
        }

        String accessToken = jwtUtil.generateAccessToken(
            user.getEmail(), 
            user.getId(), 
            user.getNickName(), 
            user.getUserType().toString()
        );

        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail(), user.getId());

        AuthenticationResponse response = new AuthenticationResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);

        return response;
    }

    public RefreshTokenResponse refreshToken(String refreshToken) {
        if (!jwtUtil.isRefreshToken(refreshToken) || jwtUtil.isTokenExpired(refreshToken)) {
            throw new UnauthorizedException("Invalid refresh token.");
        }
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (!user.getEmail().equals(jwtUtil.getEmailFromToken(refreshToken))) {
            throw new UnauthorizedException("Invalid refresh token.");
        }

        if (!UserStatus.ACTIVE.equals(user.getIsActive())) {
            throw new ForbiddenException("You need to activate your account before signing in.");
        }

        String newAccessToken = jwtUtil.generateAccessToken(
                user.getEmail(),
                user.getId(),
                user.getNickName(),
                user.getUserType().toString()
        );

        RefreshTokenResponse response = new RefreshTokenResponse();
        response.setAccessToken(newAccessToken);

        return response;
    }

    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String email = request.getEmail() != null ? request.getEmail().trim() : "";
        Users user = usersRepository.findByEmail(email);

        if (user == null) {
            // Avoid leaking account existence details
            return;
        }

        if (!UserStatus.ACTIVE.equals(user.getIsActive())) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(PASSWORD_RESET_WINDOW_MINUTES);

        long recentRequests = passwordResetTokenRepository.countByUserAndCreatedOnAfter(user, windowStart);
        if (recentRequests >= PASSWORD_RESET_REQUEST_LIMIT) {
            throw new TooManyRequestsException("You have requested password reset too many times. Please try again later.");
        }

        List<PasswordResetToken> activeTokens = passwordResetTokenRepository.findByUserAndConsumedAtIsNull(user);
        if (!activeTokens.isEmpty()) {
            for (PasswordResetToken token : activeTokens) {
                if (!token.isConsumed()) {
                    token.markConsumed(now);
                }
            }
            passwordResetTokenRepository.saveAll(activeTokens);
        }

        String token = jwtUtil.generatePasswordResetToken(user.getEmail(), user.getId());
        PasswordResetToken passwordResetToken = new PasswordResetToken();
        passwordResetToken.setToken(token);
        passwordResetToken.setUser(user);
        passwordResetToken.setCreatedOn(now);
        passwordResetToken.setExpiresAt(now.plus(Duration.ofMillis(passwordResetExpiration)));
        passwordResetTokenRepository.save(passwordResetToken);

        emailService.sendPasswordResetEmail(user.getEmail(), token, user.getNickName());
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String tokenValue = request.getToken();

        if (!jwtUtil.isPasswordResetToken(tokenValue) || jwtUtil.isTokenExpired(tokenValue)) {
            throw new UnauthorizedException("Invalid or expired reset token.");
        }

        PasswordResetToken token = passwordResetTokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new UnauthorizedException("Invalid or expired reset token."));

        LocalDateTime now = LocalDateTime.now();

        if (token.isConsumed() || token.isExpired(now)) {
            throw new UnauthorizedException("Invalid or expired reset token.");
        }

        Users user = token.getUser();

        Long userIdFromJwt = jwtUtil.getUserIdFromToken(tokenValue);
        if (!user.getId().equals(userIdFromJwt)) {
            throw new UnauthorizedException("Invalid or expired reset token.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirmation do not match.");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BadRequestException("New password must be different from current password.");
        }

        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        user.setPassword(encodedPassword);
        usersRepository.save(user);

        token.markConsumed(now);
        passwordResetTokenRepository.save(token);

        List<PasswordResetToken> otherTokens = passwordResetTokenRepository.findByUserAndConsumedAtIsNull(user);
        if (!otherTokens.isEmpty()) {
            for (PasswordResetToken other : otherTokens) {
                other.markConsumed(now);
            }
            passwordResetTokenRepository.saveAll(otherTokens);
        }
    }

    @Transactional
    public void changePassword(Long tokenUserId, ChangePasswordRequest request) {
        if (tokenUserId == null) {
            throw new UnauthorizedException("Invalid token");
        }

        Users user = usersRepository.findById(tokenUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!UserStatus.ACTIVE.equals(user.getIsActive())) {
            throw new ForbiddenException("You need to activate your account before changing password.");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new UnauthorizedException("Current password is incorrect.");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BadRequestException("New password and confirmation do not match.");
        }

        if (request.getNewPassword().equals(request.getCurrentPassword())) {
            throw new BadRequestException("New password must be different from current password.");
        }

        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        user.setPassword(encodedPassword);
        usersRepository.save(user);
    }

    public void logoutWithAccessToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BadRequestException("No access token");
        }
        String token = authHeader.substring("Bearer ".length());

        if (!jwtUtil.isAccessToken(token) || jwtUtil.isTokenExpired(token)) {
            throw new BadRequestException("Invalid token");
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        String email = jwtUtil.getEmailFromToken(token);

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (!email.equals(user.getEmail())) {
            throw new BadRequestException("Invalid token");
        }

        if (user.getIsActive() != UserStatus.ACTIVE) {
            throw new ForbiddenException("User is not active");
        }
    }

}
