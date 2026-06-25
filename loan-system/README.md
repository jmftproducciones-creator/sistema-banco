# Sistema de Prestamos

Aplicacion Java Swing para gestion de usuarios, prestamos y clientes, conectada exclusivamente a MySQL mediante JDBC.

Cada cliente tiene su propio usuario para iniciar sesion, y cada prestamo o plazo fijo queda ligado al cliente beneficiario para evaluar su historial al aprobar o rechazar.

## Requisitos

- Java 11 o superior
- MySQL en ejecucion
- Driver JDBC de MySQL disponible de una de estas dos formas:
  - Maven: `mvn exec:java`
  - Manual: copiar el `.jar` de `mysql-connector-j` dentro de `lib\`

## Configuracion

La aplicacion toma estos valores desde variables de entorno:

- `LOAN_DB_URL`: por defecto `jdbc:mysql://localhost:3306/loan_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `LOAN_DB_USER`: por defecto `root`
- `LOAN_DB_PASSWORD`: por defecto `root`

Si no definis nada, intentara conectarse a `loan_db` en tu MySQL local con `root / root`.

## Como ejecutarlo

1. Abrir una terminal en la carpeta `loan-system`.
2. Configurar las variables de entorno si hace falta.
3. Ejecutar `run.bat`.

Ejemplo en PowerShell:

```powershell
$env:LOAN_DB_URL="jdbc:mysql://localhost:3306/loan_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:LOAN_DB_USER="root"
$env:LOAN_DB_PASSWORD="tu_clave"
.\run.bat
```

Tambien se puede compilar manualmente:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -cp "lib/*" -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "out;lib/*" com.mycompany.loansystem.Main
```

O con Maven:

```powershell
mvn exec:java
```

## Esquema

Al iniciar, la aplicacion crea automaticamente las tablas `users`, `clients` y `loans` si no existen, y carga estos usuarios de prueba:

- Admin: `admin` / `admin123`
- User: `user1` / `user123`

El script de referencia del esquema esta en `src/main/resources/schema.sql`.

## Persistencia

La aplicacion ya no usa archivos binarios para guardar informacion. A partir de ahora la persistencia queda solo en MySQL.

## Funcionalidades

- Login de usuarios
- Solicitud de prestamos y plazos fijos ligados al usuario solicitante
- Opciones de pago calculadas segun el Excel de referencia
- Opcion adicional de plazo fijo basada en la primera hoja del Excel
- Gestion de solicitudes con historial del usuario para aprobar o rechazar
- Gestion de clientes
- Persistencia en MySQL entre ejecuciones
