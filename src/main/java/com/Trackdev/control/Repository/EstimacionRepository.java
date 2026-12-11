package com.Trackdev.control.Repository;

import com.Trackdev.control.Entity.Enums.EstadoTarea;
import com.Trackdev.control.Entity.Estimacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface EstimacionRepository extends JpaRepository<Estimacion, Long> {

    boolean existsByTareaId(Long tareaId);

    Optional<Estimacion> findByTareaId(Long tareaId);

    @Query("SELECT e FROM Estimacion e WHERE e.perfilEstimado.id = :perfilId AND e.tarea.estado = :estado")
    List<Estimacion> findPorPerfilYEstadoTarea(Long perfilId, EstadoTarea estado);

    @Query("SELECT COALESCE(SUM(e.horasEstimadas), 0) FROM Estimacion e WHERE e.tarea.modulo.proyecto.id = :proyectoId")
    BigDecimal sumHorasEstimadasPorProyecto(Long proyectoId);

    @Query("SELECT COALESCE(SUM(e.costoEstimado), 0) FROM Estimacion e WHERE e.tarea.modulo.proyecto.id = :proyectoId")
    BigDecimal sumCostoEstimadoPorProyecto(Long proyectoId);

    @Query("SELECT COALESCE(SUM(e.horasEstimadas), 0) FROM Estimacion e WHERE e.tarea.modulo.id = :moduloId")
    BigDecimal sumHorasEstimadasPorModulo(Long moduloId);

    @Query("SELECT COALESCE(SUM(e.costoEstimado), 0) FROM Estimacion e WHERE e.tarea.modulo.id = :moduloId")
    BigDecimal sumCostoEstimadoPorModulo(Long moduloId);
}