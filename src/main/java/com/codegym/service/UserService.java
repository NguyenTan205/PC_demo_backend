package com.codegym.service;

import com.codegym.repository.UserRepository;
import com.codegym.model.User;
import com.codegym.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Đăng ký user mới
    public Map<String, Object> register(User user) {
        Map<String, Object> response = new HashMap<>();

        if (userRepository.existsByUsername(user.getUsername())) {
            response.put("success", false);
            response.put("message", "Username đã tồn tại");
            return response;
        }

        // ✅ Nếu nickname trống → dùng họ + tên
        if (user.getNickname() == null || user.getNickname().isBlank()) {
            user.setNickname(user.getFirstName() + " " + user.getLastName());
        }

        // ✅ Mã hóa mật khẩu
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);
        savedUser.setPassword(null);

        response.put("success", true);
        response.put("message", "Đăng ký thành công");
        response.put("data", savedUser);
        return response;
    }

    // Đăng nhập với JWT
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> response = new HashMap<>();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "Username hoặc password không đúng");
            return response;
        }

        String token = jwtUtil.generateToken(user.getUsername());
        user.setPassword(null);

        response.put("success", true);
        response.put("message", "Đăng nhập thành công");
        response.put("token", token);
        response.put("data", user);
        return response;
    }

    // Kiểm tra username tồn tại
    public boolean checkUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    // Lấy danh sách users
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        users.forEach(user -> user.setPassword(null));
        return users;
    }

    // Lấy thông tin user từ token
    public Map<String, Object> getUserFromToken(String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!jwtUtil.validateToken(token)) {
                response.put("success", false);
                response.put("message", "Token không hợp lệ");
                return response;
            }

            String username = jwtUtil.getUsernameFromToken(token);
            User user = userRepository.findByUsername(username).orElse(null);

            if (user == null) {
                response.put("success", false);
                response.put("message", "User không tồn tại");
                return response;
            }

            user.setPassword(null);
            response.put("success", true);
            response.put("data", user);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi xử lý token: " + e.getMessage());
        }
        return response;
    }
}
