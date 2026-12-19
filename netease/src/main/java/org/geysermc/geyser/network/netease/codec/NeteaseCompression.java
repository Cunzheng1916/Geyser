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
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import org.cloudburstmc.protocol.bedrock.data.CompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.BatchCompression;

import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public final class NeteaseCompression implements BatchCompression {
    private static final int BUFFER_SIZE = 8192;
    private static final int MAX_DECOMPRESSED_BYTES = Integer.getInteger(
            "bedrock.maxDecompressedBytes", 10 * 1024 * 1024);

    private final boolean compressionEnabled;
    private int level;

    public NeteaseCompression(boolean compressionEnabled, int level) {
        this.compressionEnabled = compressionEnabled;
        this.level = level;
    }

    @Override
    public ByteBuf encode(ChannelHandlerContext ctx, ByteBuf message) throws DataFormatException {
        if (!this.compressionEnabled) {
            return message.retainedSlice();
        }

        byte[] input = ByteBufUtil.getBytes(message);
        Deflater deflater = new Deflater(this.level, true);
        ByteBuf output = ctx.alloc().ioBuffer(Math.max(64, input.length));
        boolean success = false;
        try {
            deflater.setInput(input);
            deflater.finish();
            byte[] chunk = new byte[BUFFER_SIZE];
            while (!deflater.finished()) {
                int written = deflater.deflate(chunk);
                if (written == 0) {
                    throw new DataFormatException("Unable to finish NetEase raw deflate stream");
                }
                output.writeBytes(chunk, 0, written);
            }
            success = true;
            return output;
        } finally {
            deflater.end();
            if (!success) {
                output.release();
            }
        }
    }

    @Override
    public ByteBuf decode(ChannelHandlerContext ctx, ByteBuf message) throws DataFormatException {
        if (!message.isReadable()) {
            throw new DataFormatException("Cannot decompress an empty NetEase batch");
        }

        try {
            return inflate(ctx, message, true);
        } catch (DataFormatException rawFailure) {
            if (this.compressionEnabled) {
                throw rawFailure;
            }
        }

        try {
            return inflate(ctx, message, false);
        } catch (DataFormatException ignored) {
            // RequestNetworkSettings can arrive uncompressed before negotiation.
            return message.retainedSlice();
        }
    }

    private static ByteBuf inflate(ChannelHandlerContext ctx, ByteBuf message, boolean raw) throws DataFormatException {
        Inflater inflater = new Inflater(raw);
        ByteBuf output = ctx.alloc().ioBuffer(Math.min(Math.max(64, message.readableBytes()), MAX_DECOMPRESSED_BYTES));
        boolean success = false;
        try {
            inflater.setInput(ByteBufUtil.getBytes(message));
            byte[] chunk = new byte[BUFFER_SIZE];
            while (!inflater.finished()) {
                int written = inflater.inflate(chunk);
                if (written > 0) {
                    if (output.readableBytes() + written > MAX_DECOMPRESSED_BYTES) {
                        throw new DataFormatException("NetEase batch exceeds maximum decompressed size");
                    }
                    output.writeBytes(chunk, 0, written);
                } else if (inflater.needsDictionary()) {
                    throw new DataFormatException("NetEase batch requires a compression dictionary");
                } else if (inflater.needsInput()) {
                    throw new DataFormatException("Incomplete NetEase compressed batch");
                } else {
                    throw new DataFormatException("Unable to inflate NetEase batch");
                }
            }
            success = true;
            return output;
        } finally {
            inflater.end();
            if (!success) {
                output.release();
            }
        }
    }

    @Override
    public CompressionAlgorithm getAlgorithm() {
        return this.compressionEnabled ? PacketCompressionAlgorithm.ZLIB : PacketCompressionAlgorithm.NONE;
    }

    @Override
    public void setLevel(int level) {
        this.level = level;
    }

    @Override
    public int getLevel() {
        return this.level;
    }
}
