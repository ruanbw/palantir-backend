package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.viplevel.VipLevel;
import com.centerser.backend.entity.viplevel.vo.VipLevelPageVo;

import java.util.List;

/**
 * VIP等级Service接口
 */
public interface VipLevelService extends IService<VipLevel> {

    /**
     * 创建VIP等级
     *
     * @param vipLevel VIP等级实体
     * @return 创建成功的VIP等级，失败返回 null
     */
    VipLevel createVipLevel(VipLevel vipLevel);

    /**
     * 分页查询VIP等级列表
     *
     * @param current    当前页
     * @param size       每页条数
     * @param levelLabel VIP等级标签（可选，模糊）
     * @param remark     备注（可选，模糊）
     * @return 分页结果
     */
    Page<VipLevelPageVo> pageVipLevels(Long current, Long size, String levelLabel, String remark);

    /**
     * 获取VIP等级下拉选项（label=levelLabel, value=id）
     *
     * @return 下拉选项列表，不存在返回空列表
     */
    List<OptionVo> listOptions();
}

