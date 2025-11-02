package org.jala.university.presentation;

import lombok.Getter;
import org.jala.university.commons.presentation.View;

@Getter
public enum CreditCardView {
    MAIN("main-view.fxml"),
    FORMULARIO("Formulario.fxml"),
    ATTACHED_DOCUMENT("attached_document_view.fxml");

    private final View view;

    CreditCardView(String fileName) {
        this.view = new View(fileName);
    }

}
