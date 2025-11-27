package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object for handling credit card application data.
 * Not intended for manual extension — used by Spring proxy generation.
 */
@Repository
public class ApplicationDAO {

    private final DataSource dataSource;

    // Constants for PreparedStatement parameter indices
    private static final int PARAM_ID = 1;
    private static final int PARAM_CREATED_AT = 2;
    private static final int PARAM_UPDATED_AT = 3;
    private static final int PARAM_REQUEST_NUMBER = 4;
    private static final int PARAM_STATUS = 5;
    private static final int PARAM_STARTED = 6;
    private static final int PARAM_FORM_COMPLETE = 7;
    private static final int PARAM_CREDIT_LIMIT = 8;
    private static final int PARAM_DOCUMENT_TYPE = 9;
    private static final int PARAM_DOCUMENT_NUMBER = 10;
    private static final int PARAM_FULL_NAME = 11;
    private static final int PARAM_DATE_OF_BIRTH = 12;
    private static final int PARAM_COUNTRY_OF_BIRTH = 13;
    private static final int PARAM_MARITAL_STATUS = 14;
    private static final int PARAM_PHONE_NUMBER = 15;
    private static final int PARAM_EMAIL = 16;
    private static final int PARAM_REFERENCE_NAME = 17;
    private static final int PARAM_REFERENCE_RELATIONSHIP = 18;
    private static final int PARAM_REFERENCE_PHONE_NUMBER = 19;
    private static final int PARAM_ADDRESS_COUNTRY = 20;
    private static final int PARAM_ADDRESS_CITY = 21;
    private static final int PARAM_ADDRESS_ZIP_CODE = 22;
    private static final int PARAM_ADDRESS_STREET = 23;
    private static final int PARAM_ADDRESS_NUMBER = 24;
    private static final int PARAM_ADDRESS_ZONE = 25;
    private static final int PARAM_HOUSING_TYPE = 26;
    private static final int PARAM_EMPLOYMENT_STATUS = 27;
    private static final int PARAM_COMPANY_NAME = 28;
    private static final int PARAM_POSITION = 29;
    private static final int PARAM_EMPLOYMENT_TENURE_MONTHS = 30;
    private static final int PARAM_CONTRACT_TYPE = 31;
    private static final int PARAM_MONTHLY_INCOME = 32;
    private static final int PARAM_INCOME_CURRENCY = 33;
    private static final int PARAM_OTHER_INCOME = 34;
    private static final int PARAM_TOTAL_INCOME = 35;
    private static final int PARAM_ACCOUNT_BALANCE = 36;
    private static final int PARAM_ACCOUNT_BALANCE_CURRENCY = 37;
    private static final int PARAM_MONTHLY_EXPENSES = 38;
    private static final int PARAM_PAYMENT_CAPACITY = 39;
    private static final int PARAM_MAX_CREDIT_LIMIT = 40;
    private static final int PARAM_CARD_TYPE_REQUESTED = 41;
    private static final int PARAM_TERMS_ACCEPTED = 42;
    private static final int PARAM_DATA_PROCESSING_CONSENT = 43;
    private static final int PARAM_ACCOUNT_ID = 44;
    private static final int PARAM_USER_ID = 45;
    private static final int PARAM_SUBMITTED_AT = 46;


    /**
     * Constructs a new ApplicationDAO.
     *
     * @param dataSource The database DataSource.
     */
    public ApplicationDAO(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Retrieves a list of credit card applications for a given user.
     *
     * @param userId The ID of the user.
     * @return A list of credit card applications.
     * @throws SQLException if a database access error occurs.
     */
    public List<CreditCardApplication> getApplicationsByUserId(final UUID userId) throws SQLException {
        final List<CreditCardApplication> applications = new ArrayList<>();
        final String query = "SELECT "
                + "id, created_at, updated_at, "
                + "request_number, status, started, form_complete, credit_limit, "
                + "document_type, document_number, full_name, date_of_birth, country_of_birth, "
                + "marital_status, phone_number, reference_name, reference_relationship, "
                + "reference_phone_number, address_country, address_city, address_zip_code, "
                + "address_street, address_number, address_zone, housing_type, employment_status, "
                + "company_name, position, employment_tenure_months, contract_type, monthly_income, "
                + "income_currency, other_income, total_income, account_balance, account_balance_currency, "
                + "card_type_requested, terms_accepted, data_processing_consent, account_id, user_id, "
                + "submitted_at "
                + "FROM credit_card_application WHERE user_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setObject(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    CreditCardApplication application = new CreditCardApplication();
                    // BaseEntity fields
                    application.setId((UUID) resultSet.getObject("id"));
                    application.setCreatedAt(resultSet.getObject("created_at", LocalDateTime.class));
                    application.setUpdatedAt(resultSet.getObject("updated_at", LocalDateTime.class));

                    // CreditCardApplication specific fields
                    application.setRequestNumber(resultSet.getString("request_number"));
                    application.setStatus(EstadoSolicitud.valueOf(resultSet.getString("status")));
                    application.setStarted(resultSet.getBoolean("started"));
                    application.setFormComplete(resultSet.getBoolean("form_complete"));
                    application.setCreditLimit(resultSet.getObject("credit_limit", Double.class));
                    application.setDocumentType(resultSet.getString("document_type"));
                    application.setDocumentNumber(resultSet.getString("document_number"));
                    application.setFullName(resultSet.getString("full_name"));
                    application.setDateOfBirth(resultSet.getObject("date_of_birth", java.time.LocalDate.class));
                    application.setCountryOfBirth(resultSet.getString("country_of_birth"));
                    application.setMaritalStatus(resultSet.getString("marital_status"));
                    application.setPhoneNumber(resultSet.getString("phone_number"));
                    application.setReferenceName(resultSet.getString("reference_name"));
                    application.setReferenceRelationship(resultSet.getString("reference_relationship"));
                    application.setReferencePhoneNumber(resultSet.getString("reference_phone_number"));
                    application.setAddressCountry(resultSet.getString("address_country"));
                    application.setAddressCity(resultSet.getString("address_city"));
                    application.setAddressZipCode(resultSet.getString("address_zip_code"));
                    application.setAddressStreet(resultSet.getString("address_street"));
                    application.setAddressNumber(resultSet.getString("address_number"));
                    application.setAddressZone(resultSet.getString("address_zone"));
                    application.setHousingType(resultSet.getString("housing_type"));
                    application.setEmploymentStatus(resultSet.getString("employment_status"));
                    application.setCompanyName(resultSet.getString("company_name"));
                    application.setPosition(resultSet.getString("position"));
                    application.setEmploymentTenureMonths(resultSet.getObject(
                            "employment_tenure_months", Integer.class));
                    application.setContractType(resultSet.getString("contract_type"));
                    application.setMonthlyIncome(resultSet.getObject("monthly_income", Double.class));
                    application.setIncomeCurrency(resultSet.getString("income_currency"));
                    application.setOtherIncome(resultSet.getObject("other_income", Double.class));
                    application.setTotalIncome(resultSet.getObject("total_income", Double.class));
                    application.setAccountBalance(resultSet.getObject("account_balance", Double.class));
                    application.setAccountBalanceCurrency(resultSet.getString("account_balance_currency"));
                    application.setCardTypeRequested(CardType.valueOf(resultSet.getString("card_type_requested")));
                    application.setTermsAccepted(resultSet.getBoolean("terms_accepted"));
                    application.setDataProcessingConsent(resultSet.getBoolean("data_processing_consent"));
                    application.setAccountId((UUID) resultSet.getObject("account_id"));
                    application.setUserId((UUID) resultSet.getObject("user_id"));
                    application.setSubmittedAt(resultSet.getObject("submitted_at", LocalDateTime.class));

                    applications.add(application);
                }
            }
        }
        return applications;
    }

    /**
     * Saves a credit card application to the database.
     *
     * @param application The credit card application to save.
     * @throws SQLException if a database access error occurs.
     */
    public void save(final CreditCardApplication application) throws SQLException {
        final String insertQuery = "INSERT INTO credit_card_application ("
                + "id, created_at, updated_at, request_number, status, started, form_complete, credit_limit, "
                + "document_type, document_number, full_name, date_of_birth, country_of_birth, "
                + "marital_status, phone_number, email, reference_name, reference_relationship, "
                + "reference_phone_number, address_country, address_city, address_zip_code, "
                + "address_street, address_number, address_zone, housing_type, employment_status, "
                + "company_name, position, employment_tenure_months, contract_type, monthly_income, "
                + "income_currency, other_income, total_income, account_balance, account_balance_currency, "
                + "monthly_expenses, payment_capacity, max_credit_limit, card_type_requested, "
                + "terms_accepted, data_processing_consent, account_id, user_id, submitted_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(insertQuery)) {

            // Set BaseEntity fields
            statement.setObject(PARAM_ID, application.getId());
            statement.setObject(PARAM_CREATED_AT, application.getCreatedAt());
            statement.setObject(PARAM_UPDATED_AT, application.getUpdatedAt());

            // Set CreditCardApplication specific fields
            statement.setString(PARAM_REQUEST_NUMBER, application.getRequestNumber());
            statement.setString(PARAM_STATUS, application.getStatus().name());
            statement.setBoolean(PARAM_STARTED, application.isStarted());
            statement.setBoolean(PARAM_FORM_COMPLETE, application.isFormComplete());
            statement.setObject(PARAM_CREDIT_LIMIT, application.getCreditLimit());
            statement.setString(PARAM_DOCUMENT_TYPE, application.getDocumentType());
            statement.setString(PARAM_DOCUMENT_NUMBER, application.getDocumentNumber());
            statement.setString(PARAM_FULL_NAME, application.getFullName());
            statement.setObject(PARAM_DATE_OF_BIRTH, application.getDateOfBirth());
            statement.setString(PARAM_COUNTRY_OF_BIRTH, application.getCountryOfBirth());
            statement.setString(PARAM_MARITAL_STATUS, application.getMaritalStatus());
            statement.setString(PARAM_PHONE_NUMBER, application.getPhoneNumber());
            statement.setString(PARAM_EMAIL, application.getEmail());
            statement.setString(PARAM_REFERENCE_NAME, application.getReferenceName());
            statement.setString(PARAM_REFERENCE_RELATIONSHIP, application.getReferenceRelationship());
            statement.setString(PARAM_REFERENCE_PHONE_NUMBER, application.getReferencePhoneNumber());
            statement.setString(PARAM_ADDRESS_COUNTRY, application.getAddressCountry());
            statement.setString(PARAM_ADDRESS_CITY, application.getAddressCity());
            statement.setString(PARAM_ADDRESS_ZIP_CODE, application.getAddressZipCode());
            statement.setString(PARAM_ADDRESS_STREET, application.getAddressStreet());
            statement.setString(PARAM_ADDRESS_NUMBER, application.getAddressNumber());
            statement.setString(PARAM_ADDRESS_ZONE, application.getAddressZone());
            statement.setString(PARAM_HOUSING_TYPE, application.getHousingType());
            statement.setString(PARAM_EMPLOYMENT_STATUS, application.getEmploymentStatus());
            statement.setString(PARAM_COMPANY_NAME, application.getCompanyName());
            statement.setString(PARAM_POSITION, application.getPosition());
            statement.setObject(PARAM_EMPLOYMENT_TENURE_MONTHS, application.getEmploymentTenureMonths());
            statement.setString(PARAM_CONTRACT_TYPE, application.getContractType());
            statement.setObject(PARAM_MONTHLY_INCOME, application.getMonthlyIncome());
            statement.setString(PARAM_INCOME_CURRENCY, application.getIncomeCurrency());
            statement.setObject(PARAM_OTHER_INCOME, application.getOtherIncome());
            statement.setObject(PARAM_TOTAL_INCOME, application.getTotalIncome());
            statement.setObject(PARAM_ACCOUNT_BALANCE, application.getAccountBalance());
            statement.setString(PARAM_ACCOUNT_BALANCE_CURRENCY, application.getAccountBalanceCurrency());
            statement.setObject(PARAM_MONTHLY_EXPENSES, application.getMonthlyExpenses());
            statement.setObject(PARAM_PAYMENT_CAPACITY, application.getPaymentCapacity());
            statement.setObject(PARAM_MAX_CREDIT_LIMIT, application.getMaxCreditLimit());
            statement.setString(PARAM_CARD_TYPE_REQUESTED, application.getCardTypeRequested().name());
            statement.setBoolean(PARAM_TERMS_ACCEPTED, application.isTermsAccepted());
            statement.setBoolean(PARAM_DATA_PROCESSING_CONSENT, application.isDataProcessingConsent());
            statement.setObject(PARAM_ACCOUNT_ID, application.getAccountId());
            statement.setObject(PARAM_USER_ID, application.getUserId());
            statement.setObject(PARAM_SUBMITTED_AT, application.getSubmittedAt());

            statement.executeUpdate();
        }
    }
}
