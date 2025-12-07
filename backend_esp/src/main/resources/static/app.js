// Configuración de la aplicación
const API_BASE_URL = window.location.origin.includes(':8081') ? window.location.origin : 'http://localhost:8081';

// Estado global de la aplicación
let ledState = false;
let potValue = 0;

// Inicialización cuando el DOM está listo
document.addEventListener('DOMContentLoaded', function() {
    const currentPage = window.location.pathname.split('/').pop();
    
    if (currentPage === 'index.html' || currentPage === '') {
        initLoginPage();
    } else if (currentPage === 'register.html') {
        initRegisterPage();
    } else if (currentPage === 'dashboard.html') {
        initDashboardPage();
    }
});

// Inicialización de la página de login
function initLoginPage() {
    const loginForm = document.getElementById('login-form');
    
    if (loginForm) {
        loginForm.addEventListener('submit', handleLogin);
    }
}

// Inicialización de la página de registro
function initRegisterPage() {
    const registerForm = document.getElementById('register-form');
    
    if (registerForm) {
        registerForm.addEventListener('submit', handleRegister);
    }
}

// Inicialización de la página del dashboard
function initDashboardPage() {
    const ledButton = document.getElementById('led-button');
    const logoutBtn = document.getElementById('logout-btn');
    
    if (ledButton) {
        ledButton.addEventListener('click', toggleLED);
    }
    
    if (logoutBtn) {
        logoutBtn.addEventListener('click', handleLogout);
    }
    
    // Iniciar actualización periódica de datos del sensor
    startSensorUpdates();
}

// Manejo del formulario de login
async function handleLogin(event) {
    event.preventDefault();
    
    const usuario = document.getElementById('usuario').value;
    const contrasena = document.getElementById('contrasena').value;
    
    if (!usuario || !contrasena) {
        alert('Por favor, completa todos los campos.');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/usuarios/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                usuario: usuario,
                contrasena: contrasena
            })
        });
        
        if (response.ok) {
            // Login exitoso - redirigir al dashboard
            window.location.href = 'dashboard.html';
        } else {
            // Login fallido
            alert('Usuario o contraseña incorrectos.');
        }
    } catch (error) {
        console.error('Error en el login:', error);
        alert('Error de conexión. Por favor, intenta nuevamente.');
    }
}

// Manejo del formulario de registro
async function handleRegister(event) {
    event.preventDefault();
    
    const usuario = document.getElementById('usuario').value;
    const correo = document.getElementById('correo').value;
    const contrasena = document.getElementById('contrasena').value;
    const confirmarContrasena = document.getElementById('confirmar-contrasena').value;
    
    // Validaciones del frontend
    if (!usuario || !correo || !contrasena || !confirmarContrasena) {
        alert('Por favor, completa todos los campos.');
        return;
    }
    
    if (contrasena !== confirmarContrasena) {
        alert('Las contraseñas no coinciden.');
        return;
    }
    
    if (contrasena.length < 6) {
        alert('La contraseña debe tener al menos 6 caracteres.');
        return;
    }
    
    // Validación básica de email
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(correo)) {
        alert('Por favor, ingresa un correo electrónico válido.');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/usuarios/registro`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                usuario: usuario,
                correo: correo,
                contrasena: contrasena
            })
        });
        
        const data = await response.json();
        
        if (response.ok && data.success) {
            // Registro exitoso
            alert('¡Cuenta creada exitosamente! Ahora puedes iniciar sesión.');
            window.location.href = 'index.html';
        } else {
            // Error en el registro
            alert(data.message || 'Error al crear la cuenta. Intenta nuevamente.');
        }
    } catch (error) {
        console.error('Error en el registro:', error);
        alert('Error de conexión. Por favor, intenta nuevamente.');
    }
}

// Manejo del botón LED
async function toggleLED() {
    const ledButton = document.getElementById('led-button');
    const ledStatus = document.getElementById('led-status');
    const ledText = document.getElementById('led-text');
    
    try {
        // Cambiar estado local inmediatamente para mejor UX
        ledState = !ledState;
        updateLEDDisplay();
        
        // Enviar comando al backend
        const response = await fetch(`${API_BASE_URL}/api/led`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                estado: ledState
            })
        });
        
        if (response.ok) {
            const data = await response.json();
            console.log('Respuesta del LED:', data);
            showNotification(data.message, 'success');
        } else {
            // Revertir estado si falla la comunicación
            ledState = !ledState;
            updateLEDDisplay();
            alert('Error al controlar el LED. Intenta nuevamente.');
        }
    } catch (error) {
        console.error('Error al controlar LED:', error);
        // Revertir estado si hay error
        ledState = !ledState;
        updateLEDDisplay();
        alert('Error de conexión. Intenta nuevamente.');
    }
}

// Actualizar la visualización del LED
function updateLEDDisplay() {
    const ledButton = document.getElementById('led-button');
    const ledStatus = document.getElementById('led-status');
    const ledText = document.getElementById('led-text');
    
    if (ledButton && ledStatus && ledText) {
        if (ledState) {
            ledButton.textContent = 'Apagar LED';
            ledButton.classList.add('led-on');
            ledStatus.classList.add('active');
            ledText.textContent = 'LED Encendido';
        } else {
            ledButton.textContent = 'Encender LED';
            ledButton.classList.remove('led-on');
            ledStatus.classList.remove('active');
            ledText.textContent = 'LED Apagado';
        }
    }
}

// Actualización periódica de datos del sensor
function startSensorUpdates() {
    // Actualizar inmediatamente
    updateSensorData();
    
    // Actualizar cada 2 segundos
    setInterval(updateSensorData, 2000);
}

// Obtener datos del sensor desde el backend
async function updateSensorData() {
    try {
        const response = await fetch(`${API_BASE_URL}/api/sensor/potenciometro`);
        
        if (response.ok) {
            const data = await response.json();
            potValue = data.valor || 0;
            updatePotDisplay();
            console.log(`Valor del sensor actualizado: ${potValue}`);
        } else {
            console.error('Error al obtener datos del sensor:', response.status);
        }
    } catch (error) {
        console.error('Error al obtener datos del sensor:', error);
    }
}

// Actualizar la visualización del potenciómetro
function updatePotDisplay() {
    const potValueElement = document.getElementById('pot-value');
    
    if (potValueElement) {
        // Animación suave del cambio de valor
        potValueElement.style.transition = 'all 0.3s ease';
        potValueElement.textContent = Math.round(potValue);
        
        // Cambiar color según el valor
        if (potValue < 30) {
            potValueElement.style.color = '#4caf50'; // Verde para valores bajos
        } else if (potValue < 70) {
            potValueElement.style.color = '#ff9800'; // Naranja para valores medios
        } else {
            potValueElement.style.color = '#f44336'; // Rojo para valores altos
        }
    }
}

// Manejo del logout
function handleLogout() {
    if (confirm('¿Estás seguro de que quieres cerrar sesión?')) {
        window.location.href = 'index.html';
    }
}

// Utilidades adicionales
function showLoading(element) {
    if (element) {
        element.classList.add('loading');
    }
}

function hideLoading(element) {
    if (element) {
        element.classList.remove('loading');
    }
}

// Manejo de errores globales
window.addEventListener('error', function(event) {
    console.error('Error global:', event.error);
});

// Manejo de errores de promesas no capturadas
window.addEventListener('unhandledrejection', function(event) {
    console.error('Promesa rechazada:', event.reason);
});

// Función para mostrar notificaciones (opcional)
function showNotification(message, type = 'info') {
    // Crear elemento de notificación
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.textContent = message;
    
    // Estilos básicos para la notificación
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${type === 'error' ? '#f44336' : '#4caf50'};
        color: white;
        padding: 15px 20px;
        border-radius: 10px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.3);
        z-index: 1000;
        animation: slideIn 0.3s ease-out;
    `;
    
    document.body.appendChild(notification);
    
    // Remover después de 3 segundos
    setTimeout(() => {
        notification.style.animation = 'slideOut 0.3s ease-in';
        setTimeout(() => {
            if (notification.parentNode) {
                notification.parentNode.removeChild(notification);
            }
        }, 300);
    }, 3000);
}

// CSS para animaciones de notificaciones (se añade dinámicamente)
const notificationStyles = `
    @keyframes slideIn {
        from { transform: translateX(100%); opacity: 0; }
        to { transform: translateX(0); opacity: 1; }
    }
    @keyframes slideOut {
        from { transform: translateX(0); opacity: 1; }
        to { transform: translateX(100%); opacity: 0; }
    }
`;

// Añadir estilos de notificación al documento
const styleSheet = document.createElement('style');
styleSheet.textContent = notificationStyles;
document.head.appendChild(styleSheet);
