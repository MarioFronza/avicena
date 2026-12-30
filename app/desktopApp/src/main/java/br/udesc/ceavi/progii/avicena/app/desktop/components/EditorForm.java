package br.udesc.ceavi.progii.avicena.app.desktop.components;

import java.util.Map;
import javax.swing.JComponent;

public interface EditorForm<REQUEST> {

    JComponent component();

    REQUEST request();

    void showErrors(Map<String, String> errors);
}
