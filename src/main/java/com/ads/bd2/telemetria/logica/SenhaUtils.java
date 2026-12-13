package com.ads.bd2.telemetria.logica;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SenhaUtils {

    public static String gerarHash(String senha) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = calcularHash(senha, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificarSenha(String senha, String senhaHash) {
        String[] partes = senhaHash.split(":");

        byte[] salt = Base64.getDecoder().decode(partes[0]);
        byte[] hashOriginal = Base64.getDecoder().decode(partes[1]);

        byte[] hashCalculado = calcularHash(senha, salt);

        return MessageDigest.isEqual(hashOriginal, hashCalculado);
    }

    private static byte[] calcularHash(String senha, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, 600000, 256);

        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Erro ao proteger senha", e);
        } finally {
            spec.clearPassword();
        }
    }
}
