package com.centerser.backend.entity.common;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "域名下拉选项VO")
public class DomainOptionVo {
    @Schema(description = "所有域名下拉选项")
    private List<OptionVo> allDomainOptions;
    @Schema(description = "按域名ID缓存的二级域名下拉选项")
    private ConcurrentHashMap<Long, List<OptionVo>> subDomainOptionsByDomainId;
}
