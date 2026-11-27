package com.critical_hit.usuario.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

final class SenhaHasher {

    private static final int ITERACOES = 120_000;
    private static final int BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SenhaHasher() {
    }

    static String gerar(String senha) {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal) + ":" + derivar(senha, sal);
    }

    static boolean confere(String senha, String hash) {
        String[] partes = hash.split(":");
        byte[] sal = Base64.getDecoder().decode(partes[0]);
        return MessageDigest.isEqual(derivar(senha, sal).getBytes(), partes[1].getBytes());
    }

    private static String derivar(String senha, byte[] sal) {
        try {
            var spec = new PBEKeySpec(senha.toCharArray(), sal, ITERACOES, BITS);
            byte[] chave = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(chave);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
