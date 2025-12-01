package org.jala.university.domain.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.enums.CardStatus;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile; // AGREGADO

@Repository
@Profile("dev") // AGREGADO
public class InMemoryCardRepository implements CardRepository {

    private final ConcurrentHashMap<UUID, Card> cards = new ConcurrentHashMap<>();

    /**
     * Busca todas las tarjetas activas asociadas a un ID de usuario específico.
     *
     * <p>Este método filtra las tarjetas almacenadas en memoria para encontrar aquellas
     * que pertenecen al usuario dado y que tienen un estado {@link CardStatus#ACTIVE}.</p>
     *
     * @param userId el ID del usuario cuyas tarjetas activas se desean buscar. No debe ser nulo.
     * @return una lista de {@link Card} activas asociadas al usuario.
     * Retorna una lista vacía si no se encuentran tarjetas.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para implementar una lógica de filtrado diferente o para buscar tarjetas de una fuente de datos alternativa.
     * Si se sobrescribe, se recomienda mantener la semántica de buscar tarjetas activas por usuario.</p>
     */
    @Override
    public List<Card> findActiveByUserId(UUID userId) {
        return cards.values().stream()
                .filter(card -> card.getUserId().equals(userId) && card.getStatus() == CardStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    /**
     * Busca una tarjeta por su identificador único.
     *
     * <p>Este método recupera una tarjeta del almacenamiento en memoria utilizando su {@link UUID}.</p>
     *
     * @param id el {@link UUID} de la tarjeta a buscar. No debe ser nulo.
     * @return un {@link Optional} que contiene la {@link Card} si se encuentra, o un {@link Optional#empty()} si no.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para buscar tarjetas de una fuente de datos diferente. Si se sobrescribe, se debe asegurar
     * que el comportamiento de retorno ({@link Optional}) se mantenga consistente.</p>
     */
    @Override
    public Optional<Card> findById(UUID id) {
        return Optional.ofNullable(cards.get(id));
    }

    /**
     * Guarda una nueva tarjeta en el repositorio o actualiza una existente si el ID ya está presente.
     *
     * <p>Si la tarjeta proporcionada no tiene un ID, se le asigna un nuevo {@link UUID} antes de guardarla.
     * La tarjeta se almacena en un mapa interno.</p>
     *
     * @param card la {@link Card} a guardar. No debe ser nula.
     * @return la {@link Card} guardada, con un ID asignado si era nueva.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases que sobrescriban este método
     * deben manejar la asignación de ID para nuevas tarjetas y la lógica de almacenamiento.
     * Se recomienda llamar a {@code super.save(card)} si se desea mantener el comportamiento
     * de asignación de ID y almacenamiento en memoria, o implementar una lógica de persistencia completa.</p>
     */
    @Override
    public Card save(Card card) {
        if (card.getId() == null) {
            card.setId(UUID.randomUUID());
        }
        cards.put(card.getId(), card);
        return card;
    }

    /**
     * Actualiza una tarjeta existente en el repositorio.
     *
     * <p>Este método reemplaza la tarjeta existente con el mismo ID en el almacenamiento en memoria
     * con la tarjeta proporcionada. Se asume que la tarjeta ya tiene un ID.</p>
     *
     * @param card la {@link Card} con los datos actualizados. Debe tener un ID no nulo.
     * @return la {@link Card} actualizada.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para implementar una lógica de actualización específica para una fuente de datos diferente.
     * Si se sobrescribe, se debe asegurar que la tarjeta con el ID correspondiente sea actualizada
     * de manera atómica y consistente.</p>
     */
    @Override
    public Card update(Card card) {
        cards.put(card.getId(), card);
        return card;
    }

    /**
     * Recupera todas las tarjetas almacenadas en el repositorio.
     *
     * <p>Este método devuelve una lista de todas las {@link Card} actualmente en el almacenamiento en memoria.</p>
     *
     * @return una {@link List} que contiene todas las {@link Card} almacenadas.
     * Retorna una lista vacía si no hay tarjetas.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para recuperar todas las tarjetas de una fuente de datos alternativa. Se debe asegurar
     * que la lista devuelta sea una copia para evitar modificaciones externas directas al almacenamiento interno.</p>
     */
    @Override
    public List<Card> findAll() {
        return new ArrayList<>(cards.values());
    }

    /**
     * Busca la primera tarjeta asociada a un ID de usuario específico.
     *
     * <p>Este método busca en el almacenamiento en memoria y devuelve la primera {@link Card}
     * que encuentra asociada al {@code userId} dado.</p>
     *
     * @param userId el ID del usuario cuyas tarjetas se desean buscar. No debe ser nulo.
     * @return un {@link Optional} que contiene la primera {@link Card} encontrada para el usuario,
     * o un {@link Optional#empty()} si no se encuentra ninguna.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para implementar una lógica de búsqueda diferente o para buscar tarjetas de una fuente de datos alternativa.
     * Si se sobrescribe, se recomienda mantener la semántica de buscar la primera tarjeta por usuario.</p>
     */
    @Override
    public Optional<Card> findByUserId(UUID userId) {
        return cards.values().stream()
                .filter(card -> card.getUserId().equals(userId))
                .findFirst();
    }

    /**
     * Elimina una tarjeta del repositorio por su identificador único.
     *
     * <p>Este método remueve la tarjeta del almacenamiento en memoria utilizando su {@link UUID}.</p>
     *
     * @param id el {@link UUID} de la tarjeta a eliminar. No debe ser nulo.
     *
     * <p><b>Consideraciones para subclases:</b> Las subclases pueden sobrescribir este método
     * para implementar una lógica de eliminación específica para una fuente de datos diferente.
     * Se debe asegurar que la tarjeta con el ID correspondiente sea eliminada de manera atómica.</p>
     */
    @Override
    public void deleteById(UUID id) {
        cards.remove(id);
    }
}
