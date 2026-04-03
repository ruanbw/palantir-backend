package com.centerser.backend.entity.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 分页响应实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Data
@Schema(description = "分页响应实体")
public class Page<T> implements IPage<T> {

    @Schema(description = "当前页")
    private Long current;
    @Schema(description = "每页条数")
    private Long size;
    @Schema(description = "总条数")
    private Long total;
    @Schema(description = "数据列表")
    private List<T> records;

    public Page() {
    }

    public Page(Long current, Long size) {
        this.current = current;
        this.size = size;
    }

    public Page(List<T> records, Long current, Long size, Long total) {
        this.records = records;
        this.current = current;
        this.size = size;
        this.total = total;
    }

    @Override
    public List<T> getRecords() {
        return records;
    }

    @Override
    public long getTotal() {
        return total != null ? total : 0L;
    }

    @Override
    public long getSize() {
        return size != null ? size : 0L;
    }

    @Override
    public long getCurrent() {
        return current != null ? current : 0L;
    }

    @Override
    public List<OrderItem> orders() {
        return List.of();
    }

    @Override
    public IPage<T> setCurrent(long current) {
        this.current = current;
        return this;
    }

    @Override
    public IPage<T> setSize(long size) {
        this.size = size;
        return this;
    }

    @Override
    public IPage<T> setTotal(long total) {
        this.total = total;
        return this;
    }

    @Override
    public IPage<T> setRecords(List<T> records) {
        this.records = records;
        return this;
    }
}
