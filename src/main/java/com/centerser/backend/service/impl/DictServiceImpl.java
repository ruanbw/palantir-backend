package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.DictConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.dict.Dict;
import com.centerser.backend.entity.dict.vo.DictPageVo;
import com.centerser.backend.mapper.DictMapper;
import com.centerser.backend.service.DictService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 字典类型Service实现类
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Dict createDict(Dict dict) {
        Dict existing = this.query().eq("dict_code", dict.getDictCode()).one();
        if (existing != null) {
            return null;
        }
        if (!this.save(dict)) {
            return null;
        }
        return dict;
    }

    @Override
    public Page<DictPageVo> pageDict(Long current, Long size, String dictCode, String remark) {
        Page<Dict> page = new Page<>(current, size);
        QueryWrapper<Dict> q = new QueryWrapper<>();
        q.like(dictCode != null && !dictCode.isBlank(), "dict_code", dictCode);
        q.like(remark != null && !remark.isBlank(), "remark", remark);
        q.orderByDesc("create_at");
        Page<Dict> result = this.page(page, q);
        List<Dict> records = result.getRecords();
        if (records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        List<DictPageVo> voList = DictConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public boolean isDictCodeOccupiedByOther(Long excludeId, String dictCode) {
        if (dictCode == null || dictCode.isBlank()) {
            return false;
        }
        return this.query().eq("dict_code", dictCode).ne(excludeId != null, "id", excludeId).one() != null;
    }

    @Override
    public Dict getByDictCode(String dictCode) {
        if (dictCode == null || dictCode.isBlank()) {
            return null;
        }
        return this.query().eq("dict_code", dictCode).one();
    }
}
