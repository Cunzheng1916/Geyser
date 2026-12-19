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

package org.geysermc.geyser.netease.codec.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.geysermc.geyser.netease.packet.NeteaseConfirmSkinPacket;

public final class NeteaseConfirmSkinSerializer implements BedrockPacketSerializer<NeteaseConfirmSkinPacket> {
    public static final NeteaseConfirmSkinSerializer INSTANCE = new NeteaseConfirmSkinSerializer();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, NeteaseConfirmSkinPacket packet) {
        VarInts.writeUnsignedInt(buffer, packet.getEntries().size());

        for (NeteaseConfirmSkinPacket.SkinEntry entry : packet.getEntries()) {
            buffer.writeBoolean(entry.isValid());
            helper.writeUuid(buffer, entry.getUuid());
            helper.writeByteArray(buffer, entry.getSkinData());
        }
        for (NeteaseConfirmSkinPacket.SkinEntry entry : packet.getEntries()) {
            helper.writeString(buffer, entry.getUid());
        }
        for (NeteaseConfirmSkinPacket.SkinEntry entry : packet.getEntries()) {
            helper.writeString(buffer, entry.getGeometryData());
        }
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, NeteaseConfirmSkinPacket packet) {
        throw new UnsupportedOperationException("NeteaseConfirmSkinPacket is clientbound only");
    }

    private NeteaseConfirmSkinSerializer() {
    }
}
