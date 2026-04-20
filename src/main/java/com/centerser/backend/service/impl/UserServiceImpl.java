package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.centerser.backend.converter.UserConverter;
import com.centerser.backend.entity.common.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.mapper.UserMapper;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.user.User;
import com.centerser.backend.entity.user.UserStatus;
import com.centerser.backend.entity.user.UserType;
import com.centerser.backend.entity.user.vo.UserPageVo;
import com.centerser.backend.service.UserService;
import com.centerser.backend.utils.EncryptionUtil;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 条件构造器
     * @param nickName 昵称
     * @return 条件构造器
     */
    private QueryWrapper<User> setupQueryWrapper(String username,String nickName, UserType type) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();

        queryWrapper.orderByDesc("create_at");

        queryWrapper.like(StringUtils.isNotBlank(username), "username", username);
        queryWrapper.like(StringUtils.isNotBlank(nickName), "nick_name", nickName);
        if(type !=null){
            queryWrapper.eq( "type", type.getValue());
        }

        return queryWrapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveUser(User user) {
        registerBefore(user);
        applyDefaultsForCreate(user);
        return this.save(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUser(User user) {
        if (StringUtils.isNotBlank(user.getPassword())) {
            registerBefore(user);
        }
        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUserProfile(User user) {
        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteUser(Long userId) {
        return this.removeById(userId);
    }

    @Override
    public User findUser(Long userId) {
        return this.getById(userId);
    }

    @Override
    public User info(Long userId) {
        return this.query().eq("id", userId).one();
    }

    @Override
    public User getUserByUserName(String username) {
        return this.query().eq("username", username).one();
    }

    @Override
    public boolean isValidAgentUserId(Long userId) {
        if (userId == null) {
            return false;
        }
        User user = this.getById(userId);
        return user != null && UserStatus.normal.equals(user.getStatus()) && UserType.agent.equals(user.getType());
    }

    @Override
    public List<OptionVo> listUserOptions(String keyword) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("type", UserType.agent.getValue());
        qw.eq("status", UserStatus.normal.getValue());
        qw.like(StringUtils.isNotBlank(keyword), "username", keyword);
        qw.orderByDesc("create_at");
        qw.last("LIMIT 500");
        return this.list(qw).stream().map(u -> {
            OptionVo vo = new OptionVo();
            vo.setLabel(u.getUsername());
            vo.setValue(u.getId());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Page<UserPageVo> page(Long current, Long size,String username, String nickName, UserType type) {
        Page<User> pageParams = new Page<>(current, size);

        QueryWrapper<User> queryWrapper = setupQueryWrapper(username,nickName, type);

        Page<User> userPage = this.page(pageParams, queryWrapper);

        List<UserPageVo> records = userPage.getRecords().stream()
                .map(UserConverter.INSTANCE::toUserPageVo)
                .collect(Collectors.toList());

        return new Page<UserPageVo>(records, userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertSimpleSignUp(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        registerBefore(user);
        applyDefaultsForCreate(user);
        return this.save(user);
    }

    private void applyDefaultsForCreate(User user) {
        if (user == null) {
            return;
        }
        if (user.getType() == null) {
            user.setType(UserType.system);
        }
    }

    private void registerBefore(User user) {
        if (StringUtils.isBlank(user.getPassword())) {
            return;
        }
        user.setPassword(EncryptionUtil.encryptToSalt(user.getPassword()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUserPermissions(Long userId, List<String> permissionCodes) {
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        user.setPermissionCodes(permissionCodes);
        return this.updateById(user);
    }
}
