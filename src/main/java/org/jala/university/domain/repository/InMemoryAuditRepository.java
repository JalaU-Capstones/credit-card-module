package org.jala.university.domain.repository;

import org.jala.university.domain.entity.AuditLog;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.dao.IncorrectResultSizeDataAccessException;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection; // Added import for Collection
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Implementación en memoria de {@link AuditRepository} para propósitos de prueba
 * o entornos donde no se requiere persistencia real.
 */
public class InMemoryAuditRepository implements AuditRepository {

    private final ConcurrentHashMap<UUID, AuditLog> store = new ConcurrentHashMap<>();

    /**
     * Guarda un log de auditoría.
     *
     * @param entity El log de auditoría a guardar.
     * @return El log de auditoría guardado.
     */
    @Override
    public <S extends AuditLog> S save(S entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        store.put(entity.getId(), entity);
        return entity;
    }

    /**
     * Busca un log de auditoría por su ID.
     *
     * @param uuid El ID del log de auditoría.
     * @return Un Optional que contiene el log de auditoría si se encuentra.
     */
    @Override
    public Optional<AuditLog> findById(UUID uuid) {
        return Optional.ofNullable(store.get(uuid));
    }

    /**
     * Verifica si un log de auditoría existe por su ID.
     *
     * @param uuid El ID del log de auditoría.
     * @return true si existe, false en caso contrario.
     */
    @Override
    public boolean existsById(UUID uuid) {
        return store.containsKey(uuid);
    }

    /**
     * Obtiene todos los logs de auditoría.
     *
     * @return Una lista de todos los logs de auditoría.
     */
    @Override
    public List<AuditLog> findAll() {
        return new ArrayList<>(store.values());
    }

    /**
     * Obtiene todos los logs de auditoría por una lista de IDs.
     *
     * @param uuids Los IDs de los logs de auditoría.
     * @return Una lista de los logs de auditoría encontrados.
     */
    @Override
    public List<AuditLog> findAllById(Iterable<UUID> uuids) {
        List<AuditLog> result = new ArrayList<>();
        for (UUID uuid : uuids) {
            findById(uuid).ifPresent(result::add);
        }
        return result;
    }

    /**
     * Cuenta el número total de logs de auditoría.
     *
     * @return El número total de logs de auditoría.
     */
    @Override
    public long count() {
        return store.size();
    }

    /**
     * Elimina un log de auditoría por su ID.
     *
     * @param uuid El ID del log de auditoría a eliminar.
     */
    @Override
    public void deleteById(UUID uuid) {
        store.remove(uuid);
    }

    /**
     * Elimina un log de auditoría.
     *
     * @param entity El log de auditoría a eliminar.
     */
    @Override
    public void delete(AuditLog entity) {
        store.remove(entity.getId());
    }

    /**
     * Elimina todos los logs de auditoría.
     */
    @Override
    public void deleteAll() {
        store.clear();
    }

    /**
     * Elimina todos los logs de auditoría especificados.
     *
     * @param entities Los logs de auditoría a eliminar.
     */
    @Override
    public void deleteAll(Iterable<? extends AuditLog> entities) {
        for (AuditLog entity : entities) {
            delete(entity);
        }
    }

    /**
     * Elimina todos los logs de auditoría por una lista de IDs.
     *
     * @param uuids Los IDs de los logs de auditoría a eliminar.
     */
    @Override
    public void deleteAllById(Iterable<? extends UUID> uuids) {
        for (UUID uuid : uuids) {
            deleteById(uuid);
        }
    }

    /**
     * Sincroniza el contexto de persistencia subyacente con la base de datos.
     * Esta implementación en memoria no realiza ninguna operación de sincronización real.
     * Puede ser sobrescrito por subclases para implementar un comportamiento específico de flush.
     */
    @Override
    public void flush() {
        // No-op for in-memory
    }

    /**
     * Guarda una entidad y sincroniza el contexto de persistencia.
     * Esta implementación en memoria simplemente llama a {@link #save(AuditLog)}.
     * Las subclases pueden sobrescribir este método para añadir lógica de sincronización
     * si se extiende a una base de datos real.
     *
     * @param entity La entidad a guardar y sincronizar.
     * @param <S>    El tipo de la entidad.
     * @return La entidad guardada.
     */
    @Override
    public <S extends AuditLog> S saveAndFlush(S entity) {
        return save(entity);
    }

    /**
     * Guarda todas las entidades proporcionadas y sincroniza el contexto de persistencia.
     * Esta implementación en memoria simplemente llama a {@link #saveAll(Iterable)}.
     * Las subclases pueden sobrescribir este método para añadir lógica de sincronización
     * si se extiende a una base de datos real.
     *
     * @param entities Las entidades a guardar y sincronizar.
     * @param <S>      El tipo de las entidades.
     * @return Una lista de las entidades guardadas.
     */
    @Override
    public <S extends AuditLog> List<S> saveAllAndFlush(Iterable<S> entities) {
        List<S> result = new ArrayList<>();
        for (S entity : entities) {
            result.add(save(entity));
        }
        return result;
    }

    /**
     * Elimina las entidades dadas en un lote.
     * Esta implementación en memoria simplemente llama a {@link #deleteAll(Iterable)}.
     * Las subclases pueden sobrescribir este método para optimizar la eliminación en lote
     * si se extiende a una base de datos real.
     *
     * @param entities Las entidades a eliminar.
     */
    @Override
    public void deleteInBatch(Iterable<AuditLog> entities) {
        deleteAll(entities);
    }

    /**
     * Elimina todas las entidades en un lote.
     * Esta implementación en memoria simplemente llama a {@link #deleteAll()}.
     * Las subclases pueden sobrescribir este método para optimizar la eliminación en lote
     * si se extiende a una base de datos real.
     *
     * @param entities Las entidades a eliminar.
     */
    @Override
    public void deleteAllInBatch(Iterable<AuditLog> entities) {
        deleteAll(entities);
    }

    /**
     * Elimina todas las entidades en un lote.
     * Esta implementación en memoria simplemente llama a {@link #deleteAll()}.
     */
    @Override
    public void deleteAllInBatch() {
        deleteAll();
    }

    /**
     * Elimina todas las entidades con los IDs dados en un lote.
     * Esta implementación en memoria simplemente llama a {@link #deleteAllById(Iterable)}.
     * Las subclases pueden sobrescribir este método para optimizar la eliminación en lote
     * si se extiende a una base de datos real.
     *
     * @param uuids Los IDs de las entidades a eliminar.
     */
    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> uuids) {
        deleteAllById(uuids);
    }

    /**
     * Devuelve una referencia a la entidad con el ID dado.
     * Esta implementación en memoria simplemente llama a {@link #findById(UUID)}.
     * Las subclases pueden sobrescribir este método para proporcionar una referencia proxy
     * si se extiende a una base de datos real.
     *
     * @param uuid El ID de la entidad.
     * @return La entidad a la que se hace referencia.
     */
    @Override
    public AuditLog getOne(UUID uuid) {
        return findById(uuid).orElse(null);
    }

    /**
     * Devuelve una referencia a la entidad con el ID dado.
     * Esta implementación en memoria simplemente llama a {@link #findById(UUID)}.
     * Las subclases pueden sobrescribir este método para proporcionar una referencia proxy
     * si se extiende a una base de datos real.
     *
     * @param uuid El ID de la entidad.
     * @return La entidad a la que se hace referencia.
     */
    @Override
    public AuditLog getById(UUID uuid) {
        return findById(uuid).orElse(null);
    }

    /**
     * Devuelve una referencia a la entidad con el ID dado.
     * Esta implementación en memoria simplemente llama a {@link #findById(UUID)}.
     * Las subclases pueden sobrescribir este método para proporcionar una referencia proxy
     * si se extiende a una base de datos real.
     *
     * @param uuid El ID de la entidad.
     * @return La entidad a la que se hace referencia.
     */
    @Override
    public AuditLog getReferenceById(UUID uuid) {
        return findById(uuid).orElse(null);
    }

    /**
     * Guarda todas las entidades proporcionadas.
     * Este método es seguro para ser sobrescrito por subclases.
     *
     * @param entities Las entidades a guardar.
     * @param <S>      El tipo de las entidades.
     * @return Una lista de las entidades guardadas.
     */
    @Override
    public <S extends AuditLog> List<S> saveAll(Iterable<S> entities) {
        List<S> result = new ArrayList<>();
        for (S entity : entities) {
            result.add(save(entity));
        }
        return result;
    }

    /**
     * Busca el primer log de auditoría que coincida con los criterios especificados,
     * ordenado por fecha de creación descendente.
     *
     * @param userId           The ID of the user associated with the audit log.
     * @param operationType    The type of operation performed.
     * @param requestReference A reference string for the request.
     * @param createdAt        A timestamp to filter logs that occurred after this time.
     * @return An {@link Optional} containing the most recent matching {@link AuditLog},
     * or {@link Optional#empty()} if no such log is found.
     */
    @Override
    public Optional<AuditLog> findFirstByUserIdAndOperationTypeAndRequestReferenceAndCreatedAtAfterOrderByCreatedAtDesc(
            String userId, String operationType, String requestReference, LocalDateTime createdAt) {
        return store.values().stream()
                .filter(log -> log.getUserId().equals(userId))
                .filter(log -> log.getOperationType().equals(operationType))
                .filter(log -> log.getRequestReference().equals(requestReference))
                .filter(log -> log.getCreatedAt().isAfter(createdAt))
                .sorted(Comparator.comparing(AuditLog::getCreatedAt).reversed())
                .findFirst();
    }

    /**
     * Busca todas las entidades que coinciden con el ejemplo proporcionado.
     * <p>
     * Esta implementación en memoria realiza un filtrado básico basado en las propiedades
     * no nulas del objeto 'probe' dentro del {@code Example}. No soporta todas las
     * opciones avanzadas de {@code ExampleMatcher} (como diferentes tipos de coincidencia
     * de cadenas o ignorar mayúsculas/minúsculas) para mantener la simplicidad.
     * </p>
     *
     * @param example el ejemplo de búsqueda utilizado para filtrar entidades.
     *                Las propiedades no nulas del 'probe' se utilizan para la coincidencia exacta.
     * @param <S>     el tipo de entidad, que debe extender {@link AuditLog}.
     * @return una lista de entidades que coinciden con el criterio de búsqueda.
     * @throws RuntimeException si ocurre un error de reflexión al acceder a las propiedades
     *                          de las entidades para el filtrado.
     */
    @Override
    public <S extends AuditLog> List<S> findAll(Example<S> example) {
        return findAll(example, Sort.unsorted());
    }

    /**
     * Busca todas las entidades que coinciden con el ejemplo proporcionado,
     * aplicando el ordenamiento especificado.
     * <p>
     * Esta implementación en memoria realiza un filtrado básico basado en las propiedades
     * no nulas del objeto 'probe' dentro del {@code Example}. No soporta todas las
     * opciones avanzadas de {@code ExampleMatcher} (como diferentes tipos de coincidencia
     * de cadenas o ignorar mayúsculas/minúsculas) para mantener la simplicidad.
     * El ordenamiento se aplica a las propiedades especificadas en el objeto {@code Sort}.
     * </p>
     *
     * @param example el ejemplo de búsqueda utilizado para filtrar entidades.
     *                Las propiedades no nulas del 'probe' se utilizan para la coincidencia exacta.
     * @param sort    el criterio de ordenamiento a aplicar a los resultados.
     * @param <S>     el tipo de entidad, que debe extender {@link AuditLog}.
     * @return una lista de entidades que coinciden con el criterio de búsqueda,
     * ordenadas según se especifica.
     * @throws RuntimeException si ocurre un error de reflexión al acceder a las propiedades
     *                          de las entidades para el filtrado o el ordenamiento.
     */
    @Override
    public <S extends AuditLog> List<S> findAll(Example<S> example, Sort sort) {
        List<AuditLog> allLogs = new ArrayList<>(store.values());

        // 2. Filtrar usando el Example (matcher)
        Predicate<AuditLog> examplePredicate = log -> {
            S probe = example.getProbe();
            // ExampleMatcher matcher = example.getMatcher(); // Not fully utilized in this simplified version

            try {
                PropertyDescriptor[] probePds = Introspector.getBeanInfo(probe.getClass()).getPropertyDescriptors();
                for (PropertyDescriptor probePd : probePds) {
                    String propertyName = probePd.getName();
                    if ("class".equals(propertyName) || probePd.getReadMethod() == null) {
                        continue;
                    }

                    Object probeValue = probePd.getReadMethod().invoke(probe);

                    if (probeValue != null) {
                        // Get corresponding value from the log object
                        PropertyDescriptor logPd = new PropertyDescriptor(propertyName, AuditLog.class);
                        Method logGetter = logPd.getReadMethod();
                        Object logValue = (logGetter != null) ? logGetter.invoke(log) : null;

                        // Simplified matching: exact equality for non-null probe values
                        if (!Objects.equals(probeValue, logValue)) {
                            return false; // Mismatch found
                        }
                    }
                }
            } catch (IntrospectionException | IllegalAccessException | InvocationTargetException e) {
                // Log the error or rethrow as a specific runtime exception if critical
                System.err.println("Error during Example matching in InMemoryAuditRepository: " + e.getMessage());
                throw new RuntimeException("Failed to apply Example matching due to reflection error", e);
            }
            return true; // All non-null probe properties matched
        };

        List<AuditLog> filteredLogs = allLogs.stream()
                .filter(examplePredicate)
                .collect(Collectors.toList());

        // 3. Aplicar ordenamiento usando Sort
        if (sort.isSorted()) {
            Comparator<AuditLog> comparator = null;
            for (Sort.Order order : sort) {
                Comparator<AuditLog> currentComparator = (log1, log2) -> {
                    try {
                        PropertyDescriptor pd = new PropertyDescriptor(order.getProperty(), AuditLog.class);
                        Method getter = pd.getReadMethod();
                        if (getter == null) {
                            throw new NoSuchMethodException("No getter for property: " + order.getProperty()
                                    + " in AuditLog class.");
                        }
                        Comparable value1 = (Comparable) getter.invoke(log1);
                        Comparable value2 = (Comparable) getter.invoke(log2);
                        return value1.compareTo(value2);
                    } catch (IntrospectionException | IllegalAccessException | InvocationTargetException
                             | NoSuchMethodException e) {
                        throw new RuntimeException("Error comparing properties for sorting: " + order.getProperty(), e);
                    } catch (ClassCastException e) {
                        throw new RuntimeException("Property " + order.getProperty()
                                + " is not Comparable for sorting.", e);
                    }
                };

                if (order.getDirection() == Sort.Direction.DESC) {
                    currentComparator = currentComparator.reversed();
                }

                if (comparator == null) {
                    comparator = currentComparator;
                } else {
                    comparator = comparator.thenComparing(currentComparator);
                }
            }
            if (comparator != null) {
                filteredLogs.sort(comparator);
            }
        }

        // 4. Realizar casting seguro a List<S>
        // This cast is inherently unsafe at runtime if S is not AuditLog,
        // but required by the interface. We assume S is compatible with AuditLog.
        return (List<S>) filteredLogs;
    }

    /**
     * Obtiene todos los logs de auditoría, ordenados según el criterio especificado.
     *
     * @param sort El criterio de ordenamiento a aplicar.
     * @return Una lista de todos los logs de auditoría, ordenados.
     */
    @Override
    public List<AuditLog> findAll(Sort sort) {
        List<AuditLog> allLogs = new ArrayList<>(store.values());

        if (sort.isSorted()) {
            Comparator<AuditLog> comparator = null;
            for (Sort.Order order : sort) {
                Comparator<AuditLog> currentComparator = (log1, log2) -> {
                    try {
                        PropertyDescriptor pd = new PropertyDescriptor(order.getProperty(), AuditLog.class);
                        Method getter = pd.getReadMethod();
                        if (getter == null) {
                            throw new NoSuchMethodException("No getter for property: " + order.getProperty()
                                    + " in AuditLog class.");
                        }
                        Comparable value1 = (Comparable) getter.invoke(log1);
                        Comparable value2 = (Comparable) getter.invoke(log2);
                        return value1.compareTo(value2);
                    } catch (IntrospectionException | IllegalAccessException | InvocationTargetException
                             | NoSuchMethodException e) {
                        throw new RuntimeException("Error comparing properties for sorting: " + order.getProperty(), e);
                    } catch (ClassCastException e) {
                        throw new RuntimeException("Property " + order.getProperty()
                                + " is not Comparable for sorting.", e);
                    }
                };

                if (order.getDirection() == Sort.Direction.DESC) {
                    currentComparator = currentComparator.reversed();
                }

                if (comparator == null) {
                    comparator = currentComparator;
                } else {
                    comparator = comparator.thenComparing(currentComparator);
                }
            }
            if (comparator != null) {
                allLogs.sort(comparator);
            }
        }
        return allLogs;
    }

    /**
     * Returns a {@link Page} of entities meeting the paging restriction provided in the {@code Pageable} object.
     *
     * @param pageable {@link Pageable} object to specify a page request.
     * @return a page of entities.
     */
    @Override
    public Page<AuditLog> findAll(Pageable pageable) {
        List<AuditLog> allLogs = new ArrayList<>(store.values());

        // Apply sorting if present in pageable
        if (pageable.getSort().isSorted()) {
            Comparator<AuditLog> comparator = null;
            for (Sort.Order order : pageable.getSort()) {
                Comparator<AuditLog> currentComparator = (log1, log2) -> {
                    try {
                        PropertyDescriptor pd = new PropertyDescriptor(order.getProperty(), AuditLog.class);
                        Method getter = pd.getReadMethod();
                        if (getter == null) {
                            throw new NoSuchMethodException("No getter for property: " + order.getProperty()
                                    + " in AuditLog class.");
                        }
                        Comparable value1 = (Comparable) getter.invoke(log1);
                        Comparable value2 = (Comparable) getter.invoke(log2);
                        return value1.compareTo(value2);
                    } catch (IntrospectionException | IllegalAccessException | InvocationTargetException
                             | NoSuchMethodException e) {
                        throw new RuntimeException("Error comparing properties for sorting: " + order.getProperty(), e);
                    } catch (ClassCastException e) {
                        throw new RuntimeException("Property " + order.getProperty()
                                + " is not Comparable for sorting.", e);
                    }
                };

                if (order.getDirection() == Sort.Direction.DESC) {
                    currentComparator = currentComparator.reversed();
                }

                if (comparator == null) {
                    comparator = currentComparator;
                } else {
                    comparator = comparator.thenComparing(currentComparator);
                }
            }
            if (comparator != null) {
                allLogs.sort(comparator);
            }
        }

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allLogs.size());

        List<AuditLog> pageContent = new ArrayList<>();
        if (start <= end) {
            pageContent = allLogs.subList(start, end);
        }

        return new PageImpl<>(pageContent, pageable, allLogs.size());
    }

    /**
     * Busca todas las entidades que coinciden con el ejemplo proporcionado,
     * aplicando la paginación especificada.
     *
     * @param example  el ejemplo de búsqueda utilizado para filtrar entidades.
     *                 Las propiedades no nulas del 'probe' se utilizan para la coincidencia exacta.
     * @param pageable la información de paginación a aplicar.
     * @param <S>      el tipo de entidad, que debe extender {@link AuditLog}.
     * @return una página de entidades que coinciden con el criterio de búsqueda.
     * @throws RuntimeException si ocurre un error de reflexión al acceder a las propiedades
     *                          de las entidades para el filtrado o el ordenamiento.
     */
    @Override
    public <S extends AuditLog> Page<S> findAll(Example<S> example, Pageable pageable) {
        List<S> filteredAndSortedList = findAll(example, pageable.getSort());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredAndSortedList.size());

        List<S> pageContent = new ArrayList<>();
        if (start <= end) {
            pageContent = filteredAndSortedList.subList(start, end);
        }

        return new PageImpl<>(pageContent, pageable, filteredAndSortedList.size());
    }

    /**
     * Returns the number of instances of the type {@code S} matching the given {@link Example}.
     *
     * @param example the {@link Example} to count instances for.
     * @param <S>     the type of the entity.
     * @return the number of instances matching the {@link Example}.
     */
    @Override
    public <S extends AuditLog> long count(Example<S> example) {
        return findAll(example).size();
    }

    /**
     * Returns a single entity matching the given {@link Example}.
     *
     * @param example the {@link Example} to check for.
     * @param <S>     the type of the entity.
     * @return an {@link Optional} containing the matching entity, or {@link Optional#empty()}
     * if no entity or more than one entity matches the example.
     */
    @Override
    public <S extends AuditLog> Optional<S> findOne(Example<S> example) {
        List<S> results = findAll(example);
        if (results.size() == 1) {
            return Optional.of(results.get(0));
        }
        return Optional.empty();
    }

    /**
     * Executes a {@link FluentQuery} based on the provided {@link Example}.
     * This method is designed for extension. Subclasses can override this method
     * to provide custom query execution logic.
     *
     * @param example       The example to use for filtering.
     * @param queryFunction The function to apply to the {@link FluentQuery.FetchableFluentQuery}.
     * @param <S>           The type of the entity.
     * @param <R>           The type of the result.
     * @return The result of the query function application.
     */
    @Override
    public <S extends AuditLog, R> R findBy(Example<S> example,
                                            Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        List<S> filteredList = (List<S>) findAll(example); // Reuse existing example filtering
        InMemoryFetchableFluentQueryImpl<S> fluentQuery = new InMemoryFetchableFluentQueryImpl<>(filteredList);
        return queryFunction.apply(fluentQuery);
    }

    /**
     * Returns whether an entity of the type {@code S} exists matching the given {@link Example}.
     *
     * @param example the {@link Example} to check for.
     * @param <S>     the type of the entity.
     * @return {@literal true} if the entity exists, {@literal false} otherwise.
     */
    @Override
    public <S extends AuditLog> boolean exists(Example<S> example) {
        return !findAll(example).isEmpty();
    }

    /**
     * Private static nested class to implement {@link FluentQuery.FetchableFluentQuery}.
     * This helps in reducing the method length of the outer class's findBy method.
     *
     * @param <S> The type of the entity.
     */
    private static class InMemoryFetchableFluentQueryImpl<S> implements FluentQuery.FetchableFluentQuery<S> {
        private List<S> currentList;

        InMemoryFetchableFluentQueryImpl(List<S> initialList) {
            this.currentList = new ArrayList<>(initialList);
        }

        public <P> FluentQuery.FetchableFluentQuery<P> project(Function<S, P> projectionFunction) {
            List<P> projectedList = currentList.stream().map(projectionFunction).collect(Collectors.toList());
            return new InMemoryProjectedFluentQueryImpl<>(projectedList);
        }

        /**
         * Applies a projection to the query results based on the given properties.
         * In this in-memory implementation, this method acts as a no-op as full objects
         * are always available.
         *
         * @param properties The properties to project.
         * @return The current {@link FluentQuery.FetchableFluentQuery} instance.
         */
        @Override
        public FluentQuery.FetchableFluentQuery<S> project(Collection<String> properties) {
            // No-op for in-memory as full objects are always available
            return this;
        }

        @Override
        public FluentQuery.FetchableFluentQuery<S> sortBy(Sort sort) {
            if (sort.isSorted()) {
                Comparator<S> comparator = null;
                for (Sort.Order order : sort) {
                    Comparator<S> currentComparator = (o1, o2) -> {
                        try {
                            PropertyDescriptor pd = new PropertyDescriptor(order.getProperty(), o1.getClass());
                            Method getter = pd.getReadMethod();
                            if (getter == null) {
                                throw new NoSuchMethodException("No getter for property: " + order.getProperty()
                                        + " in " + o1.getClass().getName());
                            }
                            Comparable value1 = (Comparable) getter.invoke(o1);
                            Comparable value2 = (Comparable) getter.invoke(o2);
                            return value1.compareTo(value2);
                        } catch (IntrospectionException | IllegalAccessException | InvocationTargetException
                                 | NoSuchMethodException e) {
                            throw new RuntimeException("Error comparing properties for sorting: "
                                    + order.getProperty(), e);
                        } catch (ClassCastException e) {
                            throw new RuntimeException("Property " + order.getProperty()
                                    + " is not Comparable for sorting.", e);
                        }
                    };

                    if (order.getDirection() == Sort.Direction.DESC) {
                        currentComparator = currentComparator.reversed();
                    }

                    if (comparator == null) {
                        comparator = currentComparator;
                    } else {
                        comparator = comparator.thenComparing(currentComparator);
                    }
                }
                if (comparator != null) {
                    currentList.sort(comparator);
                }
            }
            return this;
        }

        @Override
        public Optional<S> first() {
            return currentList.stream().findFirst();
        }

        @Override
        public S firstValue() {
            return first().orElse(null);
        }

        @Override
        public Optional<S> one() {
            if (currentList.size() == 1) {
                return Optional.of(currentList.get(0));
            }
            return Optional.empty();
        }

        /**
         * Retorna el único resultado de la consulta.
         *
         * @return el único resultado, o {@code null} si no hay resultados
         * @throws IncorrectResultSizeDataAccessException si se encuentra más de un resultado
         */
        public S oneValue() {
            List<S> results = currentList;
            if (results.size() == 1) {
                return results.get(0);
            } else if (results.isEmpty()) {
                return null;
            }
            throw new IncorrectResultSizeDataAccessException(1, results.size());
        }

        @Override
        public List<S> all() {
            return currentList;
        }

        @Override
        public Page<S> page(Pageable pageable) {
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), currentList.size());

            List<S> pageContent = new ArrayList<>();
            if (start <= end) {
                pageContent = currentList.subList(start, end);
            }

            return new PageImpl<>(pageContent, pageable, currentList.size());
        }

        @Override
        public Stream<S> stream() {
            return currentList.stream();
        }

        @Override
        public long count() {
            return currentList.size();
        }

        @Override
        public boolean exists() {
            return !currentList.isEmpty();
        }

        @Override
        public <R> FluentQuery.FetchableFluentQuery<R> as(Class<R> resultType) {
            // For an in-memory mock, we can attempt a cast or throw an exception if the types are incompatible.
            // A more robust implementation might involve a deep copy and mapping.
            // For simplicity, we'll assume direct casting is acceptable for mock purposes,
            // or throw if it's clearly not.
            if (currentList.isEmpty() || resultType.isAssignableFrom(currentList.get(0).getClass())) {
                return new InMemoryProjectedFluentQueryImpl<>((List<R>) currentList);
            } else {
                throw new UnsupportedOperationException("Projection to " + resultType.getName()
                        + " is not directly supported by InMemoryAuditRepository's FluentQuery mock for 'as' method.");
            }
        }

        /**
         * Private static nested class to implement {@link FluentQuery.FetchableFluentQuery} for projected results.
         *
         * @param <P> The type of the projected entity.
         */
        private static class InMemoryProjectedFluentQueryImpl<P> implements FluentQuery.FetchableFluentQuery<P> {
            private List<P> currentProjectedList;

            InMemoryProjectedFluentQueryImpl(List<P> projectedList) {
                this.currentProjectedList = new ArrayList<>(projectedList);
            }

            public <P2> FluentQuery.FetchableFluentQuery<P2> project(Function<P, P2> projectionFunction2) {
                throw new UnsupportedOperationException(
                        "Nested projections are not fully supported in InMemoryAuditRepository's FluentQuery mock.");
            }

            /**
             * Applies a projection to the query results based on the given properties.
             * In this in-memory implementation, this method acts as a no-op as full objects
             * are always available.
             *
             * @param properties The properties to project.
             * @return The current {@link FluentQuery.FetchableFluentQuery} instance.
             */
            @Override
            public FluentQuery.FetchableFluentQuery<P> project(Collection<String> properties) {
                // No-op for in-memory as full objects are always available
                return this;
            }

            @Override
            public FluentQuery.FetchableFluentQuery<P> sortBy(Sort sort) {
                throw new UnsupportedOperationException(
                        "Sorting on projected results is not fully supported "
                                + "in InMemoryAuditRepository's FluentQuery mock.");
            }

            @Override
            public Optional<P> first() {
                return currentProjectedList.stream().findFirst();
            }

            @Override
            public P firstValue() {
                return first().orElse(null);
            }

            @Override
            public Optional<P> one() {
                if (currentProjectedList.size() == 1) {
                    return Optional.of(currentProjectedList.get(0));
                }
                return Optional.empty();
            }

            /**
             * Retorna el único resultado de la consulta.
             *
             * @return el único resultado, o {@code null} si no hay resultados
             * @throws IncorrectResultSizeDataAccessException si se encuentra más de un resultado
             */
            public P oneValue() { // Removed @Override
                List<P> results = currentProjectedList;
                if (results.size() == 1) {
                    return results.get(0);
                } else if (results.isEmpty()) {
                    return null;
                }
                throw new IncorrectResultSizeDataAccessException(1, results.size());
            }

            @Override
            public List<P> all() {
                return currentProjectedList;
            }

            @Override
            public Page<P> page(Pageable pageable) {
                int start = (int) pageable.getOffset();
                int end = Math.min((start + pageable.getPageSize()), currentProjectedList.size());
                List<P> pageContent = new ArrayList<>();
                if (start <= end) {
                    pageContent = currentProjectedList.subList(start, end);
                }
                return new PageImpl<>(pageContent, pageable, currentProjectedList.size());
            }

            @Override
            public Stream<P> stream() {
                return currentProjectedList.stream();
            }

            @Override
            public long count() {
                return currentProjectedList.size();
            }

            @Override
            public boolean exists() {
                return !currentProjectedList.isEmpty();
            }

            @Override
            public <R> FluentQuery.FetchableFluentQuery<R> as(Class<R> resultType) {
                // For an in-memory mock, we can attempt a cast or throw an exception if the types are incompatible.
                // A more robust implementation might involve a deep copy and mapping.
                // For simplicity, we'll assume direct casting is acceptable for mock purposes,
                // or throw if it's clearly not.
                if (currentProjectedList.isEmpty() || resultType.isAssignableFrom(
                        currentProjectedList.get(0).getClass())) {
                    return new InMemoryProjectedFluentQueryImpl<>((List<R>) currentProjectedList);
                } else {
                    throw new UnsupportedOperationException("Projection to " + resultType.getName()
                            + " is not directly supported by InMemoryAuditRepository's "
                            + "FluentQuery mock for 'as' method.");
                }
            }
        }
    }
}
