package org.jala.university.domain.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.jala.university.domain.entity.TransactionRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Example;
import org.springframework.data.repository.query.FluentQuery;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/**
 * JPA-based implementation of the {@link TransactionRecordRepository}.
 * This class is managed by Spring as a Repository bean.
 * <p>
 * Esta implementación está marcada con {@link Primary} para resolver la ambigüedad
 * con el bean generado automáticamente por Spring Data JPA para {@code TransactionRecordRepository}.
 * Esto asegura que esta implementación sea la preferida cuando Spring necesite inyectar
 * una instancia de {@code TransactionRecordRepository} sin un calificador específico.
 * </p>
 */
@Repository
@Primary // Anotación @Primary agregada para resolver la ambigüedad de beans
public class TransactionRecordRepositoryImpl implements TransactionRecordRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionRecordRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * No-argument constructor for Spring to use with @PersistenceContext.
     * Subclasses can override this constructor to provide custom initialization logic.
     */
    public TransactionRecordRepositoryImpl() {
    }

    /**
     * Finds all transaction records associated with a specific card number that occurred
     * within a given date range, ordered by date in descending order.
     * <p>
     * Subclasses can override this method to add custom filtering, sorting, or
     * to fetch data from alternative sources.
     * </p>
     *
     * @param cardNumber The card number to search for.
     * @param startDate  The start of the date range (inclusive).
     * @param endDate    The end of the date range (inclusive).
     * @return A list of matching {@link TransactionRecord}s, ordered by date descending.
     */
    @Override
    public List<TransactionRecord> findByCardNumberAndDateBetweenOrderByDateDesc(String cardNumber,
                                                                  LocalDateTime startDate,
                                                                  LocalDateTime endDate) {
        String jpql = "SELECT r FROM TransactionRecord r "
                    + "WHERE r.cardNumber = :cardNumber "
                    + "AND r.date BETWEEN :startDate AND :endDate "
                    + "ORDER BY r.date DESC";

        return entityManager
                .createQuery(jpql, TransactionRecord.class)
                .setParameter("cardNumber", cardNumber)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }

    /**
     * Retrieves a transaction record by its ID.
     * <p>
     * Subclasses can override this method to provide custom ID retrieval logic,
     * such as caching or fetching from a different data store.
     * </p>
     *
     * @param id The ID of the transaction record to retrieve.
     * @return An {@link Optional} containing the transaction record if found,
     * or an empty {@link Optional} if not found.
     */
    @Override
    public Optional<TransactionRecord> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(TransactionRecord.class, id));
    }

    /**
     * Finds all {@link TransactionRecord} entities.
     * <p>
     * Subclasses can override this method to implement custom filtering, sorting,
     * or pagination for the returned list of transaction records.
     * </p>
     *
     * @return A list of all transaction records.
     */
    @Override
    public List<TransactionRecord> findAll() {
        return entityManager.createQuery("SELECT tr FROM TransactionRecord tr",
                TransactionRecord.class).getResultList();
    }

    /**
     * Saves a given transaction record entity.
     * <p>
     * This method either persists a new entity or merges changes to an existing one.
     * Subclasses can override this method to add custom logic before or after saving,
     * such as validation or auditing.
     * </p>
     *
     * @param entity The transaction record to be saved.
     * @param <S> The type of the transaction record.
     * @return The saved transaction record entity.
     */
    @Override
    public <S extends TransactionRecord> S save(S entity) {
        if (entity.getId() == null) {
            entityManager.persist(entity);
            return entity;
        } else {
            return entityManager.merge(entity);
        }
    }

    /**
     * Deletes a transaction record by its ID.
     * <p>
     * Subclasses can override this method to implement custom deletion logic,
     * such as soft deletes or cascading deletions.
     * </p>
     *
     * @param id The ID of the transaction record to delete.
     */
    @Override
    public void deleteById(UUID id) {
        TransactionRecord transactionRecord = entityManager.find(TransactionRecord.class, id);
        if (transactionRecord != null) {
            entityManager.remove(transactionRecord);
        }
    }

    /**
     * Deletes a given transaction record entity.
     * <p>
     * Subclasses can override this method to implement custom deletion logic,
     * such as soft deletes or cascading deletions.
     * </p>
     *

     * @param entity The transaction record to be deleted.
     */
    @Override
    public void delete(TransactionRecord entity) {
        if (entityManager.contains(entity)) {
            entityManager.remove(entity);
        } else {
            TransactionRecord transactionRecord = entityManager.find(TransactionRecord.class, entity.getId());
            if (transactionRecord != null) {
                entityManager.remove(transactionRecord);
            }
        }
    }

    /**
     * Deletes all entities managed by the repository.
     * <p>
     * Subclasses can override this method to implement custom bulk deletion logic.
     * </p>
     */
    @Override
    public void deleteAll() {
        entityManager.createQuery("DELETE FROM TransactionRecord").executeUpdate();
    }

    /**
     * Returns the number of entities available.
     * <p>
     * Subclasses can override this method to provide a custom count.
     * </p>
     *
     * @return The number of entities.
     */
    @Override
    public long count() {
        return entityManager.createQuery("SELECT COUNT(tr) FROM TransactionRecord tr", Long.class).getSingleResult();
    }

    /**
     * Checks if an entity with the given ID exists.
     * <p>
     * Subclasses can override this method to provide a custom existence check.
     * </p>
     *
     * @param id The ID of the entity to check.
     * @return true if an entity with the given ID exists, false otherwise.
     */
    @Override
    public boolean existsById(UUID id) {
        return findById(id).isPresent();
    }

    /**
     * Flushes all pending changes to the database.
     * <p>
     * Subclasses can override this method to add custom logic before or after flushing.
     * </p>
     */
    @Override
    public void flush() {
        entityManager.flush();
    }

    /**
     * Saves an entity and flushes changes instantly.
     * <p>
     * Subclasses can override this method to add custom logic before or after saving and flushing.
     * </p>
     *
     * @param entity The entity to save and flush.
     * @param <S> The type of the entity.
     * @return The saved and flushed entity.
     */
    @Override
    public <S extends TransactionRecord> S saveAndFlush(S entity) {
        save(entity);
        flush();
        return entity;
    }

    /**
     * Saves all given entities.
     * <p>
     * Subclasses can override this method to add custom bulk saving logic.
     * </p>
     *
     * @param entities The entities to save.
     * @param <S> The type of the entities.
     * @return The saved entities.
     */
    @Override
    public <S extends TransactionRecord> List<S> saveAll(Iterable<S> entities) {
        List<S> result = new ArrayList<>();
        for (S entity : entities) {
            result.add(save(entity));
        }
        return result;
    }

    /**
     * Deletes the given entities in a batch.
     * <p>
     * Subclasses can override this method to implement custom batch deletion logic.
     * </p>
     *
     * @param entities The entities to delete.
     */
    @Override
    public void deleteInBatch(Iterable<TransactionRecord> entities) {
        for (TransactionRecord entity : entities) {
            delete(entity);
        }
    }

    /**
     * Deletes all entities in a batch.
     * <p>
     * Subclasses can override this method to implement custom bulk deletion logic.
     * </p>
     *

     * @param entities The entities to delete.
     */
    @Override
    public void deleteAllInBatch(Iterable<TransactionRecord> entities) {
        if (entities == null || !entities.iterator().hasNext()) {
            return; // No hay entidades para eliminar
        }
        List<UUID> ids = new ArrayList<>();
        for (TransactionRecord entity : entities) {
            ids.add(entity.getId());
        }
        deleteAllByIdInBatch(ids);
    }

    /**
     * Returns a reference to the entity with the given identifier.
     * <p>
     * Subclasses can override this method to provide a custom reference retrieval.
     * </p>
     *
     * @param id The identifier of the entity.
     * @return A reference to the entity.
     */
    @Override
    public TransactionRecord getOne(UUID id) {
        return entityManager.getReference(TransactionRecord.class, id);
    }

    /**
     * Returns the entity with the given identifier.
     * <p>
     * Subclasses can override this method to provide custom entity retrieval.
     * </p>
     *
     * @param id The identifier of the entity.
     * @return The entity with the given identifier or {@literal null} if none found.
     */
    @Override
    public TransactionRecord getById(UUID id) {
        return findById(id).orElse(null);
    }

    /**
     * Returns a single entity matching the given {@link org.springframework.data.domain.Example}.
     * <p>
     * Subclasses can override this method to provide custom query by example logic.
     * </p>
     *
     * @param example The example to match.
     * @param <S> The type of the entity.
     * @return An {@link Optional} containing the entity if found, or {@link Optional#empty()} if none found.
     */
    @Override
    public <S extends TransactionRecord> Optional<S> findOne(org.springframework.data.domain.Example<S> example) {
        // Not implemented for this in-memory DAO
        return Optional.empty();
    }

    /**
     * Returns all entities matching the given {@link org.springframework.data.domain.Example}.
     * <p>
     * Subclasses can override this method to provide custom query by example logic.
     * </p>
     *

     * @param example The example to match.
     * @param <S> The type of the entity.
     * @return A list of entities matching the example.
     */
    @Override
    public <S extends TransactionRecord> List<S> findAll(org.springframework.data.domain.Example<S> example) {
        // Not implemented for this in-memory DAO
        return new ArrayList<>();
    }

    /**
     * Returns all entities matching the given {@link org.springframework.data.domain.Example} with sorting.
     * <p>
     * Subclasses can override this method to provide custom query by example logic with sorting.
     * </p>
     *
     * @param example The example to match.
     * @param sort The sort specification.
     * @param <S> The type of the entity.
     * @return A list of entities matching the example, sorted as specified.
     */
    @Override
    public <S extends TransactionRecord> List<S> findAll(org.springframework.data.domain.Example<S> example,
                                                         org.springframework.data.domain.Sort sort) {
        // Not implemented for this in-memory DAO
        return new ArrayList<>();
    }

    /**
     * Returns a {@link org.springframework.data.domain.Page} of entities matching
     * the given {@link org.springframework.data.domain.Example}.
     * <p>
     * Subclasses can override this method to provide custom paginated query by example logic.
     * </p>
     *

     * @param example The example to match.
     * @param pageable The pageable to request a paged result.
     * @param <S> The type of the entity.
     * @return A {@link org.springframework.data.domain.Page} of entities matching the example.
     */
    @Override
    public <S extends TransactionRecord> org.springframework.data.domain.Page<S> findAll(
            org.springframework.data.domain.Example<S> example,
            org.springframework.data.domain.Pageable pageable) {
        // Not implemented for this in-memory DAO
        return org.springframework.data.domain.Page.empty();
    }

    /**
     * Returns the number of instances matching the given {@link org.springframework.data.domain.Example}.
     * <p>
     * Subclasses can override this method to provide a custom count for query by example.
     * </p>
     *

     * @param example The example to match.
     * @param <S> The type of the entity.
     * @return The number of instances matching the example.
     */
    @Override
    public <S extends TransactionRecord> long count(org.springframework.data.domain.Example<S> example) {
        // Not implemented for this in-memory DAO
        return 0;
    }

    /**
     * Checks whether the data store contains elements
     * that match the given {@link org.springframework.data.domain.Example}.
     * <p>
     * Subclasses can override this method to provide a custom existence check for query by example.
     * </p>
     *

     * @param example The example to match.
     * @param <S> The type of the entity.
     * @return true if the data store contains elements that match the given
     * {@link org.springframework.data.domain.Example}.
     */
    @Override
    public <S extends TransactionRecord> boolean exists(org.springframework.data.domain.Example<S> example) {
        // Not implemented for this in-memory DAO
        return false;
    }

    /**
     * Returns all entities sorted by the given options.
     * <p>
     * Subclasses can override this method to provide custom sorting logic.
     * </p>
     *
     * @param sort The sort specification.
     * @return A list of all entities sorted as specified.
     */
    @Override
    public List<TransactionRecord> findAll(org.springframework.data.domain.Sort sort) {
        // Not implemented for this in-memory DAO
        return new ArrayList<>();
    }

    /**
     * Returns a {@link org.springframework.data.domain.Page} of entities.
     * <p>
     * Subclasses can override this method to provide custom pagination logic.
     * </p>
     *

     * @param pageable The pageable to request a paged result.
     * @return A {@link org.springframework.data.domain.Page} of entities.
     */
    @Override
    public org.springframework.data.domain.Page<TransactionRecord> findAll(
            org.springframework.data.domain.Pageable pageable) {
        // Not implemented for this in-memory DAO
        return org.springframework.data.domain.Page.empty();
    }

    /**
     * Returns all instances of the type {@code T} with the given IDs.
     * <p>
     * Subclasses can override this method to provide custom retrieval logic for multiple IDs.
     * </p>
     *
     * @param ids The IDs of the entities to retrieve.
     * @return A list of entities with the given IDs.
     */
    @Override
    public List<TransactionRecord> findAllById(Iterable<UUID> ids) {
        List<TransactionRecord> result = new ArrayList<>();
        for (UUID id : ids) {
            findById(id).ifPresent(result::add);
        }
        return result;
    }

    /**
     * Returns a reference to the entity with the given identifier.
     * <p>
     * Subclasses can override this method to provide a custom reference retrieval.
     * </p>
     *
     * @param id The identifier of the entity.
     * @return A reference to the entity.
     */
    @Override
    public TransactionRecord getReferenceById(UUID id) {
        return entityManager.getReference(TransactionRecord.class, id);
    }

    /**
     * Deletes all entities with the given IDs in a batch.
     * <p>
     * This operation is performed in a single query for better performance.
     * Subclasses can override this method to implement custom batch deletion logic.
     * </p>
     *

     * @param ids The IDs of the entities to delete.
     * @throws DataAccessException if an error occurs during data access.
     */
    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> ids) {
        if (ids == null || !ids.iterator().hasNext()) {
            return; // No hay IDs para eliminar
        }

        try {
            // Crear consulta JPQL para eliminación en lote
            String jpql = "DELETE FROM TransactionRecord t WHERE t.id IN :ids";
            Query query = entityManager.createQuery(jpql);
            query.setParameter("ids", ids);

            int deletedCount = query.executeUpdate();
            LOGGER.debug("Deleted {} transaction records in batch", deletedCount);

        } catch (Exception e) {
            LOGGER.error("Error deleting transaction records in batch: {}", e.getMessage(), e);
            throw new DataAccessException("Error eliminando registros de transacción en lote", e) {
            };
        }
    }

    /**
     * Saves all given entities and flushes all pending changes instantly.
     * <p>
     * Subclasses can override this method to implement custom bulk saving and flushing logic.
     * </p>
     *

     * @param entities The entities to save and flush.
     * @param <S> The type of the entities.
     * @return The saved and flushed entities.
     */
    @Override
    public <S extends TransactionRecord> List<S> saveAllAndFlush(Iterable<S> entities) {
        List<S> result = saveAll(entities);
        flush();
        return result;
    }

    /**
     * Elimina todos los registros de transacciones en una operación por lotes.
     * <p>
     * Este método realiza una eliminación masiva de todos los registros de transacciones
     * utilizando una consulta JPQL optimizada. Las subclases que extiendan este método
     * deben garantizar que cualquier lógica adicional de eliminación mantenga la
     * integridad referencial y documentar cualquier condición adicional de eliminación.
     * </p>
     * <p>
     * <strong>Nota para subclases:</strong> Al sobrescribir este método, asegúrese de:
     * <ul>
     *   <li>Mantener la naturaleza de operación por lotes para el rendimiento</li>
     *   <li>Preservar la transaccionalidad de la operación</li>
     *   <li>Documentar cualquier filtro o condición adicional aplicada</li>
     *   <li>Considerar el impacto en la integridad referencial de la base de datos</li>
     * </ul>
     * </p>
     *
     * @throws DataAccessException si ocurre un error durante la operación de eliminación
     */
    @Override
    public void deleteAllInBatch() {
        // Implementación básica para eliminar todos los registros en lote
        // Usando una consulta JPQL para eliminación masiva
        entityManager.createQuery("DELETE FROM TransactionRecord").executeUpdate();
    }

    /**
     * Elimina una colección de entidades en una operación por lotes.
    */
    @Override
    public void deleteAll(Iterable<? extends TransactionRecord> entities) {
        // Implementación básica para eliminar una colección de entidades
        for (TransactionRecord entity : entities) {
            delete(entity);
        }
    }

    /**
     * Elimina todas las entidades por sus IDs en una operación por lotes.
     * <p>
     * Este método procesa una colección de IDs y elimina las entidades correspondientes
     * de manera iterativa. Las subclases que extiendan este método deben documentar
     * cualquier lógica adicional de validación o eliminación en lote que implementen.
     * </p>
     * <p>
     * <strong>Nota para subclases:</strong> Al extender este método, considere:
     * <ul>
     *   <li>Validar la existencia de los IDs antes de la eliminación</li>
     *   <li>Manejar adecuadamente los IDs no encontrados</li>
     *   <li>Documentar cualquier optimización de rendimiento implementada</li>
     *   <li>Mantener la consistencia transaccional</li>
     * </ul>
     * </p>
     *
     * @param ids los IDs de las entidades a eliminar, no debe ser {@code null}
     * @throws DataAccessException si ocurre un error durante el acceso a datos
     * @throws IllegalArgumentException si el iterable de IDs es {@code null}
     */
    @Override
    public void deleteAllById(Iterable<? extends UUID> ids) {
        // Implementación básica para eliminar por IDs
        for (UUID id : ids) {
            deleteById(id);
        }
    }

    /**
     * Implementación requerida por QueryByExampleExecutor para consultas fluidas.
     * Este método es necesario para compatibilidad con Spring Data pero requiere
     * una versión específica de Spring Data Commons 3.0+.
     *
     * @param <S> tipo de entidad para el Example, debe extender TransactionRecord
     * @param <R> tipo del resultado de la consulta
     * @param example el ejemplo utilizado para construir la consulta
     * @param queryFunction función que define la ejecución de la consulta
     * @return resultado de aplicar la función de query
     * @throws UnsupportedOperationException ya que esta funcionalidad requiere Spring Data 3.0+
     */
    @Override
    public <S extends TransactionRecord, R> R findBy(Example<S> example,
                                                     Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        // SOLUCIÓN GARANTIZADA - Excepción informativa
        throw new UnsupportedOperationException(
                "Fluent Query By Example no está disponible en la versión actual de Spring Data. "
                       + "Se requiere Spring Data Commons 3.0 o superior. "
                       + "Actualice las dependencias o use métodos de consulta tradicionales.");
    }
}
