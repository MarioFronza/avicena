package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import java.util.List;

public interface ListAppointmentsUseCase extends UseCase<ListAppointmentsCommand, List<AppointmentListOutput>> {}
