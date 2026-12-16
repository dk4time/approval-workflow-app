package com.example.approval.controller;

import com.example.approval.dto.auth.*;
import com.example.approval.dto.common.ApiResponse;
import com.example.approval.dto.user.UserResponseDto;
import com.example.approval.mapper.DtoMapper;
import com.example.approval.model.User;
import com.example.approval.security.*;
import com.example.approval.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final AuthenticationManager manager;
    private final JwtService jwt;
    private final boolean secure;

    public AuthController(AuthService a, AuthenticationManager m, JwtService j,
            @Value("${app.cookie.secure:false}") boolean s) {
        auth = a;
        manager = m;
        jwt = j;
        secure = s;
    }

    @PostMapping("/register")
    @SecurityRequirement(name = "csrfToken")
    public ResponseEntity<ApiResponse<UserResponseDto>> register(@Valid @RequestBody RegisterRequestDto d) {
        User u = auth.register(d);
        return ResponseEntity.status(201).body(ApiResponse.success("Registration successful", DtoMapper.user(u)));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        return ResponseEntity.ok(ApiResponse.success("Service is up", Map.of("status", "UP")));
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken t) {
        return Map.of("headerName", t.getHeaderName(), "token", t.getToken());
    }

    @PostMapping("/login")
    @SecurityRequirement(name = "csrfToken")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(@Valid @RequestBody LoginRequestDto d) {
        var a = manager.authenticate(new UsernamePasswordAuthenticationToken(d.email(), d.password()));
        UserPrincipal p = (UserPrincipal) a.getPrincipal();
        String token = jwt.generateToken(p);
        ResponseCookie c = ResponseCookie.from("accessToken", token).httpOnly(true).secure(secure).sameSite("Lax")
                .path("/").maxAge(Duration.ofMillis(jwt.getExpirationMs())).build();
        LoginResponseDto body = new LoginResponseDto(DtoMapper.user(p.getUser()));
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, c.toString())
                .body(ApiResponse.success("Login successful", body));
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "csrfToken")
    public ResponseEntity<ApiResponse<String>> logout() {
        ResponseCookie c = ResponseCookie.from("accessToken", "").httpOnly(true).secure(secure).sameSite("Lax")
                .path("/").maxAge(Duration.ZERO).build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, c.toString())
                .body(ApiResponse.success("Logged out", "Access cookie cleared"));
    }
}
