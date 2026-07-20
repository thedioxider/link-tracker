package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.properties.CacheProperties;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    @SuppressFBWarnings(
            value = "JACKSON_UNSAFE_DESERIALIZATION",
            justification = "BasicPolymorphicTypeValidator restricts deserialization to trusted packages")
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, CacheProperties properties) {
        var serializer = GenericJacksonJsonRedisSerializer.builder()
                .enableDefaultTyping(BasicPolymorphicTypeValidator.builder()
                        .allowIfSubType("backend.academy.linktracker")
                        .allowIfSubType("java.")
                        .build())
                .build();
        var config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(properties.ttl())
                .disableCachingNullValues()
                .serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(SerializationPair.fromSerializer(serializer));
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }
}
