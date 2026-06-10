**Sistema de Gestión de Empleados**
Este es un pequeño proyecto de gestión de empleados desarrollado con tecnologías Java de última generación, enfocado en el manejo de roles y operaciones CRUD.

**Tecnologías Utilizadas**
-Java 25
-Spring Framework 4
-Joinfaces 6 (Integración con PrimeFaces 15)
-PostgreSQL 18 (Desplegado mediante Docker)
-Testing: JUnit 5 y Mockito

**Características Principales**

Sistema de Roles:
-ADMIN: Acceso total para crear, editar y eliminar registros.
-USER: Acceso de solo lectura para consultar la información de los empleados.
-Operaciones CRUD: Gestión completa de entidades (Crear, Leer, Actualizar, Borrar).
-Filtros Dinámicos: Búsqueda avanzada y filtrado de datos en la interfaz.
-Testing: Cobertura de pruebas unitarias para garantizar la lógica de negocio.

**Configuración y Ejecución**
__Base de datos:__ Asegúrate de tener Docker instalado y ejecuta el contenedor de PostgreSQL 18.
__Configuración:__ Revisa el archivo application.properties para ajustar los datos de conexión a tu base de datos local, también verifica las dependencias en tu POM.
__Compilación:__ Utiliza Maven/Gradle para compilar y ejecutar el proyecto.

**Imágenes**

![Dashboard de Administración](images/panelAdmin.png)
![Login](images/login.png)
![Gestión de Empleados](images/gestionEmpleados.png)
![Gestión de Companias](images/gestionCompanias.png)
![Gestión de Departamentos](images/gestionDeptos.png)
![Recuperar Contraseña](images/recuperarContrasenia.png.jpg)