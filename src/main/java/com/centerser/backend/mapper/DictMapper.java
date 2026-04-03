package com.centerser.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.centerser.backend.entity.dict.Dict;
import org.apache.ibatis.annotations.Mapper;

/**
 * 字典类型Mapper接口
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Mapper
public interface DictMapper extends BaseMapper<Dict> {
}
