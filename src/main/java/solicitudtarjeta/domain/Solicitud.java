package solicitudtarjeta.domain;

import java.util.regex.Pattern;

public class Solicitud {
    private String nombre;
    private String identificacion;
    private String correo;
    private double ingresos;
    private String ocupacion;
    private String direccion;
    private String contacto;

    public Solicitud(String nombre, String identificacion, String correo,
                     double ingresos, String ocupacion, String direccion, String contacto) {
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.correo = correo;
        this.ingresos = ingresos;
        this.ocupacion = ocupacion;
        this.direccion = direccion;
        this.contacto = contacto;
    }

    // Validaciones de formato
    public static boolean validarNombre(String nombre) {
        return nombre != null && nombre.matches("[A-Za-zÁÉÍÓÚáéíóúñÑ ]+");
    }

    public static boolean validarIdentificacion(String id) {
        return id != null && id.matches("\\d{6,10}"); // ejemplo: 6-10 dígitos
    }

    public static boolean validarCorreo(String correo) {
        if (correo == null) return false;
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.matches(regex, correo);
    }

    public static boolean validarIngresos(String ingresos) {
        try {
            double val = Double.parseDouble(ingresos);
            return val >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getIdentificacion() { return identificacion; }
    public String getCorreo() { return correo; }
    public double getIngresos() { return ingresos; }
    public String getOcupacion() { return ocupacion; }
    public String getDireccion() { return direccion; }
    public String getContacto() { return contacto; }
}

