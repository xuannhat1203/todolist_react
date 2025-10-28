package com.todo.controller;

import com.todo.request.UserRequestLogin;
import com.todo.request.UserRequestRegister;
import com.todo.response.AuthResponse;
import com.todo.response.UserResponseRegister;
import com.todo.service.Interface.UserLogin;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserLogin userService;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRequestRegister userRequestRegister) {
        UserResponseRegister response = userService.register(userRequestRegister);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserRequestLogin userRequestLogin) {
        AuthResponse response = userService.login(userRequestLogin);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        return ResponseEntity.ok("User info endpoint - cần implement");
    }
    
    @GetMapping("/debug/users")
    public ResponseEntity<?> debugUsers() {
        return ResponseEntity.ok("Debug endpoint - cần implement");
    }
}
