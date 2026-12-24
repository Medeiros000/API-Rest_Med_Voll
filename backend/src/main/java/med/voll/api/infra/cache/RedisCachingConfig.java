package med.voll.api.infra.cache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.time.Duration;

@Configuration
@EnableCaching
public class RedisCachingConfig {

    @Bean
    @ConditionalOnProperty(name = "spring.cache.type", havingValue = "simple")
    CacheManager testCacheManager() {
        return new ConcurrentMapCacheManager(
                "clinic-doctors",
                "clinic-specialties",
                "doctor-agenda",
                "patient-appointments",
                "patient-documents",
                "clinic-dashboard");
    }

    @Bean
    @ConditionalOnProperty(name = "spring.cache.type", havingValue = "redis", matchIfMissing = true)
    CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        var defaults = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(30))
                .disableCachingNullValues();

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .withCacheConfiguration("clinic-doctors", defaults.entryTtl(Duration.ofMinutes(10)))
                .withCacheConfiguration("clinic-specialties", defaults.entryTtl(Duration.ofMinutes(10)))
                .withCacheConfiguration("doctor-agenda", defaults.entryTtl(Duration.ofSeconds(15)))
                .withCacheConfiguration("patient-appointments", defaults.entryTtl(Duration.ofSeconds(15)))
                .withCacheConfiguration("patient-documents", defaults.entryTtl(Duration.ofSeconds(15)))
                .withCacheConfiguration("clinic-dashboard", defaults.entryTtl(Duration.ofSeconds(15)))
                .build();
    }
}
