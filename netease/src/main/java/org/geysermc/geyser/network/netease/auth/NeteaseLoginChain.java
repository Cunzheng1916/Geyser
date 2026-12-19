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

package org.geysermc.geyser.network.netease.auth;

import com.netease.mc.authlib.Profile;
import com.netease.mc.authlib.TokenChain;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.CertificateChainPayload;
import org.cloudburstmc.protocol.bedrock.util.ChainValidationResult;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.jose4j.json.JsonUtil;
import org.jose4j.jwa.AlgorithmConstraints;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwx.HeaderParameterNames;

import java.security.interfaces.ECPublicKey;
import java.util.List;
import java.util.Map;

public final class NeteaseLoginChain {
    private static final String STANDARD_ENVIRONMENT = "obt";
    private static final AlgorithmConstraints ALGORITHM_CONSTRAINTS = new AlgorithmConstraints(
            AlgorithmConstraints.ConstraintType.PERMIT, EncryptionUtils.ALGORITHM_TYPE);

    public static Result validate(AuthPayload payload, boolean onlineMode) throws Exception {
        ChainValidationResult validation;
        if (payload instanceof CertificateChainPayload certificatePayload) {
            List<String> chain = certificatePayload.getChain();
            if (chain == null || chain.isEmpty()) {
                throw new IllegalStateException("NetEase certificate chain is empty");
            }
            if (onlineMode && !validateAccountChain(chain)) {
                throw new IllegalStateException("NetEase account chain validation failed");
            }
            validation = validateCertificateChain(chain);
        } else {
            validation = EncryptionUtils.validatePayload(payload);
        }

        return new Result(validation, readUid(validation.rawIdentityClaims()));
    }

    private static boolean validateAccountChain(List<String> chain) {
        if (chain.size() != 3) {
            return false;
        }
        Profile profile = TokenChain.check(new String[]{chain.get(1), chain.get(2)});
        return profile != null && STANDARD_ENVIRONMENT.equals(profile.env);
    }

    private static ChainValidationResult validateCertificateChain(List<String> chain) throws Exception {
        if (chain.size() == 1) {
            return EncryptionUtils.validateChain(chain);
        }
        if (chain.size() != 3) {
            throw new IllegalStateException("Unexpected NetEase certificate chain length " + chain.size());
        }

        ECPublicKey currentKey = null;
        Map<String, Object> parsedPayload = null;
        for (String encodedSignature : chain) {
            JsonWebSignature signature = new JsonWebSignature();
            signature.setCompactSerialization(encodedSignature);

            ECPublicKey expectedKey = EncryptionUtils.parseKey(
                    signature.getHeader(HeaderParameterNames.X509_URL));
            if (currentKey == null) {
                currentKey = expectedKey;
            } else if (!currentKey.equals(expectedKey)) {
                throw new IllegalStateException("Received a broken NetEase certificate chain");
            }

            signature.setAlgorithmConstraints(ALGORITHM_CONSTRAINTS);
            signature.setKey(currentKey);
            if (!signature.verifySignature()) {
                throw new IllegalStateException("NetEase certificate signature does not match its payload");
            }

            parsedPayload = JsonUtil.parseJson(signature.getUnverifiedPayload());
            Object identityPublicKey = parsedPayload.get("identityPublicKey");
            if (!(identityPublicKey instanceof String encodedIdentityPublicKey)) {
                throw new IllegalStateException("NetEase certificate is missing identityPublicKey");
            }
            currentKey = EncryptionUtils.parseKey(encodedIdentityPublicKey);
        }

        return new ChainValidationResult(true, parsedPayload);
    }

    private static long readUid(Map<String, Object> claims) {
        Object extraDataValue = claims.get("extraData");
        if (!(extraDataValue instanceof Map<?, ?> extraData)) {
            return 0;
        }
        Object uid = extraData.get("uid");
        if (uid instanceof Number number) {
            return number.longValue();
        }
        if (uid != null) {
            try {
                return Long.parseLong(uid.toString());
            } catch (NumberFormatException ignored) {
                // Invalid UID is treated as absent; the login identity remains usable.
            }
        }
        return 0;
    }

    public record Result(ChainValidationResult validation, long uid) {
    }

    private NeteaseLoginChain() {
    }
}
