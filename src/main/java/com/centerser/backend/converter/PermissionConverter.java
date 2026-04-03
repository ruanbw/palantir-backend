package com.centerser.backend.converter;

import java.util.List;

import com.centerser.backend.entity.permission.vo.PermissionTreeVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.mapstruct.Mapping;

import com.centerser.backend.entity.permission.Permission;
import com.centerser.backend.entity.permission.dto.SavePermissionDto;
import com.centerser.backend.entity.permission.dto.UpdatePermissionDto;

/**
 * 权限转换器
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Mapper
public interface PermissionConverter {
    PermissionConverter INSTANCE = Mappers.getMapper(PermissionConverter.class);

    @Mapping(target = "children", ignore = true)
    PermissionTreeVo toPermissionInfo(Permission permission);

    List<PermissionTreeVo> toPermissionTree(List<Permission> permissions);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Permission toPermission(SavePermissionDto dto);

    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    Permission toPermission(UpdatePermissionDto dto);
}
