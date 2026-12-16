package org.example.backend.auth;

import jakarta.validation.Valid;
import org.example.backend.auth.model.LoginRequestDto;
import org.example.backend.auth.model.LoginResponseDto;
import org.example.backend.auth.model.LoginResult;
import org.example.backend.auth.model.RegisterRequestDto;
import org.example.backend.user.UserMapper;
import org.example.backend.user.model.User;
import org.example.backend.user.model.UserResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    public AuthController(AuthService authService, UserMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        LoginResult result = authService.login(dto.identifier(), dto.password());
        return ResponseEntity.ok(new LoginResponseDto(result.token(), result.userId()));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody RegisterRequestDto dto) {
        User user = authService.register(userMapper.fromRegisterDto(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toDto(user));
    }
}
