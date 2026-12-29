package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.nurse.create.CreateNurseUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.create.DefaultCreateNurseUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.delete.DefaultDeleteNurseUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.delete.DeleteNurseUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.retrieve.get.DefaultGetNurseByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.retrieve.get.GetNurseByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.retrieve.list.DefaultListNursesUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.retrieve.list.ListNursesUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.update.DefaultUpdateNurseUseCase;
import br.udesc.ceavi.progii.avicena.application.nurse.update.UpdateNurseUseCase;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;

public record NurseUseCaseConfig(
        CreateNurseUseCase create,
        UpdateNurseUseCase update,
        DeleteNurseUseCase delete,
        GetNurseByIdUseCase get,
        ListNursesUseCase list) {

    public static NurseUseCaseConfig of(NurseGateway nurses, AppointmentGateway appointments) {
        return new NurseUseCaseConfig(
                new DefaultCreateNurseUseCase(nurses),
                new DefaultUpdateNurseUseCase(nurses),
                new DefaultDeleteNurseUseCase(nurses, appointments),
                new DefaultGetNurseByIdUseCase(nurses),
                new DefaultListNursesUseCase(nurses));
    }
}
