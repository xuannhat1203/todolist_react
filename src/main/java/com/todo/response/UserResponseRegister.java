package com.todo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseRegister {
    private Long id;
    private String username;
    private String email;
    private String message;
}
