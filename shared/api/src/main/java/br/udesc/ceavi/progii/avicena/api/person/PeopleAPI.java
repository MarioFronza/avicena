package br.udesc.ceavi.progii.avicena.api.person;

import br.udesc.ceavi.progii.avicena.api.Page;

public interface PeopleAPI<REQUEST, RESPONSE> {

    String create(REQUEST request);

    void update(String id, REQUEST request);

    void delete(String id);

    RESPONSE get(String id);

    Page<PersonSummary> list(int page, int perPage, String terms);
}
