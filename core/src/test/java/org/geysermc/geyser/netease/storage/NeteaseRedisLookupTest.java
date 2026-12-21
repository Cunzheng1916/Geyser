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

import org.geysermc.geyser.netease.storage.NeteaseStorageService.UoaWriter;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NeteaseRedisLookupTest {
    private final UUID uuid = UUID.randomUUID();
    private final JedisPool pool = mock(JedisPool.class);

    @Test
    void storesRealIpAndResetsDatabase() {
        Jedis jedis = mock(Jedis.class);
        var tx = mock(redis.clients.jedis.Transaction.class);
        when(pool.getResource()).thenReturn(jedis);
        when(jedis.multi()).thenReturn(tx);
        try (UoaWriter lookup = new UoaWriter(pool, message -> fail(message))) {
            lookup.cacheUoa(uuid, "10.0.0.1:41000", "192.0.2.1");
            verify(jedis, timeout(2000)).close();
            var order = inOrder(jedis, tx);
            order.verify(jedis).select(12);
            order.verify(tx).hset("UoaIp:" + uuid, "10.0.0.1:41000", "192.0.2.1");
            order.verify(tx).expire("UoaIp:" + uuid, 86400);
            order.verify(tx).exec();
            order.verify(jedis).select(0);
            order.verify(jedis).close();
        }
    }
}
