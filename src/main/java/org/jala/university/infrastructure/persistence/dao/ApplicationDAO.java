package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud; // Importar EstadoSolicitud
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
                + "request_number, status, started, form_complete, credit_limit, " // Eliminado 'enviada'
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
                    // Corregido: Convertir String a EstadoSolicitud
                    application.setStatus(EstadoSolicitud.valueOf(resultSet.getString("status")));
                    application.setStarted(resultSet.getBoolean("started"));
                    application.setFormComplete(resultSet.getBoolean("form_complete"));
                    // application.setEnviada(resultSet.getBoolean("enviada")); // Eliminado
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
}
