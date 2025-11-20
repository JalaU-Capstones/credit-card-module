package org.jala.university.application.service;

import org.jala.university.domain.entity.Transaction;
import org.jala.university.application.dto.ReceiptDTO;

public interface ReceiptGeneratorService {
    ReceiptDTO generateReceipt(Transaction tx);
}
