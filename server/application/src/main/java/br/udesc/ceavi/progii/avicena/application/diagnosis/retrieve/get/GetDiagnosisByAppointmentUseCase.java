package br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get;

import br.udesc.ceavi.progii.avicena.application.UseCase;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import java.util.Optional;

public abstract class GetDiagnosisByAppointmentUseCase extends UseCase<AppointmentID, Optional<DiagnosisOutput>> {}
