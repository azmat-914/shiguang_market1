package com.shiguang.market.service;

import com.shiguang.market.common.BizException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败计数与临时锁定（内存实现，重启后清空，适用于演示环境）。
 * 同一邮箱连续失败达到上限后锁定一段时间，锁定期间拒绝登录。
 * <p>AI 辅助生成：作者已阅读理解其逻辑，并对本类代码负责。</p>
 */
@Service
public class LoginAttemptService {

    private static final int MAX_FAIL = 5;
    private static final long LOCK_MINUTES = 10;

    private static class Attempt {
        int fails;
        LocalDateTime lockUntil;
    }

    private final Map<String, Attempt> store = new ConcurrentHashMap<>();

    /** 登录前调用：若处于锁定期则抛 429 业务异常。 */
    public void checkLocked(String email) {
        Attempt a = store.get(normalize(email));
        if (a == null || a.lockUntil == null) return;
        if (a.lockUntil.isAfter(LocalDateTime.now())) {
            long mins = Duration.between(LocalDateTime.now(), a.lockUntil).toMinutes() + 1;
            throw new BizException(429, "登录失败次数过多，请约 " + mins + " 分钟后再试");
        }
        store.remove(normalize(email));
    }

    /** 密码校验失败后调用，累计失败次数，达到上限即锁定。 */
    public void recordFailure(String email) {
        Attempt a = store.computeIfAbsent(normalize(email), k -> new Attempt());
        a.fails++;
        if (a.fails >= MAX_FAIL) {
            a.lockUntil = LocalDateTime.now().plusMinutes(LOCK_MINUTES);
        }
    }

    /** 登录成功后清除计数。 */
    public void recordSuccess(String email) {
        store.remove(normalize(email));
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
