package com.centerser.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 流体过滤系统后端
 *
 * @author rbw
 * @date 2026-01-25
 * @version 1.0.0
 * @since 1.0.0
 */
@SpringBootApplication
@EnableScheduling
public class CenterserApplication {

    public static void main(String[] args) {
        SpringApplication.run(com.centerser.backend.CenterserApplication.class, args);
    }
}
