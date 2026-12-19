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

package org.geysermc.geyser.network.netease.codec.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.geysermc.geyser.network.netease.packet.NeteasePythonRpcPacket;

public final class NeteasePythonRpcSerializer implements BedrockPacketSerializer<NeteasePythonRpcPacket> {
    public static final NeteasePythonRpcSerializer INSTANCE = new NeteasePythonRpcSerializer();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, NeteasePythonRpcPacket packet) {
        if ((packet.getMessageId() & ~0xFFFF_FFFFL) != 0) {
            throw new IllegalArgumentException("NetEase PyRpc message ID is outside the unsigned int range");
        }
        helper.writeByteArray(buffer, packet.getData());
        buffer.writeIntLE((int) packet.getMessageId());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, NeteasePythonRpcPacket packet) {
        packet.setData(helper.readByteArray(buffer));
        packet.setMessageId(buffer.readUnsignedIntLE());
    }

    private NeteasePythonRpcSerializer() {
    }
}
