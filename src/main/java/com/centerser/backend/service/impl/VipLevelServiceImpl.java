package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.VipLevelConverter;
import com.centerser.backend.entity.common.OptionVo;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.viplevel.VipLevel;
import com.centerser.backend.entity.viplevel.vo.VipLevelPageVo;
import com.centerser.backend.mapper.VipLevelMapper;
import com.centerser.backend.service.VipLevelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * VIP等级Service实现类
 */
@Service
public class VipLevelServiceImpl extends ServiceImpl<VipLevelMapper, VipLevel> implements VipLevelService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VipLevel createVipLevel(VipLevel vipLevel) {
        if (vipLevel == null) {
            return null;
        }
        if (!this.save(vipLevel)) {
            return null;
        }
        return vipLevel;
    }

    @Override
    public Page<VipLevelPageVo> pageVipLevels(Long current, Long size, String levelLabel, String remark) {
        Page<VipLevel> page = new Page<>(current, size);
        QueryWrapper<VipLevel> q = new QueryWrapper<>();
        q.like(levelLabel != null && !levelLabel.isBlank(), "level_label", levelLabel);
        q.like(remark != null && !remark.isBlank(), "remark", remark);
        q.orderByDesc("create_at");

        Page<VipLevel> result = this.page(page, q);
        List<VipLevel> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }

        List<VipLevelPageVo> voList = VipLevelConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public List<OptionVo> listOptions() {
        List<VipLevel> list = this.query().orderByAsc("id").list();
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream()
                .map(v -> {
                    OptionVo vo = new OptionVo();
                    vo.setLabel(v.getLevelLabel());
                    vo.setValue(v.getId());
                    return vo;
                })
                .collect(Collectors.toList());
    }
}

