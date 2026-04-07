package com.centerser.backend.config.satoken;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.lang.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    // 创建 Sa-Token 拦截器实例
    private final SaInterceptor saInterceptor = new SaInterceptor(handle -> {
        // 前台会员体系：member（与后台 StpUtil 独立）
        SaRouter.match("/login-logs/**", r -> StpMemberUtil.STP_MEMBER.checkLogin());
        SaRouter.match("/member-security/**", r -> StpMemberUtil.STP_MEMBER.checkLogin());
        SaRouter.match("/member/**", r -> StpMemberUtil.STP_MEMBER.checkLogin());
        SaRouter.match("/member-recharges/me", r -> StpMemberUtil.STP_MEMBER.checkLogin());
        SaRouter.match("/withdrawals/me", r -> StpMemberUtil.STP_MEMBER.checkLogin());

        // 默认：后台管理体系
        SaRouter.match("/**")
                .notMatch("/login-logs/**", "/member-recharges/me", "/withdrawals/me", "/member-security/**", "/member/**")
                .check(r -> StpUtil.checkLogin());
    });

    // 注册拦截器
    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        // 注册自定义拦截器，排除 OPTIONS 请求，其他请求使用 Sa-Token 进行登录校验
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                    @NonNull Object handler) throws Exception {
                // 如果是 OPTIONS 请求，直接放行（CORS 预检请求）
                if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                    return true;
                }
                // 如果是异步分发（ASYNC），跳过认证检查（ThreadLocal 上下文在异步线程中不可用）
                if (request.isAsyncStarted()) {
                    return true;
                }
                // 其他请求使用 Sa-Token 进行登录校验
                return saInterceptor.preHandle(request, response, handler);
            }
        })
                .addPathPatterns("/**") // 所有请求都进行登录校验
                .excludePathPatterns("/upload/**", // 排除上传文件请求
                        "/public/job-postings/**", // 官网招聘岗位（免登录）
                        "/swagger-ui/**", "/swagger-ui.html", // 排除 Swagger 请求
                        "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**"); // 排除 Swagger 请求
    }
}
