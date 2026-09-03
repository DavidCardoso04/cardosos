package com.cardosos.shared.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** SHA-256 em hexadecimal. Estava copiado no JwtService e no ClientIp. */
public final class Sha256 {

    private Sha256() {
    }

    public static String hex(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            // Faz parte do JDK; se faltar, nao ha nada que a aplicacao possa fazer.
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }
}
