package solicitudtarjeta.infrastructure;


import solicitudtarjeta.domain.Solicitud;
import java.util.ArrayList;
import java.util.List;

public class InMemorySolicitudRepository implements SolicitudRepository {
    private final List<Solicitud> solicitudes = new ArrayList<>();

    @Override
    public void save(Solicitud solicitud) {
        solicitudes.add(solicitud);
        System.out.println("Solicitud guardada: " + solicitud.getNombre());
    }
}
