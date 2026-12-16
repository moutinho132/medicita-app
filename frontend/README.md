# Frontend MediCita

Aplicacion Angular 21, generada con Angular CLI. Requiere Node.js compatible con Angular 21 (por ejemplo, Node 24) y npm.

## Estructura

- `src/app/core`: contratos de citas, cliente HTTP y mensajes de error.
- `src/app/features/citas`: formulario y listado de citas.
- `src/app/app.*`: vista principal y coordinacion de operaciones.
- `proxy.conf.json`: proxy de desarrollo para `/api`.

## Desarrollo

Inicia el backend con Java 25 en `localhost:8081` para evitar conflictos con otros servicios. En PowerShell, desde la raiz del proyecto:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
mvn -f backend/pom.xml spring-boot:run '-Dspring-boot.run.arguments=--server.port=8081'
```

Desde `frontend/`:

```shell
npm install
npm start
```

Abre `http://localhost:4200`. El proxy envia `/api` al backend; cambia su destino en `proxy.conf.json` si corresponde. En produccion, configura el servidor o proxy inverso para dirigir `/api` al backend en el mismo origen; el proxy de Angular solo se usa en desarrollo.

```shell
npm test -- --watch=false
npm run build
```

## Alcance actual

El backend permite crear, consultar por ID y cancelar, pero no ofrece un endpoint para listar todas las citas. La pantalla muestra las creadas o buscadas desde este navegador: guarda sus identificadores en almacenamiento local y consulta cada cita al servidor al actualizar o abrir la pantalla. No es un listado compartido ni completo; se pueden agregar citas existentes mediante su ID. Los identificadores son accesibles desde el perfil de este navegador.

Los datos y las reglas permanecen en el backend. Las fechas se envian sin zona horaria y se interpretan con la zona del servidor. Se muestran los mensajes de error HTTP devueltos por la API.