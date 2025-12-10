package org.example.rideshare.controller;

import org.example.rideshare.model.User;
import org.example.rideshare.service.UserService;
import org.example.rideshare.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager manager;
    private final UserService service;
    private final JwtUtil jwt;

    public AuthController(AuthenticationManager m, UserService s, JwtUtil j) {
        this.manager = m; this.service = s; this.jwt = j;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return service.register(user.getUsername(), user.getPassword(), user.getRole());
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody AuthRequest req) {
        manager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        String role = service.loadUserByUsername(req.getUsername()).getAuthorities().iterator().next().getAuthority();
        String token = jwt.generateToken(req.getUsername(), role);
        return Map.of("token", token);
    }
}
