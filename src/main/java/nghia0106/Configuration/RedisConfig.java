package nghia0106.Configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    @Bean(name="redisconfigbymyself")
    //Có 1 cách tạo RedisTemplate<String, String> → gọi method 
    //sẽ return về RedisTemplate<String, String> muốn autowired thì gọi method create
    // bean: sẽ báo là RedisTemplate<String, String> sẽ là 1 bean do spring quản lý

    //spring sẽ quản lý object được return, nhưng khi dùng nó sẽ phải tìm kiếm qua type
    public RedisTemplate<String, String> createTemplate(RedisConnectionFactory factory) {

    RedisTemplate<String, String> template = new RedisTemplate<>();
    template.setConnectionFactory(factory);
    template.setKeySerializer(new StringRedisSerializer());
    template.setValueSerializer(new StringRedisSerializer());
    return template;
}
}
