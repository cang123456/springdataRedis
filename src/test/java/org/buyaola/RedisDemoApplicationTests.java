package org.buyaola;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Set;

@SpringBootTest
class RedisDemoApplicationTests {


    @Autowired
    private RedisTemplate redisTemplate;

    @Test
    void testString() {
//        redisTemplate.opsForValue().set("name1", "buyaola");
//        Object name = redisTemplate.opsForValue().get("name1");
//        System.out.println("name1=="+name);
        // 匹配所有 key
        Set<String> keys = redisTemplate.keys("*");
        for (String key : keys) {
            System.out.println(key);
        }
    }

}
