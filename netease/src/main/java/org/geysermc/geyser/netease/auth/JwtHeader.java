package org.geysermc.geyser.netease.auth;

/** JWT header：算法与签名公钥地址。 */
class JwtHeader {

    String x5u;
    String alg;

    private JwtHeader() {
    }
}
