package nghia0106.Service;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
@Component
public class Redis {

    @Autowired
    @Qualifier("redisconfigbymyself")
    private RedisTemplate<String, String> redis;
    public void saveToken(String token, String name, long expireSeconds) {
        String key = "jwt:refreshtoken:" + token;

        redis.opsForValue().set(
                key,
                name,
                expireSeconds,
                TimeUnit.SECONDS
        );
    }
    public void setValue(String key, String value, long expireSeconds) {
        redis.opsForValue().set(key, value, expireSeconds, TimeUnit.SECONDS);
    }

    public String getValue(String key) {
        return redis.opsForValue().get(key);
    }

    public void deleteKey(String key) {
        redis.delete(key);
    }

    public Long decrease(long expireSeconds) {
        String key = "stock";

        Long result = redis.opsForValue().decrement(key);

        if (result == null) return null;

        if (result >= 0) {
            return result;
        } else {
            redis.opsForValue().increment(key);
            return -1L;
        }
}}
