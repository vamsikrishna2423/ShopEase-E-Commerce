
package com.shopease.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.shopease.dto.UserRegisterDTO;
import com.shopease.model.User;
import com.shopease.repo.UserRepository;
import com.shopease.dto.UserLoginDTO;
import com.shopease.service.JwtService;


@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,JwtService jwtService ) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public String registerUser(UserRegisterDTO userRegisterDTO) {

        if (userRepository.existsByEmail(userRegisterDTO.getEmail())) {
            return "Email already registered";
        }

        User user = new User();

        user.setName(userRegisterDTO.getName());
        user.setEmail(userRegisterDTO.getEmail());

        user.setPassword(
                passwordEncoder.encode(userRegisterDTO.getPassword())
        );

        user.setRole("CUSTOMER");

        userRepository.save(user);

        return "User registered successfully";
    }
    @Override
    public String loginUser(UserLoginDTO userLoginDTO) {

        User user = userRepository.findByEmail(userLoginDTO.getEmail());

        if (user == null) {
            return "Invalid email or password";
        }

        if (passwordEncoder.matches(userLoginDTO.getPassword(), user.getPassword())) {
            return jwtService.generateToken(user);
        }

        return "Invalid email or password";
    }
}
