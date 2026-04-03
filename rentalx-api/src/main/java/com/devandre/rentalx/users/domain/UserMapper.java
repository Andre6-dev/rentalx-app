package com.devandre.rentalx.users.domain;

import com.devandre.rentalx.users.domain.models.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface UserMapper {
  @Mapping(target = "name", expression = "java(fullName(entity))")
  @Mapping(target = "password", ignore = true)
  UserDto toUserDto(UserEntity entity);

  @Mapping(target = "name", expression = "java(fullName(entity))")
  UserDto toUserDtoWithPassword(UserEntity entity);

  default String fullName(UserEntity entity) {
    return (entity.getFirstName() + " " + entity.getLastName()).trim();
  }
}
