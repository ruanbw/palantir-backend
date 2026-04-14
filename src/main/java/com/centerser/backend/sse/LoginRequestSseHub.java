package com.centerser.backend.sse;

import cn.dev33.satoken.stp.StpUtil;
import com.centerser.backend.entity.auth_login_request.AuthLoginRequest;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 代理登录请求 SSE Hub
 *
 * 语义：只要管理员端 SSE 连接还保持，就视为"活跃在线"。
 * 通过心跳机制保持连接存活，并刷新 Sa-Token 会话活跃时间。
 */
@Component
public class LoginRequestSseHub {

    private static final long DEFAULT_TIMEOUT_MS = 30L * 60L * 1000L; // 30 分钟

    /** emitter → tokenValue，用于心跳时刷新 Sa-Token 活跃时间 */
    private final ConcurrentHashMap<SseEmitter, String> emitters = new ConcurrentHashMap<>();

    @SuppressWarnings("null")
    public SseEmitter register(String tokenValue) {
        SseEmitter emitter = new SseEmitter(DEFAULT_TIMEOUT_MS);
        emitters.put(emitter, tokenValue);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((ex) -> emitters.remove(emitter));

        // 立即发送一条事件，避免部分代理/反向代理缓存导致客户端以为未连接
        try {
            Map<String, Object> connectedPayload = Map.of("ts", Instant.now().toEpochMilli());
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data((Object) connectedPayload, MediaType.APPLICATION_JSON));
        } catch (IOException e) {
            emitters.remove(emitter);
        }

        return emitter;
    }

    /**
     * 定时心跳：每 25 秒向所有连接发送 heartbeat 事件，
     * 保持连接存活并刷新管理员的 Sa-Token 会话活跃时间。
     */
    @Scheduled(fixedRate = 25_000L)
    public void heartbeat() {
        Instant now = Instant.now();
        for (Map.Entry<SseEmitter, String> entry : emitters.entrySet()) {
            SseEmitter emitter = entry.getKey();
            String tokenValue = entry.getValue();
            try {
                emitter.send(SseEmitter.event()
                        .name("heartbeat")
                        .data(Map.of("ts", now.toEpochMilli()), MediaType.APPLICATION_JSON));

                // 刷新 Sa-Token 会话活跃时间，直接写 Redis，无需请求上下文
                StpUtil.stpLogic.updateLastActiveToNow(tokenValue);
            } catch (Exception e) {
                emitters.remove(emitter);
            }
        }
    }

    public void broadcastLoginRequestCreated(AuthLoginRequest req) {
        if (req == null) {
            return;
        }

        // Map.of(...) 不允许 null 值，这里需要可空字段（ip/userAgent/createdAt 等）
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("requestId", req.getRequestId());
        payload.put("username", req.getUsername());
        payload.put("loginType", req.getLoginType());
        payload.put("ip", req.getIp());
        payload.put("userAgent", req.getUserAgent());
        payload.put("createdAt", req.getCreateAt() == null ? null : req.getCreateAt().toString());

        for (SseEmitter emitter : emitters.keySet()) {
            try {
                emitter.send(SseEmitter.event()
                        .name("login_request_created")
                        .data(payload, MediaType.APPLICATION_JSON));
            } catch (IOException e) {
                emitters.remove(emitter);
            }
        }
    }
}
