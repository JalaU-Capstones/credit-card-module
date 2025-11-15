# Módulo de Gestión de Solicitudes de Tarjeta de Crédito

Este módulo es un componente fundamental del sistema bancario de Jala University, diseñado para gestionar de manera integral el ciclo de vida de las solicitudes de tarjetas de crédito.

---

## 2️⃣ Descripción General

El **Módulo de Gestión de Solicitudes de Tarjeta de Crédito** centraliza y automatiza el proceso de recepción, validación y seguimiento de las solicitudes de tarjetas de crédito. Su funcionalidad abarca desde la captura inicial de datos del usuario hasta la asignación de un estado final a cada solicitud.

### Funcionalidades Clave:
*   **Captura de Solicitudes:** Permite a los usuarios ingresar sus datos a través de una interfaz intuitiva.
*   **Validación Exhaustiva:** Implementa un sistema de validación por etapas (HU1-HU4) para asegurar la integridad y completitud de la información antes del procesamiento.
*   **Gestión de Estados:** Las solicitudes transitan por diversos estados, incluyendo "En Revisión", "Aprobada" y "Rechazada", con controles estrictos para cada transición.
*   **Control de Errores:** Proporciona mensajes de error claros y específicos para guiar al usuario en la corrección de datos incompletos o incorrectos (RNF17).
*   **Auditoría y Trazabilidad:** Registra logs detallados de las operaciones clave, garantizando la trazabilidad y el cumplimiento normativo.
*   **Generación de Identificadores Únicos:** Asigna un número de solicitud único y registra la fecha y hora de envío para cada petición exitosa.
*   **Optimización de Rendimiento:** Diseñado para cumplir con estrictos requisitos de tiempo de respuesta (RNF05), asegurando una experiencia de usuario fluida.

### Relación con Otros Módulos:
Este módulo interactúa con otros componentes del sistema bancario, como el módulo de autenticación para la identificación de usuarios y, potencialmente, con servicios externos para la verificación de crédito o la emisión de tarjetas.

---

## 3️⃣ Arquitectura y Tecnologías

El **Módulo de Gestión de Solicitudes de Tarjeta de Crédito** está construido sobre una arquitectura por capas robusta, promoviendo la separación de responsabilidades y la mantenibilidad del código.

### Tecnologías Principales:
*   **Lenguaje de Programación:** Java 17+
*   **Framework de Backend:** Spring Boot (para la gestión de dependencias, configuración y, en futuras iteraciones, la exposición de APIs REST).
*   **Interfaz de Usuario (Frontend):** JavaFX (para la creación de aplicaciones de escritorio ricas en funcionalidades).
*   **Gestión de Dependencias:** Apache Maven
*   **Base de Datos (Mock):** Actualmente, se utiliza una simulación en memoria (`HashMap`) para la persistencia. En un entorno de producción, se integraría con bases de datos relacionales como **MySQL** o **PostgreSQL**.

### Estructura del Proyecto (Arquitectura por Capas):
El proyecto sigue una estructura modular que divide la aplicación en las siguientes capas lógicas:
*   `application`: Contiene la lógica de negocio, servicios (Service Layer) y DTOs.
*   `domain`: Define las entidades del negocio y los contratos de repositorio (Repository Layer).
*   `infrastructure`: Implementaciones de persistencia y adaptadores externos.
*   `presentation`: Controladores y vistas de la interfaz de usuario (JavaFX).

### Patrón de Diseño:
Se adhiere al patrón **Model-View-Controller (MVC)** en la capa de presentación de JavaFX, y a principios de diseño orientados a servicios en las capas de aplicación y dominio.

### Integración con el Backend Central:
Aunque actualmente opera con mocks internos, el diseño está preparado para integrarse con un backend centralizado o microservicios a través de APIs RESTful, permitiendo la escalabilidad y la comunicación entre módulos.

---

## 4️⃣ Instalación y Configuración

Para poner en marcha el **Módulo de Gestión de Solicitudes de Tarjeta de Crédito** en su entorno local, siga las siguientes instrucciones:

### Requisitos Previos:
*   **Java Development Kit (JDK):** Versión 17 o superior.
*   **Apache Maven:** Versión 3.8.x o superior.
*   **Git:** Para clonar el repositorio.

### Pasos para la Instalación:

1.  **Clonar el Repositorio:**
    ```bash
    git clone https://gitlab.com/jala-university1/cohort-5/ES.CSSD-125.GA.T2.25.M2/SD/capstone/credit-card/credit-card-module.git
    cd credit-card-module
    ```
    
2. **Crear base de datos en docker:**
    ```bash
    docker run -d -p 3307:3306 --name mysql-db \
    -e MYSQL_ROOT_PASSWORD=PASSWORD \
    -e MYSQL_DATABASE=bank_system \
    -e MYSQL_USER=admin \
    -e MYSQL_PASSWORD=PASSWORD \
    --mount src=mysql-db-data,dst=/var/lib/mysql \
    mysql
    ```

3. **Compilar el Proyecto:**
    Navegue a la raíz del proyecto y compile utilizando Maven:
    ```bash
    mvn clean install -U
    ```
    Este comando descargará las dependencias, compilará el código y ejecutará las pruebas.

4. **Ejecutar la Aplicación (JavaFX):**
    Para iniciar la interfaz de usuario de JavaFX:
    ```bash
    mvn javafx:run
    ```

### Configuración de Base de Datos (Consideraciones Futuras):
Actualmente, el módulo utiliza una base de datos en memoria (simulada con `HashMap`). Para una integración futura con una base de datos real (MySQL/PostgreSQL), se requerirá:
*   Configurar las propiedades de conexión a la base de datos en `src/main/resources/application.properties` (o un archivo de configuración similar de Spring Boot).
*   Asegurar que el esquema de la base de datos esté creado y las migraciones aplicadas.

### Variables de Entorno:
No se requieren variables de entorno específicas para la ejecución local con mocks. En un entorno de producción, se gestionarían variables para la conexión a la base de datos, credenciales de servicios externos, etc.

---

## 5️⃣ Uso del Módulo

El módulo proporciona una interfaz de usuario de escritorio para la gestión de solicitudes de tarjetas de crédito.

### Flujo Principal del Usuario:
1.  **Inicio de Solicitud:** Desde la pantalla principal, el usuario selecciona la opción para iniciar una nueva solicitud de tarjeta.
2.  **Llenado del Formulario:** El usuario completa los campos requeridos en el formulario de solicitud.
3.  **Validación de Datos:** Al intentar enviar, el sistema realiza validaciones en tiempo real y/o al momento del envío para asegurar que todos los datos estén completos y sean válidos.
    *   **Mensajes de Error:** Si alguna sección está incompleta (ej. "Datos del formulario incompletos", "Documentos requeridos no adjuntados", "Límite de crédito no seleccionado"), se mostrará un mensaje de error claro y agrupado.
4.  **Envío de Solicitud:** Una vez que todas las validaciones son exitosas, la solicitud se envía.
    *   **Confirmación:** Se muestra un mensaje de éxito tipo "toast" con el número de solicitud generado (`SOL-YYYYMMDD-HASH`).
    *   **Cambio de Estado:** La solicitud pasa automáticamente al estado "En Revisión".
    *   **Bloqueo de Edición:** Las solicitudes en estado "En Revisión" (o posterior) no pueden ser editadas; el formulario se muestra en modo de solo lectura y el botón de envío es reemplazado por un botón de "Consultar Solicitud".

### Estados de la Solicitud:
Las solicitudes pueden transitar por los siguientes estados (entre otros):
*   `CREATED`: Estado inicial de una solicitud.
*   `EN_REVISION`: La solicitud ha sido enviada y está pendiente de evaluación.
*   `APPROVED` (Futuro): La solicitud ha sido aprobada.
*   `REJECTED` (Futuro): La solicitud ha sido rechazada.

### Endpoints Principales (Consideraciones de API REST - Futuro):
Aunque la interfaz actual es JavaFX, el diseño del servicio está preparado para exponer funcionalidades a través de APIs REST. Ejemplos de endpoints futuros podrían incluir:
*   `POST /api/credit-card-applications`: Para enviar una nueva solicitud.
*   `GET /api/credit-card-applications/{id}`: Para consultar el detalle de una solicitud.
*   `PUT /api/credit-card-applications/{id}`: Para actualizar una solicitud (con restricciones de estado).

---

## 6️⃣ Contribución y Estilo de Desarrollo

Agradecemos las contribuciones a este proyecto. Para mantener la calidad y coherencia del código, seguimos un flujo de trabajo y convenciones estrictas.

### Flujo de Trabajo (GitLab Flow):
Adoptamos el **GitLab Flow** para la gestión de ramas:
*   **`main`**: Rama principal, contiene el código estable y listo para producción.
*   **`develop`**: Rama de integración, donde se fusionan las nuevas funcionalidades.
*   **`feature/<nombre-de-la-feature>`**: Ramas para el desarrollo de nuevas funcionalidades o historias de usuario. Deben ser creadas a partir de `develop`.
*   **`bugfix/<nombre-del-bug>`**: Ramas para la corrección de errores. Deben ser creadas a partir de `main` o `develop` según la urgencia.

### Convenciones de Commits (Semantic Commits):
Utilizamos **Semantic Commits** para mantener un historial de commits claro y legible. Cada mensaje de commit debe seguir el formato:
```
<tipo>(<ámbito>): <descripción>

[cuerpo opcional]

[pie de página opcional - ej. Closes #<issue>]
```
**Tipos Comunes:**
*   `feat`: Nueva funcionalidad.
*   `fix`: Corrección de un error.
*   `docs`: Cambios en la documentación.
*   `style`: Cambios que no afectan el significado del código (espacios en blanco, formato, puntos y comas).
*   `refactor`: Un cambio de código que no corrige un error ni añade una característica.
*   `test`: Añadiendo pruebas faltantes o corrigiendo pruebas existentes.
*   `chore`: Cambios en el proceso de construcción o herramientas auxiliares y librerías.

**Ejemplo:**
```
feat(HU5): Implementar validación de pasos previos

Añade el método validatePreviousSteps() en CreditCardServiceImpl
y su integración en FormViewController.

Closes #123
```

### Proceso de Merge Request (MR):
1.  Cree una rama `feature/` o `bugfix/` desde `develop` (o `main` para hotfixes).
2.  Realice sus cambios y commits siguiendo las convenciones.
3.  Abra un Merge Request hacia la rama `develop` (o `main` para hotfixes).
4.  Asegúrese de que todas las pruebas pasen y que el Checkstyle no reporte errores.
5.  Solicite la revisión de al menos un compañero de equipo.
6.  Una vez aprobado y resueltos los conflictos, el MR puede ser fusionado.

### Recomendaciones de Revisión de Código y Estilo:
*   Mantener el código limpio, legible y bien comentado.
*   Seguir los principios SOLID.
*   Asegurar la cobertura de pruebas unitarias y de integración.
*   Cumplir con las reglas de Checkstyle configuradas en el proyecto.

---

## 7️⃣ Equipo y Roles

Este proyecto es desarrollado por el equipo de **Jala University - Desarrollo de Software 2**.

*   **Backend Lead:** [Nombre/Rol]
*   **Frontend Lead:** [Nombre/Rol]
*   **QA / Testing:** [Nombre/Rol]
*   **Documentación:** [Nombre/Rol]

---

## 8️⃣ Licencia y Derechos

Este proyecto ha sido desarrollado con fines educativos como parte del curso "Desarrollo de Software 2" de Jala University. Todos los derechos de propiedad intelectual pertenecen a Jala University. Su uso está restringido a propósitos académicos y no comerciales.

---

## 9️⃣ Estado del Proyecto

Actualmente, el **Módulo de Gestión de Solicitudes de Tarjeta de Crédito** se encuentra en **desarrollo activo**. Las Historias de Usuario HU1 a HU5 están implementadas y en proceso de integración continua con el sistema principal. Se espera la implementación de funcionalidades adicionales en futuras iteraciones.

---

## 🔟 Contacto

Para consultas, soporte o contribuciones, por favor contacte al equipo a través de:
*   **Correo Electrónico:** [correo_institucional_del_equipo@jala.university]
*   **Canal de Comunicación Interno:** [Slack/Discord del equipo]

---

### Flujo de Solicitud de Tarjeta de Crédito:

```
[Usuario]
   |
   V
[Interfaz de Usuario (JavaFX)]
   |  (Completa Formulario)
   V
[Servicio de Solicitud (Backend)]
   |  (1. Validaciones Previas - HU1-HU4)
   |  (Si falla: Mensaje de Error al Usuario)
   V
[Servicio de Solicitud (Backend)]
   |  (2. Generar ID Único y Fecha/Hora de Envío)
   |  (3. Actualizar Estado a "EN_REVISION")
   |  (4. Persistir en Base de Datos (Mock))
   |  (5. Registrar Log de Auditoría)
   V
[Interfaz de Usuario (JavaFX)]
   |  (Mensaje de Confirmación "Toast")
   |  (Formulario en Modo Solo Lectura)
   V
[Fin del Flujo de Envío]
```
