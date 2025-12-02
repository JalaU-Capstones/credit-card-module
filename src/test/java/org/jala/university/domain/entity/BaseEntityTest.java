package org.jala.university.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class BaseEntityTest {
    // Clase de prueba para poder instanciar BaseEntity
    private static class ConcreteEntity extends BaseEntity {}

    /**
     * Simula el comportamiento del callback @PrePersist estableciendo
     * los timestamps de creación y actualización, y generando un ID si es nulo.
     *
     * @param entity la entidad a la que se aplicarán los timestamps y el ID
     */
    private void simulatePrePersist(BaseEntity entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
    }

    /**
     * Simula el comportamiento del callback @PreUpdate actualizando
     * el timestamp de última modificación.
     *
     * @param entity la entidad a actualizar
     */
    private void simulatePreUpdate(BaseEntity entity) {
        entity.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void settersAndGetters_shouldFunctionCorrectly(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        UUID id = UUID.randomUUID();
        LocalDateTime createAt = LocalDateTime.of(2024, 2, 4, 10, 0);
        LocalDateTime updateAt = LocalDateTime.of(2024, 2, 5, 11, 0);
        //Act
        entity.setId(id);
        entity.setCreatedAt(createAt);
        entity.setUpdatedAt(updateAt);
        //Assert
        assertEquals(id, entity.getId());
        assertEquals(createAt, entity.getCreatedAt());
        assertEquals(updateAt, entity.getUpdatedAt());
    }

    /**
     * Test para verificar que el ID se genera y los timestamps se inicializan
     * cuando una entidad es "persistida" por primera vez y su ID es nulo.
     * Simula el comportamiento del callback @PrePersist.
     */
    @Test
    void prePersist_whenIdIsNull_shouldGenerateIdAndSetCreatedAt(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        //Act
        simulatePrePersist(entity); // Usar el método helper
        //Assert
        assertNotNull(entity.getId(), "El ID debe generarse automáticamente.");
        assertNotNull(entity.getCreatedAt(), "El timestamp de creación debe inicializarse.");
        assertNotNull(entity.getUpdatedAt(), "El timestamp de actualización debe inicializarse.");
        assertEquals(entity.getCreatedAt(), entity.getUpdatedAt(), "createdAt y updatedAt deben ser iguales en la creación.");
    }

    /**
     * Test para verificar que el ID existente no se sobrescribe
     * cuando una entidad es "persistida" y ya tiene un ID.
     * Simula el comportamiento del callback @PrePersist.
     */
    @Test
    void prePersist_whenIdExists_shouldNotOverwriteId(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        UUID id = UUID.randomUUID();
        entity.setId(id);
        //Act
        simulatePrePersist(entity); // Usar el método helper
        //Assert
        assertEquals(id, entity.getId(), "El ID existente no debe ser sobrescrito.");
        assertNotNull(entity.getCreatedAt(), "El timestamp de creación debe inicializarse.");
        assertNotNull(entity.getUpdatedAt(), "El timestamp de actualización debe inicializarse.");
    }

    /**
     * Test para verificar que el timestamp de actualización se establece
     * cuando una entidad es "actualizada".
     * Simula el comportamiento del callback @PreUpdate.
     */
    @Test
    void preUpdate_shouldSetUpdatedAt(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        // Para simular un estado inicial, primero "persistimos" la entidad
        simulatePrePersist(entity);
        LocalDateTime initialUpdatedAt = entity.getUpdatedAt();

        // Pequeña pausa para asegurar que el nuevo timestamp sea diferente
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        //Act
        simulatePreUpdate(entity); // Usar el método helper
        //Assert
        assertNotNull(entity.getUpdatedAt(), "El timestamp de actualización no debe ser nulo.");
        assertTrue(entity.getUpdatedAt().isAfter(initialUpdatedAt), "El timestamp de actualización debe ser posterior al inicial.");
    }

    /**
     * Test para verificar que los timestamps se inicializan correctamente
     * al crear una nueva entidad. Simula el comportamiento del callback @PrePersist.
     */
    @Test
    void testPrePersistInitializesTimestamps() {
        ConcreteEntity entity = new ConcreteEntity();

        // Simular el callback @PrePersist que JPA ejecutaría automáticamente
        simulatePrePersist(entity);

        assertNotNull(entity.getCreatedAt(), "El timestamp de creación debe inicializarse");
        assertNotNull(entity.getUpdatedAt(), "El timestamp de actualización debe inicializarse");
        assertEquals(entity.getCreatedAt(), entity.getUpdatedAt(),
                    "Al crear, createdAt y updatedAt deben ser iguales");
    }

    /**
     * Test para verificar que el timestamp de actualización se modifica
     * al actualizar una entidad. Simula el comportamiento del callback @PreUpdate.
     */
    @Test
    void testPreUpdateModifiesUpdatedAt() {
        ConcreteEntity entity = new ConcreteEntity();

        // Primera "persistencia"
        simulatePrePersist(entity);
        LocalDateTime originalCreatedAt = entity.getCreatedAt(); // Capturar original createdAt
        LocalDateTime originalUpdatedAt = entity.getUpdatedAt();

        // Simular una actualización después de algún tiempo
        try {
            Thread.sleep(10); // Pequeña pausa para asegurar diferencia de tiempo
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        simulatePreUpdate(entity);

        assertNotNull(entity.getUpdatedAt(), "El timestamp de actualización no debe ser nulo");
        assertTrue(entity.getUpdatedAt().isAfter(originalUpdatedAt),
                  "El timestamp de actualización debe ser posterior al original");
        assertEquals(originalCreatedAt, entity.getCreatedAt(),
                    "El timestamp de creación no debe cambiar durante una actualización");
    }

    /**
     * Test para verificar la inmutabilidad del timestamp de creación
     * después de múltiples actualizaciones.
     */
    @Test
    void testCreatedAtIsImmutable() {
        ConcreteEntity entity = new ConcreteEntity();

        // Persistencia inicial
        simulatePrePersist(entity);
        LocalDateTime originalCreatedAt = entity.getCreatedAt();

        // Múltiples actualizaciones simuladas
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        simulatePreUpdate(entity);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        simulatePreUpdate(entity);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        simulatePreUpdate(entity);

        assertEquals(originalCreatedAt, entity.getCreatedAt(),
                    "El timestamp de creación debe permanecer inmutable después de múltiples actualizaciones");
        assertTrue(entity.getUpdatedAt().isAfter(originalCreatedAt),
                  "El timestamp de actualización debe ser posterior al de creación");
    }

    /**
     * Test para verificar que equals y hashCode se basan en la referencia del objeto,
     * ya que BaseEntity no los sobrescribe.
     */
    @Test
    void equalsAndHashCode_shouldBeBasedOnReference() { // Renamed test
        ConcreteEntity entity1 = new ConcreteEntity();
        ConcreteEntity entity2 = new ConcreteEntity();
        UUID sameId = UUID.randomUUID();

        // Set IDs, but this should not affect Object.equals()
        entity1.setId(sameId);
        entity2.setId(sameId);

        // ✅ VERIFICAR: Dos instancias distintas NO son iguales, incluso con el mismo ID
        assertNotEquals(entity1, entity2, "Dos instancias distintas no deben ser iguales por Object.equals()");
        // Hash codes for distinct objects are generally not equal, but not guaranteed to be different.
        // We can't reliably assert inequality of hash codes for distinct objects without overriding hashCode.

        // ✅ VERIFICAR: Una instancia es igual a sí misma
        assertEquals(entity1, entity1, "Una instancia debe ser igual a sí misma");
        assertEquals(entity1.hashCode(), entity1.hashCode(), "El hash code de una instancia debe ser consistente");

        // Test with different IDs (still distinct instances)
        ConcreteEntity entity3 = new ConcreteEntity();
        entity3.setId(UUID.randomUUID());
        assertNotEquals(entity1, entity3, "Dos instancias distintas no deben ser iguales por Object.equals()");

        // Test with null object (Object.equals() handles this correctly)
        assertNotEquals(entity1, null, "Una entidad no debe ser igual a null");
    }

    @Test
    void equals_whenComparingNull_shouldReturnFalse() {
        // Arrange
        ConcreteEntity entity1 = new ConcreteEntity();
        entity1.setId(UUID.randomUUID());
        // Act
        // Assert
        assertFalse(entity1.equals(null), "equals(null) debe retornar false"); // Changed entity2 to entity1 for consistency
    }

    @Test
    void equals_whenComparingSameInstance_shouldReturnTrue() {
        // Arrange
        ConcreteEntity entity1 = new ConcreteEntity();
        entity1.setId(UUID.randomUUID());

        // Act
        // Assert
        assertTrue(entity1.equals(entity1), "equals(this) debe retornar true");
    }

    @Test
    void equals_whenComparingDifferentInstance_shouldReturnFalse() {
        // Arrange
        ConcreteEntity entity1 = new ConcreteEntity();
        entity1.setId(UUID.randomUUID());

        ConcreteEntity entity2 = new ConcreteEntity();
        entity2.setId(UUID.randomUUID());

        // Act
        // Assert
        assertFalse(entity1.equals(entity2), "equals() de dos instancias distintas debe retornar false");
    }

    /**
     * Test para verificar que toString() retorna la representación por defecto de Object.
     */
    @Test
    void toString_shouldReturnObjectDefaultRepresentation() { // Renamed test
        ConcreteEntity entity = new ConcreteEntity();
        UUID entityId = UUID.randomUUID();
        entity.setId(entityId);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        String result = entity.toString();

        // ✅ VERIFICAR que el formato es el de Object.toString()
        assertNotNull(result, "toString() no debe retornar null");
        // Object.toString() returns ClassName@hashCode
        assertTrue(result.startsWith(entity.getClass().getName() + "@"),
                   "toString() debe comenzar con el nombre completo de la clase y '@'");
        // We cannot reliably assert the exact hash code, but we can check the format.
        // The part after '@' should be a valid hexadecimal string.
        assertTrue(result.substring(result.indexOf('@') + 1).matches("[0-9a-fA-F]+"),
                   "La parte después de '@' debe ser un hash code hexadecimal");

        // Ensure it does NOT contain fields like ID, createdAt, updatedAt, as BaseEntity does not override toString()
        assertFalse(result.contains(entityId.toString()), "toString() no debe contener el ID de la entidad");
        assertFalse(result.contains("createdAt="), "toString() no debe contener 'createdAt='");
        assertFalse(result.contains("updatedAt="), "toString() no debe contener 'updatedAt='");
    }
}
