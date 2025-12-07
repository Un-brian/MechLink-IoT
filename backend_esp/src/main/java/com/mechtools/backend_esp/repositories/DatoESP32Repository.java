package com.mechtools.backend_esp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.mechtools.backend_esp.entities.DatoEsp32;
import java.util.Optional;

@Repository
public interface DatoEsp32Repository extends JpaRepository<DatoEsp32, Integer> {
    
    /**
     * Encuentra el registro más reciente ordenado por ID descendente
     * Útil para obtener el último dato del sensor ESP32
     * 
     * @return Optional<DatoEsp32> - El registro más reciente o vacío si no hay datos
     */
    @Query("SELECT d FROM DatoEsp32 d ORDER BY d.id DESC")
    Optional<DatoEsp32> findTopByOrderByIdDesc();
    
    /**
     * Encuentra el registro más reciente ordenado por fecha descendente
     * Alternativa más precisa para obtener el dato más actual
     * 
     * @return Optional<DatoEsp32> - El registro más reciente por fecha
     */
    @Query("SELECT d FROM DatoEsp32 d ORDER BY d.fecha DESC")
    Optional<DatoEsp32> findTopByOrderByFechaDesc();
}