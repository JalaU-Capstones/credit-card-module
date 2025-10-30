package solicitudtarjeta.infrastructure;


import solicitudtarjeta.domain.Solicitud;

public interface SolicitudRepository {
    void save(Solicitud solicitud);
}
