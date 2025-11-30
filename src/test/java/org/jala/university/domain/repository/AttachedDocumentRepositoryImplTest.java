package org.jala.university.domain.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.jala.university.domain.entity.AttachedDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AttachedDocumentRepositoryImplTest {
    @Mock
    private EntityManager mockEntityManager;

    @Mock
    private TypedQuery<AttachedDocument> mockTypedQuery;

    private AttachedDocumentRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        repository = new AttachedDocumentRepositoryImpl(mockEntityManager);
    }

    @Test
    void findBySolicitudId_whenDocumentsExist_shouldReturnDocumentList() {
        // Arrange
        UUID testSolicitudId = UUID.randomUUID();
        List<AttachedDocument> expectedDocuments = List.of(new AttachedDocument());

        when(mockEntityManager.createQuery(anyString(), eq(AttachedDocument.class))).thenReturn(mockTypedQuery);
        when(mockTypedQuery.setParameter("solicitudId", testSolicitudId)).thenReturn(mockTypedQuery);
        when(mockTypedQuery.getResultList()).thenReturn(expectedDocuments);

        // Act
        List<AttachedDocument> result = repository.findBySolicitudId(testSolicitudId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedDocuments, result);
        verify(mockEntityManager).createQuery("SELECT doc FROM AttachedDocument doc WHERE doc.solicitudId = :solicitudId", AttachedDocument.class);
        verify(mockTypedQuery).setParameter("solicitudId", testSolicitudId);
        verify(mockTypedQuery).getResultList();
    }

    @Test
    void findBySolicitudId_whenNoDocumentsExist_shouldReturnEmptyList() {
        //Arrange
        UUID testSolicitudId = UUID.randomUUID();

        when(mockEntityManager.createQuery(anyString(), eq(AttachedDocument.class))).thenReturn(mockTypedQuery);
        when(mockTypedQuery.setParameter("solicitudId", testSolicitudId)).thenReturn(mockTypedQuery);
        when(mockTypedQuery.getResultList()).thenReturn(Collections.emptyList()); // La clave está aquí

        // Act
        List<AttachedDocument> result = repository.findBySolicitudId(testSolicitudId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty(), "La lista debería estar vacía cuando no se encuentran documentos");
        verify(mockEntityManager).createQuery(anyString(), eq(AttachedDocument.class));
        verify(mockTypedQuery).setParameter(anyString(), any());
        verify(mockTypedQuery).getResultList();
    }
}
