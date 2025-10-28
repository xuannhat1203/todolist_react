package com.todo.service.Impl;

import com.todo.exception.InvalidCredentialsException;
import com.todo.exception.UserAlreadyExistsException;
import com.todo.model.User;
import com.todo.repository.UserRepository;
import com.todo.request.UserRequestLogin;
import com.todo.request.UserRequestRegister;
import com.todo.response.AuthResponse;
import com.todo.response.UserResponseRegister;
import com.todo.service.Interface.UserLogin;
import com.todo.security.jwt.JWTProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserLogin {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTProvider jwtProvider;
    private final AuthenticationManager authenticationManager;
    
    public UserServiceImpl(UserRepository userRepository, 
                          PasswordEncoder passwordEncoder, 
                          JWTProvider jwtProvider, 
                          AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.authenticationManager = authenticationManager;
    }
    
    @Override
    public AuthResponse login(UserRequestLogin userRequestLogin) {
        // Tìm user trong database
        User user = userRepository.findByUsername(userRequestLogin.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Tài khoản không tồn tại"));
        
        // Kiểm tra password
        boolean passwordMatches = passwordEncoder.matches(userRequestLogin.getPassword(), user.getPassword());
        if (!passwordMatches) {
            throw new InvalidCredentialsException("Mật khẩu không đúng");
        }
        
        // Tạo JWT token
        String token = jwtProvider.generateToken(userRequestLogin.getUsername());
        
        return new AuthResponse(
            token,
            "Bearer",
            userRequestLogin.getUsername(),
            "Đăng nhập thành công"
        );
    }

    @Override
    public UserResponseRegister register(UserRequestRegister userRequestRegister) {
        // Kiểm tra username đã tồn tại
        if (userRepository.existsByUsername(userRequestRegister.getUsername())) {
            throw new UserAlreadyExistsException("Username đã tồn tại");
        }
        
        // Kiểm tra email đã tồn tại
        if (userRepository.existsByEmail(userRequestRegister.getEmail())) {
            throw new UserAlreadyExistsException("Email đã tồn tại");
        }
        
        // Tạo user mới
        User user = new User();
        user.setUsername(userRequestRegister.getUsername());
        user.setEmail(userRequestRegister.getEmail());
        user.setPassword(passwordEncoder.encode(userRequestRegister.getPassword()));
        
        User savedUser = userRepository.save(user);
        
        return new UserResponseRegister(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            "Đăng ký thành công"
        );
    }
}
