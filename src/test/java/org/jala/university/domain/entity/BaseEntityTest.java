package org.jala.university.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class BaseEntityTest {
    // Clase de prueba para poder instanciar BaseEntity
    private static class ConcreteEntity extends BaseEntity {}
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
        //Act
        assertEquals(id, entity.getId());
        assertEquals(createAt, entity.getCreatedAt());
        assertEquals(updateAt, entity.getUpdatedAt());
    }
    @Test
    void prePersist_whenIdIsNull_shouldGenerateIdAndSetCreatedAt(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        //Act
        entity.prePersist();
        //Assert
        assertNotNull(entity.getId());
        assertNotNull(entity.getCreatedAt());
    }
    @Test
    void prePersist_whenIdExists_shouldNotOverwriteId(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        UUID id = UUID.randomUUID();
        entity.setId(id);
        //Act
        entity.prePersist();
        //Assert
        assertEquals(id, entity.getId());
        assertNotNull(entity.getCreatedAt());
    }
    @Test
    void preUpdate_shouldSetUpdatedAt(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        //Act
        entity.preUpdate();
        //Assert
        assertNotNull(entity.getUpdatedAt());
    }
    @Test
    void equalsAndHashCode_shouldBeBasedOnId(){
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        ConcreteEntity entity1 = new ConcreteEntity();
        entity1.setId(id1);

        ConcreteEntity entity2 = new ConcreteEntity();
        entity2.setId(id1);

        ConcreteEntity entity3 = new ConcreteEntity();
        entity3.setId(id2);

        ConcreteEntity entity4 = new ConcreteEntity();

        // Act
        // Assert

        // 1. Dos objetos con el mismo ID deben ser iguales y tener el mismo hashCode
        assertTrue(entity1.equals(entity2));
        assertEquals(entity1.hashCode(), entity2.hashCode());

        // 2. Dos objetos con diferente ID no deben ser iguales
        assertFalse(entity1.equals(entity3));
        assertNotEquals(entity1.hashCode(), entity3.hashCode());

        // 3. Un objeto no debe ser igual a null
        assertFalse(entity1.equals(null));

        // 4. Un objeto con ID no debe ser igual a un objeto con ID nulo
        assertFalse(entity1.equals(entity4));
        assertFalse(entity4.equals(entity1));
    }
    @Test
    void equals_whenComparingNull_shouldReturnFalse() {
        // Arrange
        ConcreteEntity entity1 = new ConcreteEntity();
        entity1.setId(UUID.randomUUID());
        ConcreteEntity entity2 = new ConcreteEntity();
        entity2.setId(null);
        // Act
        // Assert
        assertFalse(entity2.equals(entity1));
    }
    @Test
    void equals_whenComparingSameInstance_shouldReturnTrue() {
        // Arrange
        ConcreteEntity entity1 = new ConcreteEntity();
        entity1.setId(UUID.randomUUID());

        // Act
        // Assert
        assertTrue(entity1.equals(entity1));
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
        assertFalse(entity1.equals(entity2));
    }
    @Test
    void toString_shouldReturnStringRepresentation(){
        //Arrange
        ConcreteEntity entity = new ConcreteEntity();
        UUID id = UUID.randomUUID();
        //Act
        entity.setId(id);
        //Assert
        assertEquals("BaseEntity{id=" + id + ", createdAt=" + entity.getCreatedAt() + ", updatedAt=" + entity.getUpdatedAt() + "}", entity.toString());
        assertNotNull(entity.toString());
        assertFalse(entity.toString().isEmpty());
    }
    @Test
    void equals_whenComparingWithDifferentClass_shouldReturnFalse() {
        // Arrange
        ConcreteEntity entity = new ConcreteEntity();
        entity.setId(UUID.randomUUID());
        Object otherObject = new Object(); // Un objeto que NO es ConcreteEntity

        // Act & Assert
        assertFalse(entity.equals(otherObject));
    }
}

