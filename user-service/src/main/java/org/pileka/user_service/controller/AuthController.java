package org.pileka.user_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.pileka.user_service.dto.security.LoginDTO;
import org.pileka.user_service.dto.security.TokenDTO;
import org.pileka.user_service.dto.user.CreateUpdateUserDTO;
import org.pileka.user_service.dto.user.ResponseUserDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Authentication")
@RequestMapping("${api.paths.auth}")
public interface AuthController {

    @Operation(summary = "Register a new user")
    @PostMapping("/register")
    ResponseUserDTO register(@Valid @RequestBody CreateUpdateUserDTO createDto);

    @Operation(summary = "Log in and obtain a JWT")
    @PostMapping("/login")
    TokenDTO login(@Valid @RequestBody LoginDTO loginDTO);

}
