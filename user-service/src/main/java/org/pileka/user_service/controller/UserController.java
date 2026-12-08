package org.pileka.user_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.pileka.user_service.dto.user.CreateUpdateUserDTO;
import org.pileka.user_service.dto.user.ResponseUserDTO;
import org.pileka.user_service.model.Role;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Tag(name = "Users")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("${api.paths.users}")
public interface UserController {

    @Operation(summary = "Get a user by ID", description = "Self or ADMIN.")
    @GetMapping(path = "/{id}", produces = "application/json")
    ResponseUserDTO getUserById(@PathVariable long id);

    @Operation(summary = "List users", description = "ADMIN only. Paginated and sorted by username by default.")
    @GetMapping(path = "/", produces = "application/json")
    Page<ResponseUserDTO> getUsers(@ParameterObject @PageableDefault(size = 20, sort = "username") Pageable pageable);

    @Operation(summary = "Update a user", description = "Self or ADMIN.")
    @PutMapping(path = "/{id}", produces = "application/json")
    ResponseUserDTO updateUser(@PathVariable long id, @Valid @RequestBody CreateUpdateUserDTO updateDto);

    @Operation(summary = "Replace a user's roles", description = "ADMIN only.")
    @PutMapping(path = "/{id}/roles", produces = "application/json")
    ResponseUserDTO updateUserRoles(@PathVariable long id, @RequestBody Set<Role> roles);

    @Operation(summary = "Delete a user", description = "Self or ADMIN.")
    @DeleteMapping(path = "/{id}")
    ResponseUserDTO deleteUser(@PathVariable long id);
}
