package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;

public interface GetAppointmentByIdUseCase extends UseCase<AppointmentID, AppointmentOutput> {}
