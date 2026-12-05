package com.alpha.theaterservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@SpringBootApplication(scanBasePackages = "com.alpha")
@EnableJpaRepositories(basePackages = "com.alpha.theaterservice.Repository")
@EntityScan(basePackages = "com.alpha.theaterservice.Entity")
public class TheaterserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TheaterserviceApplication.class, args);
    }

    // Redis Template Bean
    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();

        template.setConnectionFactory(connectionFactory);

        StringRedisSerializer serializer = new StringRedisSerializer();

        template.setKeySerializer(serializer);
        template.setHashKeySerializer(serializer);
        template.setValueSerializer(serializer);
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        return template;
    }

    // Lock Seats Script Bean
    @Bean("lockSeatsScript")
    public DefaultRedisScript<Long> lockSeatsScript() {

        String script =
                "for i = 1, #KEYS do " +
                "if redis.call('EXISTS', KEYS[i]) == 1 then " +
                "return i; " +
                "end; " +
                "end; " +
                "for i = 1, #KEYS do " +
                "redis.call('SET', KEYS[i], ARGV[1], 'EX', ARGV[2]); " +
                "end; " +
                "return 0;";

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();

        redisScript.setScriptText(script);
        redisScript.setResultType(Long.class);

        return redisScript;
    }

    // Release Seats Script Bean
    @Bean("releaseLockScript")
    public DefaultRedisScript<Long> releaseLockScript() {

        String script =
                "local count = 0; " +
                "for i = 1, #KEYS do " +
                "if redis.call('GET', KEYS[i]) == ARGV[1] then " +
                "redis.call('DEL', KEYS[i]); " +
                "count = count + 1; " +
                "end; " +
                "end; " +
                "return count;";

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();

        redisScript.setScriptText(script);
        redisScript.setResultType(Long.class);

        return redisScript;
    }
}