package com.cv.service;

import com.cv.dto.LoginRequest;
import com.cv.dto.LoginResponse;
import com.cv.dto.RegisterRequest;
import com.cv.dto.RegisterResponse;
import com.cv.dto.UserDto;
import com.cv.entity.User;
import com.cv.repository.UserRepository;
import com.cv.security.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public RegisterResponse register(RegisterRequest request) {

        // 1. Check email tồn tại
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        // 2. Map DTO → Entity
        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setLocation(request.location());
        user.setAvatar(request.avatar());

        // 3. Mã hóa password
        user.setPassword(passwordEncoder.encode(request.password()));

        // 4. Save
        User savedUser = userRepository.save(user);

        // 5. Map Entity → Response DTO
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhone(),
                savedUser.getLocation(),
                savedUser.getAvatar());
    }

    public LoginResponse login(LoginRequest request) {

        // 1. Tìm user theo email
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        // 2. So sánh password (raw vs hash)
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // 3. Sinh JWT
        String token = jwtUtil.generateToken(user.getEmail());

        // 4. Tạo UserDto
        UserDto userDto = new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getLocation(),
                user.getAvatar());

        // 5. Trả response với user info và token
        return new LoginResponse(userDto, token);
    }
}
