package com.example.bankcards.controller;

import com.example.bankcards.dto.AuthRequest;
import com.example.bankcards.dto.AuthResponse;
import com.example.bankcards.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthControllerTest {

    @Test
    void shouldReturnTokenFromService() {
        AuthService authService = new AuthService(null, null, null) {
            @Override
            public AuthResponse login(AuthRequest request) {
                return new AuthResponse("test-token");
            }
        };
        AuthController controller = new AuthController(authService);

        ResponseEntity<AuthResponse> response = controller.login(new AuthRequest("u", "p"));
        assertEquals("test-token", response.getBody().token());
    }
}
