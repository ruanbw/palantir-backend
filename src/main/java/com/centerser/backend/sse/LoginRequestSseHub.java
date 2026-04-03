package com.centerser.backend.sse;

import com.centerser.backend.entity.auth_login_request.AuthLoginRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 代理登录请求 SSE Hub
 *
 * 语义：只要管理员端 SSE 连接还保持，就视为“活跃在线”。
 */
@Component
public class LoginRequestSseHub {

    private static final long DEFAULT_TIMEOUT_MS = 30L * 60L * 1000L; // 30 分钟

    private final Set<SseEmitter> emitters = ConcurrentHashMap.newKeySet();

    @SuppressWarnings("null")
    public SseEmitter register() {
        SseEmitter emitter = new SseEmitter(DEFAULT_TIMEOUT_MS);
        emitters.add(emitter);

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

        for (SseEmitter emitter : emitters) {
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

