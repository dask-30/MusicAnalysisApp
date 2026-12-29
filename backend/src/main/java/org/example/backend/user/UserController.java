package org.example.backend.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.example.backend.user.model.dto.ChangePasswordRequestDto;
import org.example.backend.user.model.dto.UpdateProfileRequestDto;
import org.example.backend.user.model.dto.UserResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ResponseStatus;

@Tag(name = "User")
@RestController
@RequestMapping(path = "/api/users", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Operation(summary = "Get a user")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(
            @PathVariable @Positive(message = "Id must be greater than 0!") Long id) {
        return ResponseEntity.ok(userMapper.toDto(userService.getUser(id)));
    }

    @Operation(summary = "Delete a user")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable @Positive(message = "Id must be greater than 0!") Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Change password")
    @ApiResponse(responseCode = "400", description = "Wrong old password or invalid new one", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/{id}/password")
    public void changePassword(
            @PathVariable @Positive(message = "Id must be greater than 0!") Long id,
            @RequestBody @Valid ChangePasswordRequestDto dto) {
        userService.changePassword(id, dto.oldPassword(), dto.newPassword());
    }

    @Operation(summary = "Update own profile")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @PatchMapping("/{id}")
    public UserResponseDto updateProfile(
            @PathVariable @Positive Long id, @RequestBody @Valid UpdateProfileRequestDto dto) {
        return userMapper.toDto(userService.updateProfile(id, dto.username(), dto.email()));
    }
}
