package br.museu.noticias.util;

import org.mindrot.jbcrypt.BCrypt;

public final class SenhaUtil {

    public static final int TAMANHO_MINIMO = 6;

    private SenhaUtil() {
    }

    /** Gera o hash BCrypt (inclui o salt). Nunca guarde a senha em texto puro. */
    public static String hash(String senhaPura) {
        if (senhaPura == null || senhaPura.isEmpty()) {
            throw new IllegalArgumentException("A senha é obrigatória.");
        }
        return BCrypt.hashpw(senhaPura, BCrypt.gensalt(10));
    }

    /** Confere a senha digitada contra o hash gravado. */
    public static boolean verificar(String senhaPura, String hash) {
        if (senhaPura == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(senhaPura, hash);
        } catch (IllegalArgumentException e) {
            return false;   // hash invalido (ex.: placeholder da carga)
        }
    }

    /** Valida a regra de senha. */
    public static void validar(String senhaPura) {
        if (senhaPura == null || senhaPura.length() < TAMANHO_MINIMO) {
            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos " + TAMANHO_MINIMO + " caracteres.");
        }
    }
}