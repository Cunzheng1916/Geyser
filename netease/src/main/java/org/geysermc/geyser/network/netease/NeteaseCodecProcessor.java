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
 */

package org.geysermc.geyser.network.netease;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v361.serializer.ClientCacheStatusSerializer_v361;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.cloudburstmc.protocol.bedrock.packet.BiomeDefinitionListPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheBlobStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.ClientCacheStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.CommandRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerEnchantOptionsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackClientResponsePacket;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerInventoryOptionsPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseAnimateSerializer_v898;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseBiomeDefinitionListSerializer_v819;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseBiomeDefinitionListSerializer_v860;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseClientCacheBlobStatusSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseCommandRequestSerializer_v898;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseConfirmSkinSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseContainerOpenSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseContainerOpenSerializer_v898;
import org.geysermc.geyser.network.netease.codec.serializer.NeteasePlayerAuthInputSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteasePlayerEnchantOptionsSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteasePythonRpcSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseResourcePackClientResponseSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseResourcePackStackSerializer_v898;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseSetDimensionLocalTimeSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseSetPlayerInventoryOptionsSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseTextSerializer;
import org.geysermc.geyser.network.netease.codec.serializer.NeteaseTextSerializer_v898;
import org.geysermc.geyser.network.netease.packet.NeteaseConfirmSkinPacket;
import org.geysermc.geyser.network.netease.packet.NeteasePythonRpcPacket;
import org.geysermc.geyser.network.netease.packet.NeteaseSetDimensionLocalTimePacket;

/**
 * Builds NetEase-only variants from unmodified Cloudburst codecs.
 */
public final class NeteaseCodecProcessor {
    private static final int PY_RPC_PACKET_ID = 200;
    private static final int SET_DIMENSION_LOCAL_TIME_PACKET_ID = 208;
    private static final int CONFIRM_SKIN_PACKET_ID = 228;

    public static BedrockCodec processCodec(BedrockCodec codec) {
        int protocolVersion = codec.getProtocolVersion();
        if (protocolVersion != 819 && protocolVersion != 860 && protocolVersion != 898) {
            throw new IllegalArgumentException("Unsupported NetEase protocol version " + protocolVersion);
        }

        BedrockCodec.Builder codecBuilder = codec.toBuilder().raknetProtocolVersion(8);
        codecBuilder.registerPacket(NeteasePythonRpcPacket::new, NeteasePythonRpcSerializer.INSTANCE,
                PY_RPC_PACKET_ID, PacketRecipient.BOTH);
        codecBuilder.registerPacket(NeteaseSetDimensionLocalTimePacket::new, NeteaseSetDimensionLocalTimeSerializer.INSTANCE,
                SET_DIMENSION_LOCAL_TIME_PACKET_ID, PacketRecipient.CLIENT);
        codecBuilder.registerPacket(NeteaseConfirmSkinPacket::new, NeteaseConfirmSkinSerializer.INSTANCE,
                CONFIRM_SKIN_PACKET_ID, PacketRecipient.CLIENT);

        codecBuilder.updateSerializer(ResourcePackClientResponsePacket.class, NeteaseResourcePackClientResponseSerializer.INSTANCE);
        codecBuilder.updateSerializer(ClientCacheBlobStatusPacket.class, NeteaseClientCacheBlobStatusSerializer.INSTANCE);
        codecBuilder.updateSerializer(ClientCacheStatusPacket.class, ClientCacheStatusSerializer_v361.INSTANCE);
        codecBuilder.updateSerializer(PlayerAuthInputPacket.class, NeteasePlayerAuthInputSerializer.INSTANCE);
        codecBuilder.updateSerializer(PlayerEnchantOptionsPacket.class, NeteasePlayerEnchantOptionsSerializer.INSTANCE);
        codecBuilder.updateSerializer(TextPacket.class,
                protocolVersion >= 898 ? NeteaseTextSerializer_v898.INSTANCE : NeteaseTextSerializer.INSTANCE);

        if (protocolVersion >= 898) {
            codecBuilder.updateSerializer(AnimatePacket.class, NeteaseAnimateSerializer_v898.INSTANCE);
            codecBuilder.updateSerializer(CommandRequestPacket.class, NeteaseCommandRequestSerializer_v898.INSTANCE);
            codecBuilder.updateSerializer(ResourcePackStackPacket.class, NeteaseResourcePackStackSerializer_v898.INSTANCE);
        }

        if (protocolVersion == 819) {
            codecBuilder.updateSerializer(BiomeDefinitionListPacket.class, NeteaseBiomeDefinitionListSerializer_v819.INSTANCE);
        } else {
            codecBuilder.updateSerializer(BiomeDefinitionListPacket.class, NeteaseBiomeDefinitionListSerializer_v860.INSTANCE);
            codecBuilder.updateSerializer(ContainerOpenPacket.class,
                    protocolVersion >= 898 ? NeteaseContainerOpenSerializer_v898.INSTANCE : NeteaseContainerOpenSerializer.INSTANCE);
            codecBuilder.updateSerializer(SetPlayerInventoryOptionsPacket.class, NeteaseSetPlayerInventoryOptionsSerializer.INSTANCE);
        }

        return codecBuilder.build();
    }

    private NeteaseCodecProcessor() {
    }
}
