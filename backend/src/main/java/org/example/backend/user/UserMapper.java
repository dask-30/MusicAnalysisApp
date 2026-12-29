package org.example.backend.user;

import org.example.backend.auth.model.RegisterRequestDto;
import org.example.backend.user.model.User;
import org.example.backend.user.model.dto.UserRequestDto;
import org.example.backend.user.model.dto.UserResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "passwordHash", source = "password")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User fromDto(UserRequestDto request);

    UserResponseDto toDto(User user);

    @Mapping(target = "passwordHash", source = "password")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "userRole", ignore = true)
    User fromRegisterDto(RegisterRequestDto request);
}
