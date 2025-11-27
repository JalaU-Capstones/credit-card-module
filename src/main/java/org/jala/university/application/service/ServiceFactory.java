package org.jala.university.application.service;

import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAOImpl;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAOImpl;
import org.jala.university.infrastructure.persistence.dao.TransactionDAO;
import org.jala.university.infrastructure.persistence.dao.TransactionDAOImpl;
import org.jala.university.infrastructure.persistence.storage.FileSystemDocumentStorageService;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;

import javax.sql.DataSource;

public class ServiceFactory {

    private final DataSource dataSource;

    public ServiceFactory(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public final CreditCardService createCreditCardService() {
        CreditCardDAO creditCardDAO = new CreditCardDAOImpl(dataSource);
        TransactionDAO transactionDAO = new TransactionDAOImpl(dataSource);
        CreditCardApplicationDAO creditCardApplicationDAO = new CreditCardApplicationDAOImpl(dataSource);
      return new CreditCardServiceImpl(creditCardDAO, transactionDAO, dataSource, creditCardApplicationDAO);
    }

    public final DocumentStorageService createLocalDocumentStorageService() {
        return new LocalDocumentStorage();
    }

    public final DocumentStorageService createFileSystemDocumentStorageService() {
        // Se añade un argumento String al constructor de FileSystemDocumentStorageService
        return new FileSystemDocumentStorageService("./documents");
    }
}
