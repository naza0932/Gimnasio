# Sistema de Reserva de Clases de Gimnasio

# Descripción del proyecto 
- Un sistema web desarrollado utilizando Java y Spring Boot para poder gestionar usuarios, entrenadores y clases de un gimnasio. El sistema permite que se pueda registrar usuarios, iniciar sesión, administrar clientes, gestionar clases, realizar reservas, pagos de membresía y reportes. Cuenta con dos roles de acceso, ENTRENADOR y CLIENTE, cada uno tiene diferentes permisos y funcionalidades.

# Tecnologías utilizadas
- Java 23
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Base de datos H2
- Thymeleaf
- Bootstrap 5
- Maven
- Apache POI (para exportaciones en Excel)
- OpenPDF (para exportaciones en PDF)

# Funcionalidades del sistema para el primer avance
# Módulo 1: Registro e inicio de sesión

- Registro de usuarios
- Validación de campos
- Validación del formato del correo
- Validación de correo y cédula únicos
- Cifrado de la contraseña mediante BCrypt
- Inicio y cierre de sesión
- Control de acceso mediante roles (CLIENTE y ENTRENADOR)

# Módulo 2: Gestión de clientes y usuarios

- Consulta de usuarios registrado
- Edición de datos del usuario
- Desactivar cuentas
- Actualizar perfil del cliente
- Cambio de contraseña
- Validación de unicidad al editar

# Módulo 3: Gestión de clases

- Registro y edición de clases
- Asignación de entrenadores
- Registro de fecha, hora de inicio y capacidad
- Duración fija de una hora
- Cálculo automático de la hora de finalización
- Validación de traslapes de horarios de los entrenadores
- Visualización de cupos ocupados y disponibles
- Reserva de clases por parte de los clientes
- Validación de reservas duplicadas y capacidad máxima


# Funcionalidades del segundo avance del proyecto
# Módulo 4: Gestión de pagos y membresía

- El administrador registra pagos de membresía del cliente, con su fecha de pago, monto y el periodo cubierto
- Validaciones de pago, como monto mayor a cero, fecha de vencimiento posterior a la fecha de pago y cliente activo
- Determinar automáticamente si el cliente es moroso o esta al día
- Los clientes morosos pueden ver clases, pero no pueden reservar
- El cliente puede ver su estado de pago y su historial 
- El administrador puede consultar el listado de clientes morosos

# Módulo 5: Gestión de reservas
# Reglas
- El sistema tiene reglas implementadas, siendo las siguientes:

**R1: Solo los clientes que s encuentran al día pueden realizar reservas**
**R2: No se puede realizar una reserva cuando la clase ya alcanzo los cupos maximos**
**R3: No se puede reservas clases finalizadas o canceladas**
**R4: El cliente no puede tener dos reservas activas en horarios iguales (horarios traslapados)**
**R5: El cliente no puede tener dos reservas activas de la clase que ya reservo**
**R6: Las reservas tienen el estado activa y cancelada, si se cancela una reserva solo cambia su estado para conservar el registro**
**R7: El cliente puede cancelar la reserva de su clase hasta 15 minutos después del inicio de la clase, si se pase de los 15 minutos no puede cancelar**
**R8: El entrenador puede cancelar las reservas sin limite de tiempo**
**R9: Si el entrenador cancela una clase, las reservas activas de dicha clase pasan al estado cancelada**

# Funcionalidades de la entrega final
# Módulo 6: Reportes
- El sistema tiene dos reportes disponibles únicamente para el rol ENTRENADOR.

**Reporte 1: Reporte de clases por rango de fechas**
- Selección la fecha inicial y fecha final
- Validación para impedir que la fecha inicial sea posterior a la fecha final
- Se consulta las clases dentro del rango seleccionado
- Se visualiza el nombre o tipo de clase, entrenador, fecha y horario
- Visualización de la capacidad máxima
- Cantidad de clientes matriculados mediante reservas activas
- Cantidad de reservas canceladas
- Lista de clientes matriculados con nombre y cédula
- Exportación del reporte a Excel (.xlsx)
- Exportación del reprote a PDF

**Reporte 2: Reporte de clientes morosos**
- Consulta los clientes morosos a la fecha actual
- Visualización de cédula, nombre y datos de contacto del cliente
- Fecha de vencimiento del último pago
- Cantidad de días de atraso
- Exportación de reporte a Excel (.xlsx)

# Requisitos para poder ejecutar el avance

- Java 23
- Visual Studio Code
- Maven Wrapper incluido en el proyecto

# Instrucción de ejecución

1. Descargar o clonar el repositorio de GitHub
2. Abrir la carpeta del proyecto en Visual Studio Code
3. Esperar a que cargue las dependecias de Maven
4. Ejecutar la aplicación de cualquiera de las sigueintes maneras:

1. Desde Visual Studio Code, se abre el archivo GimnasioApplication.java y se presiona donde dice Run

2. Desde la terminal de Visual Studio Code, se ubica en la carpeta principal del proyecto. Donde esta el archivo pom.xlm y se ejecuta el comando:
.\mvnw.cmd spring-boot:run

- Con cualquiera de las dos opciones, se debe abrir el navegador poniendo:

http://localhost:8080

# Base de datos con H2

- En el proyecto se utilizo H2 como base de datos, la configuración se encuentra en el archivo application.properties, la base de datos está configurada para poder conservar los datos mediante almacenamiento en archivo.
- La consola de H2 se puede ver mediante:
http://localhost:8080/h2-console

- La información de conexión se ve mediante el archivo application.properties

# Credenciales para probar el sistema

- Las credenciales que se dan a continuacion sirven para entrar al sistema:

- Entrar como entrenador:

**Correo: maria@prueba.com**
**Contraseña: maria123**

- Entrar como cliente al día:

**Correo: carlosmax@prueba.com**
**Contraseña: carlos1234**

Entrar como cliente moroso:
**Correo: sare@prueba.com**
**Constraseña: sareth123**

# Casos de prueba 

**C1: Cliente moroso intenta matricularse: se rechaza y muestra mensaje de morosidad, (se usa a sare@prueba.com)**
**C2: Se registra un pago al cliente moroso: el cliente pasa estar al día y puede matricular, (se usa a sare@prueba.com)**
**C3: El cliente intenta matricular a una clase llena: se rechaza por falta de espacio**
**C4: El cliente intenta matricular en una clase que finalizo: se rechaza**
**C5: El cliente intenta matricular en dos clases con horario traslapado: se rechaza la segunda reserva**
**C6: El cliente cancela antes del limite de 15 minutos: la reserva se cancela y el cupo disponible aumenta en 1**
**C7: El cliente intenta cancelar después del limite: se rechaza**
**C8: El administrador cancela al reserva de un cliente: la reserva se cancela y se puede ver en el historial del cliente**
**C10: Se genera un reporte de clases: el entrenador selecciona un rango de fechas, para poder generar el reporte, el sistema muestra la clase del periodo en sus datos correspondientes, matriculados y cancelaciones, además, muestra el boton de exportar el reporte en Excel y PDF**
**C11: Validación del rango de fechas del reporte: el entrenador selecciona una fecha inicial posterior a la fecha final, por lo tanto, el sistema rechaza el rango de fechas y muestra el mensaje de error correspondiente**
**C12: Generación del reporte de clientes morosos: el entrenador ingresa a la lista de clientes morosos, el sistema va amostrar los clientes morsos con los datos de contacto, fecha de vencimiento, días atrasado y permite la descarga del reporte en Excel**

# Repositorio en GitHub
https://github.com/naza0932/Gimnasio
