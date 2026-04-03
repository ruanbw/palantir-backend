package com.centerser.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.centerser.backend.entity.common.Page;
import com.centerser.backend.entity.dictvalue.DictValue;
import com.centerser.backend.entity.dictvalue.vo.DictOptionVo;
import com.centerser.backend.entity.dictvalue.vo.DictValuePageVo;

import java.util.List;

/**
 * 字典项Service接口
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
public interface DictValueService extends IService<DictValue> {

    /**
     * 创建字典项（校验 dictId 对应字典存在）
     *
     * @param dictValue 字典项
     * @return 创建成功的字典项，失败返回 null
     */
    DictValue createDictValue(DictValue dictValue);

    /**
     * 分页查询字典项列表
     *
     * @param current   当前页
     * @param size      每页条数
     * @param dictId    字典类型ID（可选，精确）
     * @param dictCode  字典编码（可选，用于筛选：先查 t_dict 得 dictId）
     * @param dictLabel 显示名称（可选，模糊）
     * @param dictValue 存储值（可选，模糊）
     * @param remark    备注（可选，模糊）
     * @return 分页结果（不包含 dictCode）
     */
    Page<DictValuePageVo> pageDictValue(Long current, Long size, Long dictId, String dictCode,
                                        String dictLabel, String dictValue, String remark);

    /**
     * 按字典编码查询字典项选项列表（用于下拉）
     *
     * @param dictCode 字典编码
     * @return 选项列表，不存在该字典时返回空列表
     */
    List<DictOptionVo> listOptionsByDictCode(String dictCode);
}
