package com.todo.service.Interface;

import com.todo.request.UserRequestLogin;
import com.todo.request.UserRequestRegister;
import com.todo.response.AuthResponse;
import com.todo.response.UserResponseRegister;

public interface UserLogin {
    AuthResponse login(UserRequestLogin userRequestLogin);
    UserResponseRegister register(UserRequestRegister userRequestRegister);
}
