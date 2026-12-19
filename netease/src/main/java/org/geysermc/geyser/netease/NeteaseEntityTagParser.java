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

package org.geysermc.geyser.netease;

import org.checkerframework.checker.nullness.qual.Nullable;

public final class NeteaseEntityTagParser {

    public record ParsedTag(String cleanName, @Nullable String customEntityIdentifier, float customScale) {
        public boolean hasCustomEntity() {
            return customEntityIdentifier != null && !customEntityIdentifier.isEmpty();
        }

        public boolean hasCustomScale() {
            return customScale >= 0f;
        }
    }

    public static ParsedTag parse(@Nullable String rawName) {
        if (rawName == null || rawName.isEmpty()) {
            return new ParsedTag("", null, -1f);
        }

        String name = rawName.replace("\\n", "\n");
        String customIdentifier = null;
        float customScale = -1f;

        if (name.contains("@cet_")) {
            int start = name.indexOf("@cet_");
            int end = name.indexOf('@', start + 5);
            if (start != -1 && end != -1) {
                customIdentifier = name.substring(start + 5, end);
                name = name.replace("@cet_" + customIdentifier + "@", "");
            }
        }

        if (name.contains("@size_")) {
            int start = name.indexOf("@size_");
            int end = name.indexOf('@', start + 6);
            if (start != -1 && end != -1) {
                String size = name.substring(start + 6, end);
                try {
                    customScale = Float.parseFloat(size);
                    name = name.replace("@size_" + size + "@", "");
                } catch (NumberFormatException ignored) {
                }
            }
        }

        return new ParsedTag(name, customIdentifier, customScale);
    }

    private NeteaseEntityTagParser() {
    }
}
