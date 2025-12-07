package com.mechtools.backend_esp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

import com.mechtools.backend_esp.entities.Usuario;
import com.mechtools.backend_esp.entities.DatoEsp32;
import com.mechtools.backend_esp.repositories.UsuarioRepository;
import com.mechtools.backend_esp.repositories.DatoEsp32Repository;

@RestController
@RequestMapping("/api") // Todas las URLs de este controlador empezarán con /api
public class ApiController {

    @Autowired // Spring inyectará automáticamente una instancia del repositorio
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DatoEsp32Repository datoEsp32Repository;

    // Variable para almacenar el estado actual del LED
    private volatile boolean estadoActualLed = false;

    // --- Endpoints para Usuarios ---

    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> test() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Aplicación funcionando correctamente");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/test-db")
    public ResponseEntity<Map<String, Object>> testDatabase() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("=== TEST DATABASE ===");
            System.out.println("Repositorio disponible: " + (datoEsp32Repository != null));
            
            if (datoEsp32Repository != null) {
                long count = datoEsp32Repository.count();
                System.out.println("Total de registros en BD: " + count);
                
                // Probar el método específico que está fallando
                try {
                    Optional<DatoEsp32> ultimoDato = datoEsp32Repository.findTopByOrderByIdDesc();
                    System.out.println("Método findTopByOrderByIdDesc ejecutado correctamente");
                    System.out.println("Resultado: " + ultimoDato);
                    
                    response.put("success", true);
                    response.put("message", "Base de datos conectada correctamente");
                    response.put("total_registros", count);
                    response.put("repositorio_disponible", true);
                    response.put("metodo_funcionando", true);
                    response.put("ultimo_dato_encontrado", ultimoDato.isPresent());
                    
                } catch (Exception methodError) {
                    System.err.println("Error en método findTopByOrderByIdDesc: " + methodError.getMessage());
                    methodError.printStackTrace();
                    
                    response.put("success", false);
                    response.put("message", "Error en método específico");
                    response.put("metodo_error", methodError.getMessage());
                    response.put("metodo_funcionando", false);
                }
            } else {
                response.put("success", false);
                response.put("message", "Repositorio no disponible");
                response.put("repositorio_disponible", false);
            }
            
        } catch (Exception e) {
            System.err.println("Error en test-db: " + e.getMessage());
            e.printStackTrace();
            
            response.put("success", false);
            response.put("message", "Error de conexión a base de datos");
            response.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/usuarios/registro")
    public ResponseEntity<Map<String, Object>> registrarUsuario(@RequestBody Usuario nuevoUsuario) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Log para debugging
            System.out.println("=== INICIO REGISTRO USUARIO ===");
            System.out.println("Usuario recibido: " + nuevoUsuario);
            
            // Validaciones básicas
            if (nuevoUsuario == null) {
                response.put("success", false);
                response.put("message", "Datos de usuario no proporcionados");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (nuevoUsuario.getUsuario() == null || nuevoUsuario.getUsuario().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "El nombre de usuario es requerido");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (nuevoUsuario.getCorreo() == null || nuevoUsuario.getCorreo().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "El correo es requerido");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (nuevoUsuario.getContrasena() == null || nuevoUsuario.getContrasena().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "La contraseña es requerida");
                return ResponseEntity.badRequest().body(response);
            }
            
            System.out.println("Validaciones básicas pasadas");
            
            // Verificar si el usuario ya existe
            try {
                if (usuarioRepository.findByUsuario(nuevoUsuario.getUsuario()).isPresent()) {
                    response.put("success", false);
                    response.put("message", "El nombre de usuario ya existe");
                    return ResponseEntity.status(409).body(response);
                }
                System.out.println("Verificación de usuario único pasada");
            } catch (Exception e) {
                System.out.println("Error verificando usuario único: " + e.getMessage());
                response.put("success", false);
                response.put("message", "Error verificando usuario único: " + e.getMessage());
                return ResponseEntity.status(500).body(response);
            }
            
            // Verificar si el correo ya existe
            try {
                if (usuarioRepository.findByCorreo(nuevoUsuario.getCorreo()).isPresent()) {
                    response.put("success", false);
                    response.put("message", "El correo ya está registrado");
                    return ResponseEntity.status(409).body(response);
                }
                System.out.println("Verificación de correo único pasada");
            } catch (Exception e) {
                System.out.println("Error verificando correo único: " + e.getMessage());
                response.put("success", false);
                response.put("message", "Error verificando correo único: " + e.getMessage());
                return ResponseEntity.status(500).body(response);
            }
            
            // Guardar el usuario
            try {
                Usuario usuarioGuardado = usuarioRepository.save(nuevoUsuario);
                System.out.println("Usuario guardado exitosamente: " + usuarioGuardado.getId());
                
                response.put("success", true);
                response.put("message", "Usuario registrado exitosamente");
                response.put("usuario", usuarioGuardado);
                
                return ResponseEntity.ok(response);
            } catch (Exception e) {
                System.out.println("Error guardando usuario: " + e.getMessage());
                e.printStackTrace();
                response.put("success", false);
                response.put("message", "Error guardando usuario: " + e.getMessage());
                return ResponseEntity.status(500).body(response);
            }
            
        } catch (Exception e) {
            System.out.println("Error general en registro: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error interno del servidor: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/usuarios/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String usuarioOCorreo = loginRequest.get("usuario");
        String contrasena = loginRequest.get("contrasena");
        
        Map<String, Object> response = new HashMap<>();
        
        if (usuarioOCorreo == null || contrasena == null) {
            response.put("success", false);
            response.put("message", "Usuario y contraseña son requeridos");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Intentar buscar por nombre de usuario primero
        Optional<Usuario> usuario = usuarioRepository.findByUsuarioAndContrasena(usuarioOCorreo, contrasena);
        
        // Si no se encuentra por nombre de usuario, intentar por correo
        if (!usuario.isPresent()) {
            usuario = usuarioRepository.findByCorreoAndContrasena(usuarioOCorreo, contrasena);
        }
        
        if (usuario.isPresent()) {
            response.put("success", true);
            response.put("message", "Login exitoso");
            response.put("usuario", usuario.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "Credenciales incorrectas");
            return ResponseEntity.status(401).body(response);
        }
    }

    // --- Endpoints para Datos del ESP32 ---

    @PostMapping("/datos")
    public DatoEsp32 guardarDato(@RequestBody DatoEsp32 nuevoDato) {
        // El JSON que envíe el ESP32 debe tener la estructura de la clase DatoEsp32
        return datoEsp32Repository.save(nuevoDato);
    }

    @GetMapping("/datos/{usuarioId}")
    public List<DatoEsp32> obtenerDatosPorUsuario(@PathVariable Integer usuarioId) {
        // Lógica para buscar los datos de un usuario específico
        // Esto es un ejemplo, se puede implementar de varias formas
        // Por ahora, devolvemos todos los datos para probar
        return datoEsp32Repository.findAll();
    }

    // --- Endpoints para el Frontend IoT ---
    
    /**
     * Endpoint para obtener el valor actual del potenciómetro desde la base de datos
     * Obtiene el registro más reciente del ESP32
     * 
     * @return ResponseEntity con el valor del sensor o 0 si no hay datos
     */
    @GetMapping("/sensor/potenciometro")
    public ResponseEntity<Map<String, Object>> getPotenciometroValue() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("=== INICIO getPotenciometroValue ===");
            
            // Verificar si el repositorio está disponible
            if (datoEsp32Repository == null) {
                System.err.println("ERROR: datoEsp32Repository es null");
                response.put("success", false);
                response.put("message", "Repositorio no disponible");
                response.put("valor", 0);
                return ResponseEntity.status(500).body(response);
            }
            
            System.out.println("Repositorio disponible, buscando datos...");
            
            // Buscar el registro más reciente en la base de datos
            Optional<DatoEsp32> ultimoDato = datoEsp32Repository.findTopByOrderByIdDesc();
            
            System.out.println("Resultado de la búsqueda: " + ultimoDato);
            
            if (ultimoDato.isPresent()) {
                DatoEsp32 dato = ultimoDato.get();
                System.out.println("Dato encontrado: ID=" + dato.getId() + ", Valor=" + dato.getValor());
                
                response.put("success", true);
                response.put("valor", dato.getValor() != null ? dato.getValor() : 0);
                response.put("timestamp", dato.getFecha() != null ? dato.getFecha().getTime() : System.currentTimeMillis());
                response.put("unidad", "%");
                response.put("id", dato.getId());
                
                System.out.println("Valor del potenciómetro obtenido: " + dato.getValor());
            } else {
                // Si no hay datos en la base de datos, devolver 0
                System.out.println("No se encontraron datos del sensor en la base de datos");
                
                response.put("success", true);
                response.put("valor", 0);
                response.put("timestamp", System.currentTimeMillis());
                response.put("unidad", "%");
                response.put("message", "No hay datos del sensor disponibles");
            }
            
            System.out.println("=== FIN getPotenciometroValue - ÉXITO ===");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("=== ERROR en getPotenciometroValue ===");
            System.err.println("Tipo de error: " + e.getClass().getSimpleName());
            System.err.println("Mensaje: " + e.getMessage());
            System.err.println("Stack trace completo:");
            e.printStackTrace();
            
            // En caso de error, devolver un valor por defecto en lugar de fallar
            response.put("success", true);
            response.put("valor", 0);
            response.put("timestamp", System.currentTimeMillis());
            response.put("unidad", "%");
            response.put("message", "Error al obtener datos del sensor, usando valor por defecto");
            response.put("error", e.getMessage());
            
            return ResponseEntity.ok(response); // Cambiar a 200 OK para evitar errores en el frontend
        }
    }
    
    /**
     * Endpoint para controlar el estado del LED
     * Actualiza la variable de estado del LED
     * 
     * @param ledRequest JSON con el campo "estado" (boolean)
     * @return ResponseEntity con confirmación del cambio
     */
    @PostMapping("/led")
    public ResponseEntity<Map<String, Object>> controlLED(@RequestBody Map<String, Object> ledRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Boolean estado = (Boolean) ledRequest.get("estado");
            
            if (estado == null) {
                response.put("success", false);
                response.put("message", "Estado del LED requerido");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Actualizar el estado del LED
            boolean estadoAnterior = estadoActualLed;
            estadoActualLed = estado;
            
            response.put("success", true);
            response.put("message", estado ? "LED encendido" : "LED apagado");
            response.put("estado", estado);
            response.put("estado_anterior", estadoAnterior);
            response.put("timestamp", System.currentTimeMillis());
            
            System.out.println("LED " + (estado ? "encendido" : "apagado") + 
                             " (Estado anterior: " + estadoAnterior + ")");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error al controlar LED: " + e.getMessage());
            e.printStackTrace();
            
            response.put("success", false);
            response.put("message", "Error al controlar el LED");
            response.put("error", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Endpoint para obtener el estado actual del LED
     * 
     * @return ResponseEntity con el estado actual del LED
     */
    @GetMapping("/led")
    public ResponseEntity<Map<String, Object>> getLEDState() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            response.put("success", true);
            response.put("estado", estadoActualLed);
            response.put("message", estadoActualLed ? "LED encendido" : "LED apagado");
            response.put("timestamp", System.currentTimeMillis());
            
            System.out.println("Estado actual del LED consultado: " + estadoActualLed);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error al obtener estado del LED: " + e.getMessage());
            e.printStackTrace();
            
            response.put("success", false);
            response.put("message", "Error al obtener estado del LED");
            response.put("error", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
}