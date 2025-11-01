package solicitudtarjeta.application;


import solicitudtarjeta.domain.Solicitud;
import solicitudtarjeta.infrastructure.SolicitudRepository;

public class SolicitudService {
    private final SolicitudRepository repository;

    public SolicitudService(SolicitudRepository repository) {
        this.repository = repository;
    }

    public boolean guardarSolicitud(Solicitud solicitud) {
        repository.save(solicitud);
        return true;
    }
}
