/*
 * Copyright (c) 2019-2026 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */

package org.geysermc.geyser.netease.storage;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.checkerframework.checker.nullness.qual.Nullable;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class NeteaseStorageService {
    private static final String OPTIONAL_PACK_REDIS_PREFIX = "HeyCore:Resource:";

    private final Map<Integer, String> optionalPacks = new ConcurrentHashMap<>();
    private volatile @Nullable HikariDataSource dataSource;
    private volatile @Nullable JedisPool jedisPool;

    public void initOptionalPacksDatabase(String jdbcUrl, String user, String password,
                                          Consumer<String> infoLogger, Consumer<String> warnLogger) {
        closeDataSource();
        optionalPacks.clear();
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            warnLogger.accept("OptionalPacks 已启用但未配置 mysql-url，跳过数据库加载。");
            return;
        }

        HikariDataSource ds = new HikariDataSource();
        ds.setDriverClassName("org.mariadb.jdbc.Driver");
        ds.setJdbcUrl(jdbcUrl);
        ds.setUsername(user);
        ds.setPassword(password);
        ds.setMaximumPoolSize(10);
        ds.setMinimumIdle(1);
        this.dataSource = ds;

        try (Connection connection = ds.getConnection();
             PreparedStatement sql = connection.prepareStatement("select * from hey_packs");
             ResultSet set = sql.executeQuery()) {
            while (set.next()) {
                int packId = set.getInt("id");
                String packUuid = set.getString("pack_uuid");
                optionalPacks.put(packId, packUuid);
                infoLogger.accept("资源包已加载 -> " + packId + " : " + packUuid);
            }
            infoLogger.accept("数据库加载成功, 资源包自选功能已开启");
        } catch (SQLException e) {
            warnLogger.accept("数据库加载异常! OptionalPacks 功能将失效: " + e.getMessage());
        }
    }

    public void initRedis(String host, int port, @Nullable String password, Consumer<String> warnLogger) {
        closeRedis();
        if (host == null || host.isBlank()) {
            return;
        }
        try {
            GenericObjectPoolConfig<Jedis> config = new GenericObjectPoolConfig<>();
            config.setMaxTotal(20);
            config.setMaxIdle(20);
            config.setMinIdle(2);
            config.setMaxWaitMillis(3000);
            config.setTestWhileIdle(true);
            config.setTimeBetweenEvictionRunsMillis(30000);
            config.setMinEvictableIdleTimeMillis(60000);
            config.setNumTestsPerEvictionRun(-1);

            int timeout = 2000;
            if (password == null || password.isBlank()) {
                this.jedisPool = new JedisPool(config, host, port, timeout);
            } else {
                this.jedisPool = new JedisPool(config, host, port, timeout, password);
            }
        } catch (Exception e) {
            warnLogger.accept("Redis 连接池初始化失败: " + e.getMessage());
        }
    }

    public @Nullable String getPlayerOptionalPackIds(UUID playerUuid) {
        JedisPool pool = this.jedisPool;
        if (pool == null) {
            return null;
        }
        try (Jedis jedis = pool.getResource()) {
            return jedis.get(OPTIONAL_PACK_REDIS_PREFIX + playerUuid);
        }
    }

    public Map<Integer, String> getOptionalPacks() {
        return optionalPacks;
    }

    public @Nullable JedisPool getJedisPool() {
        return jedisPool;
    }

    public @Nullable HikariDataSource getDataSource() {
        return dataSource;
    }

    public void shutdown() {
        closeRedis();
        closeDataSource();
    }

    private void closeRedis() {
        JedisPool pool = this.jedisPool;
        this.jedisPool = null;
        if (pool != null) {
            pool.close();
        }
    }

    private void closeDataSource() {
        HikariDataSource ds = this.dataSource;
        this.dataSource = null;
        if (ds != null) {
            ds.close();
        }
    }
}
