# Redis 学习笔记（基础版）
## 一、Redis 下载与安装
### 1. 下载地址
- Windows 版：https://github.com/microsoftarchive/redis/releases
- Linux 版：https://download.redis.io/releases/

### 2. Windows 安装说明
Redis Windows 版为绿色软件，解压即可使用。

### 3. 核心文件说明
- `redis.windows.conf`：普通启动配置文件
- `redis.windows-service.conf`：系统服务模式配置文件
- `redis-server.exe`：Redis 服务端（启动服务）
- `redis-cli.exe`：Redis 客户端（操作命令行）

## 二、基础操作命令
### 1. 启动服务
```bash
redis-server.exe
```
- 小技巧：输入 `redis-ser` 按 Tab 自动补全

### 2. 安全关闭
- 快捷键：`Ctrl + C`
- 或使用安全关闭命令（推荐）

### 3. 连接客户端
```bash
redis-cli.exe
```
默认连接：`127.0.0.1:6379`

### 4. 查看所有键
```bash
keys *
```
- `*` 为通配符，匹配所有 key
- 输出 `(empty list or set)` 表示库为空

---


# Redis 安装配置与 Java 整合笔记
## 一、Redis 核心配置（redis.conf）
```properties
# 允许访问地址（开发用 0.0.0.0，生产禁止）
bind 0.0.0.0
# 后台守护进程
daemonize yes
# 访问密码
requirepass 123321

# 其他常用配置
port 6379
dir .
databases 1
maxmemory 512mb
logfile "redis.log"
```

## 二、SpringBoot 整合 Redis（新版标准配置）
### application.yml
```yaml
spring:
  data:
    redis:
      host: 192.168.150.101
      port: 6379
      password: 123321
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          min-idle: 0
          max-wait: 100ms
```

### 依赖
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-pool2</artifactId>
</dependency>
```

## 三、SpringDataRedis 快速使用
### 1. 常用操作 API
- `opsForValue()`：操作 String
- `opsForHash()`：操作 Hash
- `opsForList()`：操作 List
- `opsForSet()`：操作 Set
- `opsForZSet()`：操作 SortedSet

### 2. 序列化配置（解决乱码）
```java
@Bean
public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
    RedisTemplate<String, Object> template = new RedisTemplate<>();
    template.setConnectionFactory(factory);
    GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
    template.setKeySerializer(RedisSerializer.string());
    template.setHashKeySerializer(RedisSerializer.string());
    template.setValueSerializer(jsonSerializer);
    template.setHashValueSerializer(jsonSerializer);
    return template;
}
```

## 四、Jedis 原生使用
### 1. 依赖
```xml
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
    <version>3.7.0</version>
</dependency>
```

### 2. 基本使用
```java
private Jedis jedis;

@BeforeEach
void setUp() {
    jedis = new Jedis("192.168.150.101", 6379);
    jedis.auth("123321");
    jedis.select(0);
}

@Test
void testString() {
    jedis.set("name", "张三");
    System.out.println(jedis.get("name"));
}

@AfterEach
void tearDown() {
    if (jedis != null) jedis.close();
}
```

### 3. Jedis 连接池（推荐）
```java
public class JedisFactory {
    private static final JedisPool jedisPool;
    static {
        JedisPoolConfig config = new JedisPoolConfig();
        jedisPool = new JedisPool(config, "192.168.150.101", 6379);
    }
    public static Jedis getJedis() {
        return jedisPool.getResource();
    }
}
```

## 五、常用命令工具
- `redis-server`：启动服务
- `redis-cli`：客户端连接
- `redis-sentinel`：哨兵模式
- `keys *`：查看所有键