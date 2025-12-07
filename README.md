# Sistema IoT - Backend ESP32

Sistema de monitoreo y control IoT desarrollado con Spring Boot que permite recibir datos de sensores desde un ESP32, gestionar usuarios y controlar dispositivos mediante una interfaz web.

## 📋 Descripción

Este proyecto es un backend REST API desarrollado en Java con Spring Boot que actúa como intermediario entre dispositivos ESP32 y una aplicación web. El sistema permite:

- **Gestión de usuarios**: Registro e inicio de sesión
- **Recepción de datos**: Almacenamiento de datos de sensores enviados por ESP32
- **Control remoto**: Control de dispositivos (LED) desde la interfaz web
- **Visualización en tiempo real**: Dashboard web para monitorear valores de sensores

## 🛠️ Tecnologías Utilizadas

- **Backend**: Spring Boot 3.5.6
- **Lenguaje**: Java 21
- **Base de datos**: MySQL
- **ORM**: JPA/Hibernate
- **Frontend**: HTML5, CSS3, JavaScript (Vanilla)
- **Build Tool**: Maven

## 📦 Estructura del Proyecto

```
backend_esp/
├── src/
│   ├── main/
│   │   ├── java/com/mechtools/backend_esp/
│   │   │   ├── BackendEspApplication.java
│   │   │   ├── controllers/
│   │   │   │   └── ApiController.java
│   │   │   ├── entities/
│   │   │   │   ├── DatoEsp32.java
│   │   │   │   └── Usuario.java
│   │   │   └── repositories/
│   │   │       ├── DatoEsp32Repository.java
│   │   │       └── UsuarioRepository.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           ├── register.html
│   │           ├── dashboard.html
│   │           ├── app.js
│   │           └── style.css
│   └── test/
└── pom.xml
```

## 🚀 Requisitos Previos

- Java 21 o superior
- Maven 3.6+
- MySQL 8.0+ (o compatible)
- Navegador web moderno

## ⚙️ Configuración

### 1. Base de Datos

Crea una base de datos MySQL llamada `mechTools`:

```sql
CREATE DATABASE mechTools;
```

### 2. Configuración de la Aplicación

Edita el archivo `src/main/resources/application.properties` con tus credenciales de MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mechTools
spring.datasource.username=root
# ⚠️ NO subas contraseñas reales al repositorio
# Si tu MySQL no tiene contraseña, deja este campo vacío
spring.datasource.password=
```

**⚠️ IMPORTANTE**: 
- **NO subas credenciales reales al repositorio**
- Si tu MySQL tiene contraseña, configúrala localmente pero no la subas
- Usa variables de entorno o archivos de configuración locales que estén en `.gitignore`
- El archivo `application.properties` ya está configurado con placeholders seguros

### 3. Puerto del Servidor

El servidor se ejecuta en el puerto **8081** por defecto. Puedes cambiarlo en `application.properties`:

```properties
server.port=8081
```

## 🏃 Ejecución

### Opción 1: Maven Wrapper

```bash
cd backend_esp
./mvnw spring-boot:run
```

En Windows:
```bash
cd backend_esp
mvnw.cmd spring-boot:run
```

### Opción 2: Maven

```bash
cd backend_esp
mvn spring-boot:run
```

### Opción 3: JAR Ejecutable

```bash
cd backend_esp
mvn clean package
java -jar target/backend_esp-0.0.1-SNAPSHOT.jar
```

Una vez iniciado, la aplicación estará disponible en:
- **API**: http://localhost:8081/api
- **Frontend**: http://localhost:8081/index.html

## 📡 API Endpoints

### Autenticación

#### Registro de Usuario
```
POST /api/usuarios/registro
Content-Type: application/json

{
  "usuario": "nombre_usuario",
  "correo": "usuario@ejemplo.com",
  "contrasena": "contraseña123"
}
```

#### Inicio de Sesión
```
POST /api/usuarios/login
Content-Type: application/json

{
  "usuario": "nombre_usuario",
  "contrasena": "contraseña123"
}
```

### Datos del ESP32

#### Guardar Datos del Sensor
```
POST /api/datos
Content-Type: application/json

{
  "valor": 75,
  "usuario": {
    "id": 1
  }
}
```

#### Obtener Datos por Usuario
```
GET /api/datos/{usuarioId}
```

### Control IoT

#### Obtener Valor del Potenciómetro
```
GET /api/sensor/potenciometro
```

Respuesta:
```json
{
  "success": true,
  "valor": 75,
  "timestamp": 1234567890,
  "unidad": "%",
  "id": 1
}
```

#### Controlar LED
```
POST /api/led
Content-Type: application/json

{
  "estado": true
}
```

#### Obtener Estado del LED
```
GET /api/led
```

### Utilidades

#### Test de Conexión
```
GET /api/test
```

#### Test de Base de Datos
```
GET /api/test-db
```

## 🎨 Interfaz Web

El proyecto incluye una interfaz web estática con las siguientes páginas:

- **Login** (`/index.html`): Página de inicio de sesión
- **Registro** (`/register.html`): Página de registro de nuevos usuarios
- **Dashboard** (`/dashboard.html`): Panel de control con:
  - Visualización del valor del potenciómetro en tiempo real
  - Control del LED (encender/apagar)
  - Indicador de estado del LED

## 📊 Modelo de Datos

### Usuario
- `id`: Integer (PK, auto-increment)
- `usuario`: String (único)
- `correo`: String (único)
- `contrasena`: String

### DatoEsp32
- `id`: Integer (PK, auto-increment)
- `usuario`: Usuario (FK, relación ManyToOne)
- `valor`: Integer
- `fecha`: Timestamp (auto-generado)

## 🧪 Pruebas

El proyecto incluye archivos HTTP para pruebas con herramientas como REST Client o Postman:

- `test_completo.http`: Pruebas completas del sistema
- `test_login.http`: Pruebas de autenticación
- `test_registro_simple.http`: Pruebas de registro
- `test_esp32_real.http`: Pruebas con ESP32
- `test_frontend.http`: Pruebas del frontend
- `test_diagnostico.http`: Diagnóstico del sistema

## 🔧 Configuración Avanzada

### Logging

El proyecto está configurado con logging detallado para debugging:

```properties
logging.level.com.mechtools.backend_esp=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

### H2 Console (Desarrollo)

Para desarrollo, puedes habilitar la consola H2:

```
http://localhost:8081/h2-console
```

## 🔒 Seguridad y Credenciales

### ⚠️ IMPORTANTE - Antes de Subir al Repositorio

**NUNCA subas credenciales reales al repositorio**. Asegúrate de revisar lo siguiente:

1. **Spring Boot (`application.properties`)**:
   - ✅ **Verificado**: El archivo ya está configurado con placeholders seguros
   - La contraseña de MySQL debe estar vacía o usar un placeholder como `TU_CONTRASENA_AQUI`
   - Usa variables de entorno o archivos de configuración locales para credenciales reales
   - **Antes de hacer commit**: Verifica que `application.properties` no contenga contraseñas reales

2. **Código ESP32** (si está en este repositorio o en otro):
   - ⚠️ **Revisa tu código ESP32** antes de subirlo
   - Reemplaza la contraseña de WiFi con un placeholder como `"TU_CONTRASENA_WIFI_AQUI"`
   - Reemplaza el SSID con un placeholder como `"TU_SSID_AQUI"`
   - Ejemplo seguro:
   ```cpp
   const char* ssid = "TU_SSID_AQUI";
   const char* password = "TU_CONTRASENA_WIFI_AQUI";
   ```

3. **Archivos de prueba (`.http`)**:
   - Los archivos de prueba contienen datos de ejemplo (no son credenciales reales)
   - Si agregas archivos de prueba con credenciales reales, asegúrate de usar placeholders

### Recomendaciones de Seguridad

- Usa variables de entorno para credenciales sensibles
- Implementa hash de contraseñas (bcrypt, Argon2) en lugar de texto plano
- Usa HTTPS en producción
- Considera usar Spring Cloud Config o Vault para gestión de secretos

## 📝 Notas Importantes

- Las contraseñas se almacenan en texto plano. **Se recomienda implementar hash de contraseñas** para producción.
- El estado del LED se mantiene en memoria. **Se perderá al reiniciar el servidor**.
- La base de datos se actualiza automáticamente (`spring.jpa.hibernate.ddl-auto=update`).

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto es de código abierto y está disponible bajo la licencia MIT.

## 👤 Autor

**MechTools**

## 🙏 Agradecimientos

- Spring Boot Community
- ESP32 Community

---

**Versión**: 0.0.1-SNAPSHOT

