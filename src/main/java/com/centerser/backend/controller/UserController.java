package com.centerser.backend.controller;

import cn.dev33.satoken.stp.StpUtil;

import com.centerser.backend.annotation.OperationLogAnnotation;
import com.centerser.backend.converter.UserConverter;
import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.entity.user.dto.SaveUserDto;
import com.centerser.backend.entity.user.dto.UpdatePermissionsRequest;
import com.centerser.backend.entity.user.dto.UpdateProfileDto;
import com.centerser.backend.entity.user.dto.UpdateUserDto;
import com.centerser.backend.entity.user.vo.UserInfoVo;
import com.centerser.backend.entity.user.vo.UserPageVo;
import com.centerser.backend.entity.user.vo.UserVo;
import com.centerser.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.*;

/**
 * 用户管理接口
 *
 * @author rbw
 * @since 2026-01-14
 */
@Tag(name = "用户管理", description = "用户管理接口")
@RestController
@RequestMapping("/users")

public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户列表
     *
     * @param current  当前页
     * @param size     每页大小
     * @param nickName 真实姓名
     * @return 用户列表
     */
    @OperationLogAnnotation(module = "用户管理", type = "分页查询用户列表", description = "分页查询用户列表")
    @Operation(summary = "用户列表", description = "分页查询用户列表")
    @GetMapping
    public ApiResult<Page<UserPageVo>> page(
            @Schema(description = "当前页") @RequestParam(value = "current", defaultValue = "1") Long current,
            @Schema(description = "每页大小") @RequestParam(value = "size", defaultValue = "10") Long size,
            @Schema(description = "用户名") @RequestParam(value = "username", required = false) String username,
            @Schema(description = "真实姓名") @RequestParam(value = "nickName", required = false) String nickName,
            @Schema(description = "用户类型：system/agent") @RequestParam(value = "type", required = false) UserType type) {
        Page<UserPageVo> page = userService.page(current, size, username,nickName, type);
        return ApiResult.success(page);
    }

    @OperationLogAnnotation(module = "用户管理", type = "查询代理用户下拉", description = "归属代理等场景：选项列表，keyword 匹配用户名")
    @Operation(summary = "代理用户选项列表", description = "下拉选项（label=username，value=id），仅 type=agent 且 status=normal；keyword 可选，模糊匹配用户名")
    @GetMapping("/options")
    public ApiResult<List<OptionVo>> userOptions(
            @Schema(description = "用户名关键字（模糊）") @RequestParam(value = "keyword", required = false) String keyword) {
        return ApiResult.success(userService.listUserOptions(keyword));
    }

    /**
     * 用户详情
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @OperationLogAnnotation(module = "用户管理", type = "根据ID查询用户信息", description = "根据ID查询用户信息")
    @Operation(summary = "用户详情", description = "根据ID查询用户信息")
    @GetMapping("{userId}")
    public ApiResult<UserVo> findUser(@Schema(description = "用户ID") @PathVariable("userId") Long userId) {
        User user = userService.findUser(userId);

        if (user == null) {
            return ApiResult.error("用户信息不存在");
        }

        UserVo response = UserConverter.INSTANCE.toUserVo(user);

        return ApiResult.success(response);
    }

    /**
     * 创建用户
     *
     * @param dto 创建用户请求实体
     * @return 是否成功
     */
    @Operation(summary = "创建用户", description = "创建新用户")
    @OperationLogAnnotation(module = "用户管理", type = "创建用户", description = "创建新用户")
    @PostMapping
    public ApiResult<Void> saveUser(@RequestBody @Valid SaveUserDto dto) {
        User oldUser = userService.getUserByUserName(dto.getUsername());
        if (oldUser != null) {
            return ApiResult.error("用户已存在");
        }
        User user = UserConverter.INSTANCE.toUser(dto);
        Boolean b = userService.saveUser(user);
        if (!b) {
            return ApiResult.error("用户信息保存失败");
        }
        return ApiResult.success();
    }

    /**
     * 更新用户
     *
     * @param dto 更新用户请求实体
     * @return 是否成功
     */
    @Operation(summary = "更新用户", description = "更新用户信息")
    @OperationLogAnnotation(module = "用户管理", type = "更新用户", description = "更新用户信息")
    @PutMapping
    public ApiResult<Void> updateUser(@RequestBody @Valid UpdateUserDto dto) {
        User oldUser = userService.findUser(dto.getId());
        if (oldUser == null) {
            return ApiResult.error("用户信息不存在");
        }
        User user = UserConverter.INSTANCE.toUser(dto);
        Boolean b = userService.updateUser(user);
        if (!b) {
            return ApiResult.error("用户信息更新失败");
        }
        return ApiResult.success();
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    @Operation(summary = "删除用户", description = "删除指定用户")
    @OperationLogAnnotation(module = "用户管理", type = "删除用户", description = "删除指定用户")
    @DeleteMapping("{userId}")
    public ApiResult<Void> deleteUser(@Schema(description = "用户ID") @PathVariable("userId") Long userId) {
        User oldUser = userService.findUser(userId);
        if (oldUser == null) {
            return ApiResult.error("用户信息不存在");
        }
        Boolean b = userService.deleteUser(userId);
        if (!b) {
            return ApiResult.error("用户信息删除失败");
        }
        return ApiResult.success();
    }

    /** ================================ 个人中心 ================================ */

    /**
     * 当前用户信息
     *
     * @return 当前用户信息
     */
    @Operation(summary = "当前用户信息", description = "获取当前登录用户的信息")
    @GetMapping("/info")
    public ApiResult<UserInfoVo> info() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.info(userId);
        if (user == null) {
            return ApiResult.error("用户信息不存在");
        }
        UserInfoVo response = UserConverter.INSTANCE.toUserInfoVo(user);
        return ApiResult.success(response);
    }

    /**
     * 更新个人资料
     *
     * @param dto 更新个人资料请求实体
     * @return 是否成功
     */
    @Operation(summary = "更新个人资料", description = "更新当前登录用户的个人资料")
    @PostMapping("/profile")
    public ApiResult<Void> updateProfile(@RequestBody @Valid UpdateProfileDto dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        User oldUser = userService.findUser(userId);
        if (oldUser == null) {
            return ApiResult.error("用户信息不存在");
        }
        User user = UserConverter.INSTANCE.toUser(dto);
        user.setId(userId);
        Boolean b = userService.updateUserProfile(user);
        if (!b) {
            return ApiResult.error("用户信息更新失败");
        }
        return ApiResult.success();
    }

    /**
     * 更新用户权限
     *
     * @param userId 用户ID
     * @param dto 更新权限请求实体
     * @return 是否成功
     */
    @Operation(summary = "更新用户权限", description = "更新指定用户的权限码列表（代理用户）")
    @OperationLogAnnotation(module = "用户管理", type = "更新用户权限", description = "更新指定用户的权限码列表")
    @PutMapping("{userId}/permissions")
    public ApiResult<Void> updatePermissions(
            @Schema(description = "用户ID") @PathVariable("userId") Long userId,
            @RequestBody @Valid UpdatePermissionsRequest dto) {
        User oldUser = userService.findUser(userId);
        if (oldUser == null) {
            return ApiResult.error("用户信息不存在");
        }
        Boolean b = userService.updateUserPermissions(userId, dto.getPermissionCodes());
        if (!b) {
            return ApiResult.error("权限更新失败");
        }
        return ApiResult.success();
    }
}
