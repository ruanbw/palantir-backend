package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.entity.user.vo.UserPageVo;

import java.util.List;

/**
 * 用户服务
 * @author rbw
 * @since 2026-01-14
 */
public interface UserService extends IService<User> {

    /**
     * 分页查询用户列表
     * @param current 当前页
     * @param size 每页条数
     * @param nickName 昵称
     * @param type 用户类型（可选）
     * @return 用户列表
     */
    Page<UserPageVo> page(Long current, Long size,String username, String nickName, UserType type);

    /**
     * 查询用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User findUser(Long userId);

    /**
     * 保存用户信息
     * @param user 用户信息
     * @return 是否保存成功
     */
    Boolean saveUser(User user);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 用户信息
     */
    Boolean updateUserProfile(User user);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 是否更新成功
     */
    Boolean updateUser(User user);

    /**
     * 删除用户信息
     * @param userId 用户ID
     * @return 是否删除成功
     */
    Boolean deleteUser(Long userId);

    /**
     * 查询用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User info(Long userId);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUserName(String username);

    /**
     * 是否可作为会员归属代理：存在且状态为 normal
     */
    boolean isValidAgentUserId(Long userId);

    /**
     * 系统用户下拉（归属代理等），仅 normal；keyword 模糊匹配 username
     */
    List<OptionVo> listUserOptions(String keyword);

    /**
     * 插入简单注册用户(未加密密码)
     * @param username 用户名
     * @param password 密码
     */
    Boolean insertSimpleSignUp(String username, String password);

    /**
     * 更新用户权限
     * @param userId 用户ID
     * @param permissionCodes 权限码列表
     * @return 是否更新成功
     */
    Boolean updateUserPermissions(Long userId, List<String> permissionCodes);
}
