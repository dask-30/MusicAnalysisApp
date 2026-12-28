package org.example.backend.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.ResponseStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.example.backend.user.model.User;
import org.example.backend.user.model.UserRequestDto;
import org.example.backend.user.model.UserResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "List users")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    @GetMapping
    public ResponseEntity<Page<UserResponseDto>> getUsers(
            @RequestParam(defaultValue = "0") @PositiveOrZero(message = "Page number must be greater or equal to 0!")
            int pageNumber,
            @RequestParam(defaultValue = "10") @Positive(message = "Page size must be greater than 0!") int pageSize) {
        return ResponseEntity.ok(userService.getUsers(pageNumber, pageSize).map(userMapper::toDto));
    }

    @Operation(summary = "Get a user")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable @Positive(message = "Id must be greater than 0!") Long id) {
        return ResponseEntity.ok(userMapper.toDto(userService.getUser(id)));
    }

    @Operation(summary = "Create a user")
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@RequestBody @Valid UserRequestDto dto) {
        User user = userService.addUser(userMapper.fromDto(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toDto(user));
    }

    @Operation(summary = "Update a user")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @RequestBody @Valid UserRequestDto dto, @PathVariable @Positive(message = "Id must be greater than 0!") Long id) {
        User user = userService.updateUser(id, userMapper.fromDto(dto));
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @Operation(summary = "Delete a user")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable @Positive(message = "Id must be greater than 0!") Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
