package br.udesc.ceavi.progii.avicena.application.patient.retrieve.list;

import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;

public class DefaultListPatientsUseCase extends ListPatientsUseCase {

    private final PatientGateway patients;

    public DefaultListPatientsUseCase(PatientGateway patients) {
        this.patients = patients;
    }

    @Override
    public Pagination<PatientListOutput> execute(SearchQuery query) {
        return patients.findAll(query).map(PatientListOutput::from);
    }
}
