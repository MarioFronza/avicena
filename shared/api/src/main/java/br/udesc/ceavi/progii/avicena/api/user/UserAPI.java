package br.udesc.ceavi.progii.avicena.api.user;

import br.udesc.ceavi.progii.avicena.api.Page;

public interface UserAPI {

    String create(UserRequest request);

    void update(String id, UserRequest request);

    void delete(String id);

    Page<UserResponse> list(int page, int perPage, String terms);

    boolean needsSetup();

    String setUp(String username, String password);
}
