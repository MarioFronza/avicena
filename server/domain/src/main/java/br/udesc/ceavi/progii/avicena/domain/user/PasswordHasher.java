package br.udesc.ceavi.progii.avicena.domain.user;

public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String hash);
}
