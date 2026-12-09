package com.atn.demo.controller;

import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.atn.demo.domain.RefreshToken;
import com.atn.demo.domain.UserEntity;
import com.atn.demo.repository.RefreshTokenRepository;
import com.atn.demo.repository.UserRepository;
import com.atn.demo.service.JwtService;
import com.atn.demo.service.RefreshTokenService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	private final RefreshTokenRepository refreshTokenRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
			RefreshTokenService refreshTokenService, RefreshTokenRepository refreshTokenRepository,
			UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.refreshTokenService = refreshTokenService;
		this.refreshTokenRepository = refreshTokenRepository;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletResponse response) {
		Authentication auth = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));

		UserEntity user = (UserEntity) auth.getPrincipal();
		String accessToken = jwtService.generateToken(user);
		RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getUsername());

		addCookie(response, "jwt_token", accessToken, "/", 15 * 60);
		addCookie(response, "refresh_token", refreshToken.getToken(), "/api/auth", 7 * 24 * 60 * 60);

		return ResponseEntity.ok(Map.of("username", user.getUsername(), "roles", user.getRoles()));
	}

	@PostMapping("/refresh")
	public ResponseEntity<?> refreshToken(
			@CookieValue(name = "refresh_token", required = false) String requestRefreshToken,
			HttpServletResponse response) {

		if (requestRefreshToken == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token missing");
		}

		return refreshTokenRepository.findByToken(requestRefreshToken).map(refreshTokenService::verifyExpiration)
				.map(RefreshToken::getUser).map(user -> {
					String newAccessToken = jwtService.generateToken(user);
					// Rotate refresh token for added security
					RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getUsername());

					addCookie(response, "jwt_token", newAccessToken, "/", 15 * 60);
					addCookie(response, "refresh_token", newRefreshToken.getToken(), "/api/auth", 7 * 24 * 60 * 60);

					return ResponseEntity.ok(Map.of("message", "Token refreshed"));
				}).orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "Invalid refresh token")));
	}

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@CookieValue(name = "refresh_token", required = false) String refreshToken,
			HttpServletResponse response) {

		if (refreshToken != null) {
			refreshTokenService.deleteByToken(refreshToken);
		}
		addCookie(response, "jwt_token", "", "/", 0);
		addCookie(response, "refresh_token", "", "/api/auth", 0);
		return ResponseEntity.ok(Map.of("message", "Logged out"));
	}

	private void addCookie(HttpServletResponse response, String name, String value, String path, long maxAgeSeconds) {
		ResponseCookie cookie = ResponseCookie.from(name, value).httpOnly(true).secure(false) // Set to true in
																								// production (HTTPS)
				.path(path).maxAge(maxAgeSeconds).sameSite("Lax").build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
		if (request.username() == null || request.username().isBlank() || request.password() == null
				|| request.password().length() < 6) {
			return ResponseEntity.badRequest()
					.body(Map.of("message", "Username is required and password must be at least 6 characters."));
		}

		if (userRepository.existsByUsername(request.username())) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Username is already taken."));
		}

		UserEntity newUser = new UserEntity();
		newUser.setUsername(request.username().trim());
		newUser.setPassword(passwordEncoder.encode(request.password()));
		newUser.setRoles(Set.of("ROLE_USER")); // Default safe role

		userRepository.save(newUser);

		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "User registered successfully."));
	}

}

record LoginRequest(String username, String password) {
}

record RegisterRequest(String username, String password) {
}
