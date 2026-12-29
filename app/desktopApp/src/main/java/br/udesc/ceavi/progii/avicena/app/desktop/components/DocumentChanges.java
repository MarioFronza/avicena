package br.udesc.ceavi.progii.avicena.app.desktop.components;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public record DocumentChanges(Runnable onChange) implements DocumentListener {

    @Override
    public void insertUpdate(DocumentEvent event) {
        onChange.run();
    }

    @Override
    public void removeUpdate(DocumentEvent event) {
        onChange.run();
    }

    @Override
    public void changedUpdate(DocumentEvent event) {
        onChange.run();
    }
}
