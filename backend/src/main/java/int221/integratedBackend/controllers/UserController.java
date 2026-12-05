package int221.integratedBackend.controllers;

import int221.integratedBackend.config.CookieProperties;
import int221.integratedBackend.dtos.request.AuthenticationRequest;
import int221.integratedBackend.dtos.request.ChangePasswordRequest;
import int221.integratedBackend.dtos.request.EmailVerificationRequest;
import int221.integratedBackend.dtos.request.ForgotPasswordRequest;
import int221.integratedBackend.dtos.request.ResetPasswordRequest;
import int221.integratedBackend.dtos.request.UserRegistrationRequest;
import int221.integratedBackend.dtos.response.AuthenticationResponse;
import int221.integratedBackend.dtos.response.RefreshTokenResponse;
import int221.integratedBackend.dtos.response.UserRegistrationResponse;
import int221.integratedBackend.entities.Users;
import int221.integratedBackend.services.UserService;
import int221.integratedBackend.utils.CookieUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v2/auth")
@Tag(name = "User Management", description = "User registration and email verification API")
public class UserController {

    private final UserService userService;
    private final ModelMapper modelMapper;
    private final CookieProperties cookieProperties;


    @Operation(summary = "Register new user", description = "Register a new user (buyer or seller) and send email verification")
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserRegistrationResponse> registerUser(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("nickName") String nickName,
            @RequestParam("fullName") String fullName,
            @RequestParam("userType") String userType,
            @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
            @RequestParam(value = "bankAccount", required = false) String bankAccount,
            @RequestParam(value = "bankName", required = false) String bankName,
            @RequestParam(value = "idCardNumber", required = false) String idCardNumber,
            @RequestParam(value = "nationalIdPhotoFront", required = false) MultipartFile nationalIdPhotoFront,
            @RequestParam(value = "nationalIdPhotoBack", required = false) MultipartFile nationalIdPhotoBack) {
        
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setEmail(email);
        request.setPassword(password);
        request.setNickName(nickName);
        request.setFullName(fullName);
        request.setUserType(userType);
        request.setPhoneNumber(phoneNumber);
        request.setBankAccount(bankAccount);
        request.setBankName(bankName);
        request.setIdCardNumber(idCardNumber);
        request.setNationalIdPhotoFront(nationalIdPhotoFront);
        request.setNationalIdPhotoBack(nationalIdPhotoBack);
        
        Users response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(modelMapper.map(response, UserRegistrationResponse.class));
    }

    @Operation(summary = "Verify email", description = "Verify user email using JWT token from verification link")
    @PostMapping("/verify-email")
    public ResponseEntity<UserRegistrationResponse> verifyEmail(@Valid @RequestBody EmailVerificationRequest request) {
        UserRegistrationResponse result = userService.verifyEmail(request.getToken());

        return ResponseEntity.status(HttpStatus.OK).body(result);
    }


    @Operation(summary = "Verify email via GET", description = "Verify user email using JWT token from URL parameter (for frontend redirects)")
    @GetMapping("/verify-email")
    public ResponseEntity<UserRegistrationResponse> verifyEmailGet(@RequestParam String token) {
        UserRegistrationResponse result = userService.verifyEmail(token);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @Operation(summary = "Authenticate user", description = "Authenticate user with email and password")
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticateUser(@Valid @RequestBody AuthenticationRequest request) {
        AuthenticationResponse response = userService.authenticateUser(request);

        ResponseCookie cookie = CookieUtil.refreshCookie(
                response.getRefreshToken(),
                cookieProperties.isSecure(),
                cookieProperties.getDomain()
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response
        );
    }

    @Operation(summary = "Request password reset", description = "Send password reset email if account exists")
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userService.requestPasswordReset(request);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Reset password", description = "Reset password using token from email")
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Change password", description = "Change password for the authenticated user")
    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        Long userId = (Long) httpRequest.getAttribute("userIdFromToken");
        userService.changePassword(userId, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refreshToken(
            @CookieValue(name = "refreshToken", required = true) String request) {
        RefreshTokenResponse response = userService.refreshToken(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @CookieValue(name = "refreshToken", required = false) String refreshToken
    ) {
        userService.logoutWithAccessToken(authHeader);

        ResponseCookie clear = CookieUtil.clearRefreshCookie(
                cookieProperties.isSecure(),
                cookieProperties.getDomain()
        );
        
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clear.toString())
                .build();
    }
}
