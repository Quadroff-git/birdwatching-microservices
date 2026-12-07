package org.pileka.user_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pileka.user_service.dto.security.LoginDTO;
import org.pileka.user_service.dto.security.TokenDTO;
import org.pileka.user_service.dto.user.CreateUpdateUserDTO;
import org.pileka.user_service.dto.user.ResponseUserDTO;
import org.pileka.user_service.mapper.UserMapper;
import org.pileka.user_service.model.Role;
import org.pileka.user_service.model.User;
import org.pileka.user_service.repository.UserRepository;
import org.pileka.birdwatching_security_commons.jwt.JWTProvider;
import org.pileka.user_service.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JWTProvider jwtProvider;

    @Override
    public ResponseUserDTO register(CreateUpdateUserDTO createDto) {
        log.info("Registering user: username='{}'", createDto.getUsername());
        ResponseUserDTO registered = userMapper.toDto(
                userRepository.save(
                        userMapper.toModel(createDto, passwordEncoder)
                )
        );
        log.info("User registered: id={} username='{}'", registered.getId(), registered.getUsername());
        return registered;
    }

    @Override
    public TokenDTO login(LoginDTO loginDto) {
        log.debug("Authenticating user: username='{}'", loginDto.getUsername());
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getUsername(),
                        loginDto.getPassword()
                )
        );

        User authenticatedUser = userRepository.findByUsername(auth.getName()).get();
        log.info("Login successful: username='{}' id={}",
                authenticatedUser.getUsername(), authenticatedUser.getId());

        return new TokenDTO(
                jwtProvider.generateBearerToken(
                    authenticatedUser.getId().toString(),
                    authenticatedUser.getRoles()
                            .stream()
                            .map(Role::name)
                            .collect(Collectors.toSet())
                ),
                jwtProvider.getBearerTokenExpiration()
        );
    }
}
