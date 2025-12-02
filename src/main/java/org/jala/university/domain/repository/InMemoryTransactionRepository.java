package org.jala.university.domain.repository;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jala.university.domain.entity.Transaction;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile; // AGREGADO

/**
 * Implementación en memoria del repositorio de transacciones.
 * Proporciona almacenamiento temporal para las transacciones durante el desarrollo o pruebas.
 *
 * <p>Esta implementación utiliza un {@link ConcurrentHashMap} para almacenar las entidades
 * y simula el comportamiento de un repositorio de persistencia. No es final para permitir
 * la creación de proxies por parte de Spring.</p>
 *
 * <p><b>Consideraciones para subclases:</b> Esta clase está diseñada para ser extendida.
 * Las subclases pueden sobrescribir sus métodos para modificar el comportamiento de
 * almacenamiento o recuperación, por ejemplo, para integrar con una base de datos real.
 * Se recomienda llamar a los métodos {@code super} si se desea mantener la funcionalidad
 * básica en memoria y solo extenderla.</p>
 */
@Repository
@Profile("dev") // AGREGADO
public class InMemoryTransactionRepository implements TransactionRepository {

    private final ConcurrentHashMap<UUID, Transaction> transactions = new ConcurrentHashMap<>();

    /**
     * Guarda una transacción en el repositorio en memoria.
     *
     * <p>Si la transacción no tiene un ID asignado, se le generará un nuevo {@link UUID}.
     * La transacción se almacena en un mapa interno usando su ID como clave.
     * Si una transacción con el mismo ID ya existe, será reemplazada.</p>
     *
     * @param transaction la {@link Transaction} a guardar. No debe ser nula.
     * @return la {@link Transaction} guardada, con un ID asignado si era nueva.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases que sobrescriban este método
     * deben manejar la asignación de ID para nuevas transacciones y la lógica de almacenamiento.
     * Se recomienda llamar a {@code super.save(transaction)} si se desea mantener el comportamiento
     * de asignación de ID y almacenamiento en memoria, o implementar una lógica de persistencia completa.</p>
     */
    @Override
    public Transaction save(Transaction transaction) {
        if (transaction.getId() == null) {
            transaction.setId(UUID.randomUUID());
        }
        transactions.put(transaction.getId(), transaction);
        return transaction;
    }

    /**
     * Busca una transacción por su identificador único.
     *
     * <p>Este método recupera una transacción del almacenamiento en memoria utilizando su {@link UUID}.</p>
     *
     * @param id el {@link UUID} de la transacción a buscar. No debe ser nulo.
     * @return la {@link Transaction} si se encuentra, o {@code null} si no.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para buscar transacciones de una fuente de datos diferente. Si se sobrescribe, se debe asegurar
     * que el comportamiento de retorno se mantenga consistente (devolver la transacción o {@code null}).</p>
     */
    @Override
    public Transaction findById(UUID id) {
        return transactions.get(id);
    }
}
