package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.centerser.backend.converter.DictValueConverter;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.dict.Dict;
import com.centerser.backend.entity.dictvalue.DictValue;
import com.centerser.backend.entity.dictvalue.vo.DictOptionVo;
import com.centerser.backend.entity.dictvalue.vo.DictValuePageVo;
import com.centerser.backend.mapper.DictValueMapper;
import com.centerser.backend.service.DictService;
import com.centerser.backend.service.DictValueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 字典项Service实现类
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
public class DictValueServiceImpl extends ServiceImpl<DictValueMapper, DictValue> implements DictValueService {

    private final DictService dictService;

    public DictValueServiceImpl(DictService dictService) {
        this.dictService = dictService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DictValue createDictValue(DictValue dictValue) {
        Dict dict = dictService.getById(dictValue.getDictId());
        if (dict == null) {
            return null;
        }
        if (!this.save(dictValue)) {
            return null;
        }
        return dictValue;
    }

    @Override
    public Page<DictValuePageVo> pageDictValue(Long current, Long size, Long dictId, String dictCode,
                                               String dictLabel, String dictValue, String remark) {
        Long effectiveDictId = dictId;
        if (effectiveDictId == null && dictCode != null && !dictCode.isBlank()) {
            Dict d = dictService.getByDictCode(dictCode);
            if (d == null) {
                return new Page<>(new ArrayList<>(), current, size, 0L);
            }
            effectiveDictId = d.getId();
        }

        Page<DictValue> page = new Page<>(current, size);
        QueryWrapper<DictValue> q = new QueryWrapper<>();
        q.eq(effectiveDictId != null, "dict_id", effectiveDictId);
        q.like(dictLabel != null && !dictLabel.isBlank(), "dict_label", dictLabel);
        q.like(dictValue != null && !dictValue.isBlank(), "dict_value", dictValue);
        q.like(remark != null && !remark.isBlank(), "remark", remark);
        q.orderByDesc("create_at");

        Page<DictValue> result = this.page(page, q);
        List<DictValue> records = result.getRecords();
        if (records.isEmpty()) {
            return new Page<>(new ArrayList<>(), current, size, 0L);
        }
        List<DictValuePageVo> voList = DictValueConverter.INSTANCE.toPageVoList(records);
        return new Page<>(voList, result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public List<DictOptionVo> listOptionsByDictCode(String dictCode) {
        Dict dict = dictService.getByDictCode(dictCode);
        if (dict == null) {
            return Collections.emptyList();
        }
        List<DictValue> list = this.query().eq("dict_id", dict.getId()).orderByAsc("id").list();
        return DictValueConverter.INSTANCE.toOptionVoList(list);
    }
}
