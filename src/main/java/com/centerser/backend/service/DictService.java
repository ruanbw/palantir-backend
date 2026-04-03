package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.dict.Dict;
import com.centerser.backend.entity.dict.vo.DictPageVo;

/**
 * 字典类型Service接口
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
public interface DictService extends IService<Dict> {

    /**
     * 创建字典类型（校验 dict_code 唯一）
     *
     * @param dict 字典类型
     * @return 创建成功的字典类型，失败返回 null
     */
    Dict createDict(Dict dict);

    /**
     * 分页查询字典类型列表
     *
     * @param current   当前页
     * @param size      每页条数
     * @param dictCode  字典编码（可选，模糊）
     * @param remark    备注（可选，模糊）
     * @return 分页结果
     */
    Page<DictPageVo> pageDict(Long current, Long size, String dictCode, String remark);

    /**
     * 校验 dictCode 是否被其他记录占用（用于更新时唯一性检查）
     *
     * @param excludeId 排除的ID（当前记录）
     * @param dictCode  字典编码
     * @return true 表示已被占用
     */
    boolean isDictCodeOccupiedByOther(Long excludeId, String dictCode);

    /**
     * 根据 dict_code 查询字典类型
     *
     * @param dictCode 字典编码
     * @return 字典类型，不存在返回 null
     */
    Dict getByDictCode(String dictCode);
}
