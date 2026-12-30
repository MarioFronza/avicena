package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.person.AddressData;
import br.udesc.ceavi.progii.avicena.api.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.api.person.PersonData;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Form;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JTextField;

public final class PersonFields {

    private final JTextField name;
    private final JTextField cpf;
    private final JTextField phone;
    private final JComboBox<MaritalStatus> maritalStatus;
    private final JTextField street;
    private final JTextField number;
    private final JTextField complement;
    private final JTextField neighborhood;
    private final JTextField city;
    private final JTextField zipCode;

    public PersonFields(Form form) {
        form.section("Personal data");
        name = form.field("name", "Name", Inputs.text("Full name"));
        cpf = form.field("cpf", "CPF", Inputs.text("000.000.000-00"));
        phone = form.field("phone", "Phone", Inputs.text("(00) 00000-0000"));
        maritalStatus = form.field("maritalStatus", "Marital status", Inputs.choice(MaritalStatus.values(), false));
        form.section("Address (optional)");
        street = form.field("street", "Street", Inputs.text(""));
        number = form.field("number", "Number", Inputs.text(""));
        complement = form.field("complement", "Complement", Inputs.text("Apartment, block..."));
        neighborhood = form.field("neighborhood", "Neighborhood", Inputs.text(""));
        city = form.field("city", "City", Inputs.text(""));
        zipCode = form.field("zipCode", "ZIP code", Inputs.text("00000-000"));
    }

    public PersonData data() {
        return new PersonData(
                name.getText(),
                cpf.getText(),
                phone.getText(),
                (MaritalStatus) maritalStatus.getSelectedItem(),
                new AddressData(
                        street.getText(),
                        number.getText(),
                        complement.getText(),
                        neighborhood.getText(),
                        city.getText(),
                        zipCode.getText()));
    }

    public void fill(PersonData person) {
        name.setText(person.name());
        cpf.setText(person.cpf());
        phone.setText(person.phone());
        maritalStatus.setSelectedItem(person.maritalStatus());
        AddressData address = Optional.ofNullable(person.address())
                .orElseGet(() -> new AddressData(null, null, null, null, null, null));
        street.setText(address.street());
        number.setText(address.number());
        complement.setText(address.complement());
        neighborhood.setText(address.neighborhood());
        city.setText(address.city());
        zipCode.setText(address.zipCode());
    }
}
