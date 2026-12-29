package br.udesc.ceavi.progii.avicena.infrastructure.configuration.usecases;

import br.udesc.ceavi.progii.avicena.application.doctor.create.CreateDoctorUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.create.DefaultCreateDoctorUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.delete.DefaultDeleteDoctorUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.delete.DeleteDoctorUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.retrieve.get.DefaultGetDoctorByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.retrieve.get.GetDoctorByIdUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.retrieve.list.DefaultListDoctorsUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.retrieve.list.ListDoctorsUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.update.DefaultUpdateDoctorUseCase;
import br.udesc.ceavi.progii.avicena.application.doctor.update.UpdateDoctorUseCase;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;

public record DoctorUseCaseConfig(
        CreateDoctorUseCase create,
        UpdateDoctorUseCase update,
        DeleteDoctorUseCase delete,
        GetDoctorByIdUseCase get,
        ListDoctorsUseCase list) {

    public static DoctorUseCaseConfig of(DoctorGateway doctors, AppointmentGateway appointments) {
        return new DoctorUseCaseConfig(
                new DefaultCreateDoctorUseCase(doctors),
                new DefaultUpdateDoctorUseCase(doctors),
                new DefaultDeleteDoctorUseCase(doctors, appointments),
                new DefaultGetDoctorByIdUseCase(doctors),
                new DefaultListDoctorsUseCase(doctors));
    }
}
