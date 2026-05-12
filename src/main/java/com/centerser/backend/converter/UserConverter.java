package com.centerser.backend.converter;

import com.centerser.backend.entity.user.vo.UserPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.mapstruct.Mapping;

import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.dto.SaveUserDto;
import com.centerser.backend.entity.user.dto.UpdateUserDto;
import com.centerser.backend.entity.user.dto.UpdateProfileDto;
import com.centerser.backend.entity.user.vo.UserInfoVo;
import com.centerser.backend.entity.user.vo.UserVo;

/**
 * 用户转换器
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Mapper
public interface UserConverter {
    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    User toUser(SaveUserDto dto);

    @Mapping(target = "username", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    User toUser(UpdateUserDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "permissionCodes", ignore = true)
    User toUser(UpdateProfileDto dto);

    UserInfoVo toUserInfoVo(User user);

    UserVo toUserVo(User user);

    UserPageVo toUserPageVo(User user);
}
