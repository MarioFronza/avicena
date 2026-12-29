package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.user.PasswordHasher;

public class PlainPasswordHasher implements PasswordHasher {

    @Override
    public String hash(String rawPassword) {
        return "hashed:" + rawPassword;
    }

    @Override
    public boolean matches(String rawPassword, String hash) {
        return hash.equals(hash(rawPassword));
    }
}
