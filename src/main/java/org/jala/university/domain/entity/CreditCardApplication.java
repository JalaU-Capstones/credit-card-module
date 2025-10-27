package org.jala.university.domain.entity;

public final class CreditCardApplication {
    private boolean started;
    private boolean formComplete;
    private boolean documentsAttached;
    private double creditLimit;

    public CreditCardApplication() {
        // By default, the application is not started
        this.started = false;
    }

    public boolean isStarted() {
        return started;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public boolean isFormComplete() {
        return formComplete;
    }

    public void setFormComplete(boolean formComplete) {
        this.formComplete = formComplete;
    }

    public boolean areDocumentsAttached() {
        return documentsAttached;
    }

    public void setDocumentsAttached(boolean documentsAttached) {
        this.documentsAttached = documentsAttached;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(double creditLimit) {
        this.creditLimit = creditLimit;
    }
}
