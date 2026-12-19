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

package org.geysermc.geyser.network.netease.codec;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.math.BigInteger;
import java.util.Set;

final class NeteaseCodecHelperSupport {
    static final int EMPTY_CONTAINER_SLOT = 17;

    private static final int FIRST_NETEASE_INPUT_FLAG = PlayerAuthInputData.RECEIVED_SERVER_DATA.ordinal();
    private static final int NETEASE_INPUT_FLAG_COUNT = 2;

    static <T extends Enum<?>> void readInputFlags(ByteBuf buffer, Set<T> flags, Class<T> type) {
        T[] constants = type.getEnumConstants();
        BigInteger value = VarInts.readUnsignedBigVarInt(buffer, constants.length + NETEASE_INPUT_FLAG_COUNT);
        for (T flag : constants) {
            int wireOrdinal = flag.ordinal();
            if (wireOrdinal >= FIRST_NETEASE_INPUT_FLAG) {
                wireOrdinal += NETEASE_INPUT_FLAG_COUNT;
            }
            if (value.testBit(wireOrdinal)) {
                flags.add(flag);
            }
        }
    }

    static <T extends Enum<?>> void writeInputFlags(ByteBuf buffer, Set<T> flags) {
        BigInteger value = BigInteger.ZERO;
        for (T flag : flags) {
            int wireOrdinal = flag.ordinal();
            if (wireOrdinal >= FIRST_NETEASE_INPUT_FLAG) {
                wireOrdinal += NETEASE_INPUT_FLAG_COUNT;
            }
            value = value.setBit(wireOrdinal);
        }
        VarInts.writeUnsignedBigVarInt(buffer, value);
    }

    static int fromContainerSlotWireId(int wireId) {
        if (wireId == EMPTY_CONTAINER_SLOT) {
            throw new IllegalArgumentException("NetEase container slot 17 is reserved");
        }
        return wireId > EMPTY_CONTAINER_SLOT ? wireId - 1 : wireId;
    }

    static int toContainerSlotWireId(int slotId) {
        return slotId >= EMPTY_CONTAINER_SLOT ? slotId + 1 : slotId;
    }

    private NeteaseCodecHelperSupport() {
    }
}
