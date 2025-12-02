package org.jala.university.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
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

    /**
     * Busca todas las solicitudes de tarjeta de crédito asociadas a un ID de usuario específico.
     *
     * <p>Este método filtra las solicitudes almacenadas en memoria por el ID de usuario.</p>
     *
     * @param userId el {@link UUID} del usuario cuyas solicitudes se desean buscar.
     * @return una {@link List} de {@link CreditCardApplication} que pertenecen al usuario especificado.
     *         Retorna una lista vacía si no se encuentran solicitudes.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para implementar una lógica de filtrado diferente o para buscar en una fuente de datos
     * persistente. Se recomienda llamar a {@code super.findByUserId(userId)} si se desea
     * mantener el comportamiento de filtrado en memoria.</p>
     */
    @Override
    public List<CreditCardApplication> findByUserId(UUID userId) {
        return applications.values().stream()
                .filter(app -> app.getUserId() != null && app.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    /**
     * Busca solicitudes de tarjeta de crédito por ID de usuario y estado.
     *
     * <p>Este método filtra las solicitudes almacenadas en memoria por el ID de usuario
     * y el estado de la solicitud.</p>
     *
     * @param userId el {@link UUID} del usuario cuyas solicitudes se desean buscar.
     * @param status el {@link EstadoSolicitud} por el cual filtrar las solicitudes.
     * @return una {@link List} de {@link CreditCardApplication} que coinciden con el
     *         usuario y el estado especificados. Retorna una lista vacía si no se encuentran solicitudes.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para implementar una lógica de filtrado diferente o para buscar en una fuente de datos
     * persistente. Se recomienda llamar a {@code super.findByUserIdAndStatus(userId, status)}
     * si se desea mantener el comportamiento de filtrado en memoria.</p>
     */
    @Override
    public List<CreditCardApplication> findByUserIdAndStatus(UUID userId, EstadoSolicitud status) {
        return applications.values().stream()
                .filter(app -> app.getUserId() != null && app.getUserId().equals(userId)
                        && app.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Verifica si una solicitud de tarjeta de crédito existe en el repositorio por su ID.
     *
     * <p>Este método comprueba la existencia de una solicitud en el almacenamiento en memoria
     * utilizando su {@link UUID}.</p>
     *
     * @param applicationId el {@link UUID} de la solicitud a verificar.
     * @return {@code true} si la solicitud existe, {@code false} en caso contrario.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para verificar la existencia en una fuente de datos diferente. Se recomienda llamar a
     * {@code super.existsById(applicationId)} si se desea mantener el comportamiento de
     * verificación en memoria.</p>
     */
    @Override
    public boolean existsById(UUID applicationId) {
        return applications.containsKey(applicationId);
    }

    /**
     * Elimina una solicitud de tarjeta de crédito del repositorio por su ID.
     *
     * <p>Este método elimina una solicitud del almacenamiento en memoria utilizando su {@link UUID}.</p>
     *
     * @param applicationId el {@link UUID} de la solicitud a eliminar.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para implementar una lógica de eliminación diferente o para eliminar de una fuente de datos
     * persistente. Se recomienda llamar a {@code super.deleteById(applicationId)} si se desea
     * mantener el comportamiento de eliminación en memoria.</p>
     */
    @Override
    public void deleteById(UUID applicationId) {
        applications.remove(applicationId);
    }
}
