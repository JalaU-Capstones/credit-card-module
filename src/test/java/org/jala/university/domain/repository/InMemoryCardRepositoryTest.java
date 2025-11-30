package org.jala.university.domain.repository;

import org.jala.university.domain.entity.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryCardRepositoryTest {
    private InMemoryCardRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCardRepository();
    }
    @Test
    void save_whenCardHasNoId_shouldAssignIdAndStoreCard(){
        //Arrange
        Card card = new Card();
        //Act
        repository.save(card);
        //Assert
        assertNotNull(card.getId());
    }
    @Test
    void save_whenCardHasId_shouldUpdateExistingCard(){
        //Arrange
        Card card = new Card();
        UUID idCard = UUID.randomUUID();
        card.setId(idCard);
        repository.save(card);
        //Act
        card.setCardHolderName("Test new");
        Card updatedCardName = repository.save(card);
        //Assert
        assertEquals(1, repository.count());
        assertEquals("Test new", updatedCardName.getCardHolderName());
    }
    @Test
    void findByUserId_whenCardExists_shouldReturnCard(){
        //Arrange
        Card card1 = new Card();
        UUID userId1 = UUID.randomUUID();
        card1.setUserId(userId1);
        repository.save(card1);

        Card card2 = new Card();
        UUID userId2 = UUID.randomUUID();
        card2.setUserId(userId2);
        repository.save(card2);
        //Act
        Card foundCard = repository.findByUserId(userId1);
        //Assert
        assertNotNull(foundCard);
        assertEquals(userId1, foundCard.getUserId());
    }
    @Test
    void findByUserId_whenCardDoesNotExist_shouldReturnNull(){
        //Arrange
        Card card1 = new Card();
        UUID userId1 = UUID.randomUUID();
        card1.setUserId(userId1);
        repository.save(card1);
        UUID userId2 = UUID.randomUUID();
        //Act
        Card foundCard = repository.findByUserId(userId2);
        //Assert
        assertNull(foundCard);
    }
    @Test
    void findAll_whenCardsAreAdded_shouldReturnAllCards(){
        //Arrange
        Card card1 = new Card();
        UUID userId1 = UUID.randomUUID();
        card1.setUserId(userId1);
        repository.save(card1);

        Card card2 = new Card();
        UUID userId2 = UUID.randomUUID();
        card2.setUserId(userId2);
        repository.save(card2);
        //Act
        List<Card> allCards = repository.findAll();
        //Assert
        assertNotNull(allCards);
        assertEquals(2, allCards.size());
        assertTrue(allCards.contains(card1));
        assertTrue(allCards.contains(card2));
    }
    @Test
    void existsById_shouldReturnCorrectBooleanValue() {
        // Arrange
        Card card = new Card.Builder().build();
        repository.save(card);
        UUID existingId = card.getId();
        UUID nonExistentId = UUID.randomUUID();
        // Act
        // Assert
        assertTrue(repository.existsById(existingId));
        assertFalse(repository.existsById(nonExistentId));
    }
    @Test
    void saveAll_shouldStoreAllProvidedCards(){
        //Arrange
        Card card1 = new Card();
        UUID userId1 = UUID.randomUUID();
        card1.setUserId(userId1);
        Card card2 = new Card();
        UUID userId2 = UUID.randomUUID();
        card2.setUserId(userId2);
        Card card3 = new Card();
        UUID userId3 = UUID.randomUUID();
        card3.setUserId(userId3);
        //Act
        repository.saveAll(List.of(card1, card2, card3));
        //Assert
        assertEquals(3, repository.count());
        assertTrue(repository.findAll().contains(card1));
        assertTrue(repository.findAll().contains(card2));
        assertTrue(repository.findAll().contains(card3));
        assertTrue(repository.existsById(card1.getId()));
        assertTrue(repository.existsById(card2.getId()));
        assertTrue(repository.existsById(card3.getId()));
    }
    @Test
    void findAllById_shouldReturnOnlyRequestedCards(){
        //Arrange
        Card card1 = new Card();
        UUID userId1 = UUID.randomUUID();
        card1.setUserId(userId1);
        Card card2 = new Card();
        UUID userId2 = UUID.randomUUID();
        card2.setUserId(userId2);
        Card card3 = new Card();
        UUID userId3 = UUID.randomUUID();
        card3.setUserId(userId3);
        repository.saveAll(List.of(card1,card2,card3));
        List<UUID> listaIds = List.of(card1.getId(), card3.getId());
        //Act
        List<Card> foundCards = repository.findAllById(listaIds);
        //Assert
        assertNotNull(foundCards);
        assertEquals(2, foundCards.size());
        assertTrue(foundCards.contains(card1));
        assertTrue(foundCards.contains(card3));
        assertFalse(foundCards.contains(card2));
    }
    @Test
    void deleteById_shouldRemoveOnlySpecifiedCard() {
        // Arrange
        Card cardToDelete = new Card.Builder().build();
        Card cardToKeep = new Card.Builder().build();
        repository.saveAll(List.of(cardToDelete, cardToKeep));
        assertEquals(2, repository.count());

        // Act
        repository.deleteById(cardToDelete.getId());

        // Assert
        assertEquals(1, repository.count());
        assertFalse(repository.existsById(cardToDelete.getId()));
        assertTrue(repository.existsById(cardToKeep.getId()));
    }
    @Test
    void delete_shouldRemoveSpecifiedCard() {
        // Arrange
        Card cardToDelete = new Card.Builder().build();
        Card cardToKeep = new Card.Builder().build();
        repository.saveAll(List.of(cardToDelete, cardToKeep));
        assertEquals(2, repository.count());

        // Act
        repository.delete(cardToDelete);

        // Assert
        assertEquals(1, repository.count());
        assertFalse(repository.existsById(cardToDelete.getId()));
        assertTrue(repository.existsById(cardToKeep.getId()));
    }
    @Test
    void deleteAllById_shouldRemoveOnlySpecifiedCards() {
        // Arrange
        Card card1 = new Card.Builder().build();
        Card card2 = new Card.Builder().build();
        Card cardToKeep = new Card.Builder().build();
        repository.saveAll(List.of(card1, card2, cardToKeep));
        assertEquals(3, repository.count());

        List<UUID> idsToDelete = List.of(card1.getId(), card2.getId());

        // Act
        repository.deleteAllById(idsToDelete);

        // Assert
        assertEquals(1, repository.count());
        assertFalse(repository.existsById(card1.getId()));
        assertFalse(repository.existsById(card2.getId()));
        assertTrue(repository.existsById(cardToKeep.getId()));
    }
    @Test
    void deleteAll_shouldClearTheRepository() {
        // Arrange
        Card card1 = new Card.Builder().build();
        Card card2 = new Card.Builder().build();
        repository.saveAll(List.of(card1, card2));
        assertEquals(2, repository.count());

        // Act
        repository.deleteAll();

        // Assert
        assertEquals(0, repository.count());
        assertTrue(repository.findAll().isEmpty());
    }
    @Test
    void saveAndFlush_shouldBehaveLikeSave() {
        // Arrange
        Card card = new Card.Builder().build();

        // Act
        repository.saveAndFlush(card);

        // Assert
        assertEquals(1, repository.count());
        assertTrue(repository.existsById(card.getId()));
    }
    @Test
    void saveAllAndFlush_shouldBehaveLikeSaveAll() {
        // Arrange
        Card card1 = new Card.Builder().build();
        Card card2 = new Card.Builder().build();

        // Act
        repository.saveAllAndFlush(List.of(card1, card2));

        // Assert
        assertEquals(2, repository.count());
        assertTrue(repository.existsById(card1.getId()));
        assertTrue(repository.existsById(card2.getId()));
    }
    @Test
    void getOne_shouldBehaveLikeFindById() {
        // Arrange
        Card card = new Card.Builder().build();
        repository.save(card);

        // Act
        Card foundCard = repository.getOne(card.getId());
        Card notFoundCard = repository.getOne(UUID.randomUUID());

        // Assert
        assertEquals(card, foundCard);
        assertNull(notFoundCard);
    }
    @Test
    void getById_whenIdExists_shouldReturnCard() {
        // Arrange
        Card card = new Card.Builder().build();
        repository.save(card);

        // Act
        Card foundCard = repository.getById(card.getId());

        // Assert
        assertEquals(card, foundCard);
    }
    @Test
    void getById_whenIdDoesNotExist_shouldThrowException() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        // Assert
        assertThrows(Exception.class, () -> {
            repository.getById(nonExistentId);
        }, "getById debe lanzar una excepción si el ID no existe");
    }
    @Test
    void deleteAll_withIterable_shouldRemoveSpecifiedCards() {
        // Arrange
        Card card1 = new Card.Builder().build();
        Card card2 = new Card.Builder().build();
        Card cardToKeep = new Card.Builder().build();
        repository.saveAll(List.of(card1, card2, cardToKeep));

        // Act
        repository.deleteAll(List.of(card1, card2));

        // Assert
        assertEquals(1, repository.count());
        assertTrue(repository.existsById(cardToKeep.getId()));
    }
    @Test
    void deleteAllInBatch_shouldClearTheRepository() {
        // Arrange
        repository.save(new Card.Builder().build());
        repository.save(new Card.Builder().build());

        // Act
        repository.deleteAllInBatch();

        // Assert
        assertEquals(0, repository.count());
    }
    @Test
    void deleteAllInBatch_variants_shouldClearRepository() {
        // Arrange
        Card card1 = new Card.Builder().build();
        Card card2 = new Card.Builder().build();
        repository.saveAll(List.of(card1, card2));
        assertEquals(2, repository.count());

        // Act 1: Probar deleteAllInBatch(Iterable<Card>)
        repository.deleteAllInBatch(List.of(card1));

        // Assert 1
        assertEquals(1, repository.count());
        assertFalse(repository.existsById(card1.getId()));
    }
    @Test
    void deleteAllByIdInBatch_shouldRemoveOnlySpecifiedCards() {
        // Arrange
        Card card1 = new Card.Builder().build();
        Card card2 = new Card.Builder().build();
        Card cardToKeep = new Card.Builder().build();
        repository.saveAll(List.of(card1, card2, cardToKeep));
        assertEquals(3, repository.count(), "Pre-condición: El repositorio debe tener 3 tarjetas");

        // Crear una lista con los IDs de las tarjetas a borrar
        List<UUID> idsToDelete = List.of(card1.getId(), card2.getId());

        // Act
        repository.deleteAllByIdInBatch(idsToDelete);

        // Assert
        assertEquals(1, repository.count(), "El contador debería ser 1 después del borrado");
        assertFalse(repository.existsById(card1.getId()), "card1 no debería existir");
        assertFalse(repository.existsById(card2.getId()), "card2 no debería existir");
        assertTrue(repository.existsById(cardToKeep.getId()), "cardToKeep todavía debería existir");
    }
    @Test
    void flush_shouldDoNothingAndNotThrowException() {
        // Arrange
        repository.save(new Card.Builder().build());
        assertEquals(1, repository.count());

        // Act & Assert
        // La prueba principal es verificar que llamar a flush() no lanza una excepción.
        assertDoesNotThrow(() -> {
            repository.flush();
        });

        // Assert adicional: Verificar que el estado del repositorio no ha cambiado.
        assertEquals(1, repository.count());
    }
    @Test
    void getReferenceById_whenIdExists_shouldReturnCard() {
        // Arrange
        Card card = new Card.Builder().build();
        repository.save(card);

        // Act
        Card foundCard = repository.getReferenceById(card.getId());

        // Assert
        assertEquals(card, foundCard);
    }
    @Test
    void getReferenceById_whenIdDoesNotExist_shouldThrowException() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act & Assert
        assertThrows(Exception.class, () -> {
            repository.getReferenceById(nonExistentId);
        });
    }
    @Test
    void findAll_withSort_shouldReturnEmptyList() {
        // Arrange
        Sort sort = Sort.by("id");
        // Act
        List<Card> foundCards = repository.findAll(sort);
        // Assert
        assertTrue(foundCards.isEmpty());
    }

    @Test
    void findAll_withPageable_shouldReturnEmptyPage() {
        // Arrange
        Pageable pageable = Pageable.ofSize(10);
        // Act
        Page<Card> foundPage = repository.findAll(pageable);
        // Assert
        assertTrue(foundPage.isEmpty());
    }

    @Test
    void findAll_withExample_shouldReturnEmptyList() {
        // Arrange
        Example<Card> example = Example.of(new Card.Builder().build());
        // Act
        List<Card> foundCards = repository.findAll(example);
        // Assert
        assertTrue(foundCards.isEmpty());
    }

    @Test
    void findAll_withExampleAndSort_shouldReturnEmptyList() {
        // Arrange
        Example<Card> example = Example.of(new Card.Builder().build());
        Sort sort = Sort.by("id");
        // Act
        List<Card> foundCards = repository.findAll(example, sort);
        // Assert
        assertTrue(foundCards.isEmpty());
    }

    @Test
    void findOne_withExample_shouldReturnEmptyOptional() {
        // Arrange
        Example<Card> example = Example.of(new Card.Builder().build());
        // Act
        Optional<Card> foundCard = repository.findOne(example);
        // Assert
        assertTrue(foundCard.isEmpty());
    }

    @Test
    void findAll_withExampleAndPageable_shouldReturnEmptyPage() {
        // Arrange
        Example<Card> example = Example.of(new Card.Builder().build());
        Pageable pageable = Pageable.ofSize(10);
        // Act
        Page<Card> foundPage = repository.findAll(example, pageable);
        // Assert
        assertTrue(foundPage.isEmpty());
    }

    @Test
    void count_withExample_shouldReturnZero() {
        // Arrange
        Example<Card> example = Example.of(new Card.Builder().build());
        // Act
        long count = repository.count(example);
        // Assert
        assertEquals(0, count);
    }

    @Test
    void exists_withExample_shouldReturnFalse() {
        // Arrange
        Example<Card> example = Example.of(new Card.Builder().build());
        // Act
        boolean exists = repository.exists(example);
        // Assert
        assertFalse(exists);
    }

    @Test
    void findBy_shouldThrowUnsupportedOperationException() {
        // Arrange
        Example<Card> unEjemploDeConsulta = Example.of(new Card());
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> {
            repository.findBy(unEjemploDeConsulta, q -> null);
        }, "El método findBy debe lanzar UnsupportedOperationException");
    }
}
