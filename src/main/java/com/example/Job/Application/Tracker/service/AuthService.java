package com.example.Job.Application.Tracker.service;


import com.example.Job.Application.Tracker.dto.AuthResponse;
import com.example.Job.Application.Tracker.dto.LoginRequest;
import com.example.Job.Application.Tracker.dto.RegisterRequest;
import com.example.Job.Application.Tracker.entity.User;
import com.example.Job.Application.Tracker.enums.Role;
import com.example.Job.Application.Tracker.exception.ResourceNotFoundExceptions;
import com.example.Job.Application.Tracker.repository.UserRepository;
import com.example.Job.Application.Tracker.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;


    public AuthResponse register(RegisterRequest request)
    {
        if(userRepository.existsByEmail(request.getEmail()))
        {
            throw new RuntimeException("Email already registered! " +
                    "Please use a different email.");
        }

        User user=User.builder()
                        .name(request.getName())
                                .email(request.getEmail())
                                        .role(Role.ROLE_USER)
                .phoneNumber(request.getPhoneNumber())
                                                .password(passwordEncoder.encode(request.getPassword()))

                .build();

        userRepository.save(user);

        UserDetails  userDetails=userDetailsService.loadUserByUsername(user.getEmail());
        String token=jwtUtil.generateToken(userDetails);

        return AuthResponse.builder().
                token(token)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .phoneNumber(request.getPhoneNumber())
                .message("Registration successful!")
                .build();


    }

    public AuthResponse login(LoginRequest request)
    {
        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

        }
        catch (BadCredentialsException e) {
            throw new RuntimeException(
                    "Invalid email or password!");
        }

        // Step 2: Load user from DB
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundExceptions(
                                "User not found"));

        // Step 3: Generate token
        UserDetails userDetails = userDetailsService
                .loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        // Step 4: Return response
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .phoneNumber(user.getPhoneNumber())
                .message("Login successful!")
                .build();
    }
}
