package br.udesc.ceavi.progii.avicena.infrastructure.diagnosis.presenters;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.Values.text;

import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisRequest;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisResponse;
import br.udesc.ceavi.progii.avicena.application.diagnosis.retrieve.get.DiagnosisOutput;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;
import br.udesc.ceavi.progii.avicena.infrastructure.api.FormInput;

public final class DiagnosisApiPresenter {

    private DiagnosisApiPresenter() {}

    public record Reading(VitalSigns vitalSigns, String notes, Conclusion conclusion) {}

    public static Reading read(DiagnosisRequest request, String failure) {
        FormInput input = new FormInput();
        VitalSigns vitalSigns = toVitalSigns(request, input);
        input.throwIfError(failure);
        return new Reading(vitalSigns, FormInput.text(request.notes()), toConclusion(request));
    }

    private static VitalSigns toVitalSigns(DiagnosisRequest request, FormInput input) {
        return new VitalSigns(
                input.decimal("bloodPressure", request.bloodPressure()),
                input.decimal("temperature", request.temperature()),
                input.integer("height", request.height()),
                input.integer("weight", request.weight()));
    }

    private static Conclusion toConclusion(DiagnosisRequest request) {
        return new Conclusion(
                FormInput.text(request.disease()),
                FormInput.text(request.medications()),
                FormInput.text(request.examNotes()),
                FormInput.text(request.description()));
    }

    public static DiagnosisResponse present(DiagnosisOutput output) {
        VitalSigns vitalSigns = output.vitalSigns();
        Conclusion conclusion = output.conclusion();
        return new DiagnosisResponse(
                output.id().toString(),
                output.appointmentId().toString(),
                new DiagnosisRequest(
                        text(vitalSigns.bloodPressure()),
                        text(vitalSigns.temperature()),
                        text(vitalSigns.height()),
                        text(vitalSigns.weight()),
                        output.notes(),
                        conclusion.disease(),
                        conclusion.medications(),
                        conclusion.examNotes(),
                        conclusion.description()));
    }
}
