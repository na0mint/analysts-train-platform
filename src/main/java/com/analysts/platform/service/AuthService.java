package com.analysts.platform.service;

import com.analysts.platform.dto.AuthResponse;
import com.analysts.platform.dto.LoginRequest;
import com.analysts.platform.dto.RegisterRequest;
import com.analysts.platform.exception.AppException;
import com.analysts.platform.model.User;
import com.analysts.platform.repository.UserRepository;
import com.analysts.platform.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;

@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    /**
     * Регистрирует нового пользователя и возвращает JWT-токен.
     *
     * @param req данные для регистрации (имя пользователя, email, пароль)
     * @return {@link AuthResponse} с токеном и данными пользователя
     * @throws AppException если email или имя пользователя уже заняты
     */
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.findByEmail(req.email()).isPresent()) {
            throw AppException.conflict("Пользователь с таким email уже существует");
        }
        if (userRepository.findByUsername(req.username()).isPresent()) {
            throw AppException.conflict("Пользователь с таким именем уже существует");
        }

        User user = new User();
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPasswordHash(BCrypt.hashpw(req.password(), BCrypt.gensalt()));
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new AuthResponse(token, user.getId(), user.getUsername());
    }

    /**
     * Выполняет вход по email и паролю, возвращает JWT-токен.
     *
     * @param req данные для входа (email, пароль)
     * @return {@link AuthResponse} с токеном и данными пользователя
     * @throws AppException если email не найден или пароль неверен
     */
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> AppException.unauthorized("Неверный email или пароль"));

        if (!BCrypt.checkpw(req.password(), user.getPasswordHash())) {
            throw AppException.unauthorized("Неверный email или пароль");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new AuthResponse(token, user.getId(), user.getUsername());
    }
}
