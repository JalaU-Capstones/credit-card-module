package org.jala.university.domain.entity;

import java.util.UUID;

public final class CreditCardApplication {
    private UUID requestId;
    private String status;
    private boolean started;
    private boolean formComplete;
    private boolean documentsAttached;
    private double creditLimit;

    public CreditCardApplication() {
        // By default, the application is not started
        this.started = false;
        this.status = "CREATED"; // Initial status
    }

    public UUID getRequestId() {
        return requestId;
    }

    public void setRequestId(UUID requestId) {
        this.requestId = requestId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
