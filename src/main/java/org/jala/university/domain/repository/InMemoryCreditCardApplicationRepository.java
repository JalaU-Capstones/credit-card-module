package org.jala.university.domain.repository;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jala.university.domain.entity.CreditCardApplication;
import org.springframework.stereotype.Repository;

/**
 * Implementación en memoria del repositorio de solicitudes de tarjetas de crédito.
 * Proporciona almacenamiento temporal para las solicitudes durante el desarrollo o pruebas.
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
public class InMemoryCreditCardApplicationRepository implements CreditCardApplicationRepository {

    private final ConcurrentHashMap<UUID, CreditCardApplication> applications = new ConcurrentHashMap<>();

    /**
     * Guarda una solicitud de tarjeta de crédito en el repositorio en memoria.
     *
     * <p>Si la solicitud no tiene un ID asignado, se le generará un nuevo {@link UUID}.
     * La solicitud se almacena en un mapa interno usando su ID como clave.
     * Si una solicitud con el mismo ID ya existe, será reemplazada.</p>
     *
     * @param application la {@link CreditCardApplication} a guardar. No debe ser nula.
     * @return la {@link CreditCardApplication} guardada, con un ID asignado si era nueva.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases que sobrescriban este método
     * deben manejar la asignación de ID para nuevas solicitudes y la lógica de almacenamiento.
     * Se recomienda llamar a {@code super.save(application)} si se desea mantener el comportamiento
     * de asignación de ID y almacenamiento en memoria, o implementar una lógica de persistencia completa.</p>
     */
    @Override
    public CreditCardApplication save(CreditCardApplication application) {
        if (application.getId() == null) {
            application.setId(UUID.randomUUID());
        }
        applications.put(application.getId(), application);
        return application;
    }

    /**
     * Busca una solicitud de tarjeta de crédito por su identificador único.
     *
     * <p>Este método recupera una solicitud del almacenamiento en memoria utilizando su {@link UUID}.</p>
     *
     * @param id el {@link UUID} de la solicitud a buscar. No debe ser nulo.
     * @return un {@link Optional} que contiene la {@link CreditCardApplication} si se encuentra,
     * o un {@link Optional#empty()} si no.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para buscar solicitudes de una fuente de datos diferente. Si se sobrescribe, se debe asegurar
     * que el comportamiento de retorno ({@link Optional}) se mantenga consistente.</p>
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        return Optional.ofNullable(applications.get(id));
    }
}
