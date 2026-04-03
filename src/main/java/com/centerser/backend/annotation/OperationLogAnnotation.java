package com.centerser.backend.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLogAnnotation {
    String module(); // 操作模块

    String type(); // 操作类型（ADD/UPDATE/DELETE/QUERY）

    String description(); // 操作描述

    boolean saveParam() default true; // 是否保存参数

    boolean saveResult() default false; // 是否保存返回值
}
