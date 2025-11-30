package org.jala.university.domain.repository;

import org.jala.university.domain.entity.CreditCardApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemorySolicitudRepositoryTest {
    private InMemorySolicitudRepository repository;

    @Mock
    private CreditCardApplication mockApplication; // Mockeamos la entidad

    @BeforeEach
    void setUp() {
        repository = new InMemorySolicitudRepository();
    }
    @Test
    void save_whenApplicationIsAdded_shouldBeInList() {
        // Arrange
        CreditCardApplication appToSave = new CreditCardApplication();
        appToSave.setId(UUID.randomUUID());

        // Act
        repository.save(appToSave);

        // Assert
        List<CreditCardApplication> allApps = repository.findAll();
        assertEquals(1, allApps.size(), "La lista debe contener un elemento después de guardar");
        assertTrue(allApps.contains(appToSave), "La lista debe contener la aplicación que se guardó");
    }

    @Test
    void findById_whenIdExists_shouldReturnOptionalWithApplication() {
        // Arrange
        CreditCardApplication appToFind = new CreditCardApplication();
        UUID testId = UUID.randomUUID();
        appToFind.setId(testId);
        repository.save(appToFind); // Pre-condición: la aplicación ya está en el repo

        // Act
        Optional<CreditCardApplication> resultOpt = repository.findById(testId);

        // Assert
        assertTrue(resultOpt.isPresent(), "Debería encontrar una aplicación con el ID existente");
        assertEquals(appToFind, resultOpt.get(), "La aplicación encontrada debe ser la correcta");
    }
    @Test
    void findById_whenIdDoesNotExist_shouldReturnEmptyOptional() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        Optional<CreditCardApplication> resultOpt = repository
                .findById(nonExistentId);

        // Assert
        assertFalse(resultOpt.isPresent());
    }
    @Test
    void deleteById_whenIdExists_shouldRemoveApplicationFromList(){
        // Arrange
        CreditCardApplication appToDelete = new CreditCardApplication();
        UUID testId = UUID.randomUUID();
        appToDelete.setId(testId);
        repository.save(appToDelete);

        // Act
        repository.deleteById(testId);

        // Assert
        List<CreditCardApplication> allApps = repository.findAll();
        assertFalse(allApps.contains(appToDelete));

    }

}
