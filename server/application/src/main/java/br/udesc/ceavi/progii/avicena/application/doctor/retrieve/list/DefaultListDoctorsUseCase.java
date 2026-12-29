package br.udesc.ceavi.progii.avicena.application.doctor.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;

public class DefaultListDoctorsUseCase extends ListDoctorsUseCase {

    private final DoctorGateway doctors;

    public DefaultListDoctorsUseCase(DoctorGateway doctors) {
        this.doctors = doctors;
    }

    @Override
    public Pagination<DoctorListOutput> execute(SearchQuery query) {
        return doctors.findAll(query).map(DoctorListOutput::from);
    }
}
