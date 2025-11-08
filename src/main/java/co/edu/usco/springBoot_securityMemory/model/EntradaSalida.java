// Archivo: co.edu.usco.springBoot_securityMemory.model.EntradaSalida.java

package co.edu.usco.springBoot_securityMemory.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// (Opcional, pero recomendado para manejar fechas y horas de forma moderna)
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "entradas_salidas")
public class EntradaSalida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Placa del vehículo: alfanumérico, máximo 6 caracteres
    @Column(length = 6, nullable = false)
    private String placa;

    // Hora de entrada (usamos LocalDateTime para fecha y hora)
    private LocalDateTime horaEntrada;

    // Hora de salida (campo editable solo al salir)
    private LocalDateTime horaSalida;

    // Ubicación asignada (ej: A-2, B-41)
    @Column(length = 10, nullable = false)
    private String ubicacion;
    
    // Relación con el Tipo de Vehículo (Tabla independiente)
    @ManyToOne
    @JoinColumn(name = "tipo_vehiculo_id", nullable = false)
    private TipoVehiculo tipoVehiculo;


    // Constructor por defecto (necesario para JPA)
    public EntradaSalida() {
        // Al crearse la entrada, se registra la hora actual
        this.horaEntrada = LocalDateTime.now();
    }
    
    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        // Aseguramos que la placa se guarde en mayúsculas y truncada a 6 caracteres
        this.placa = placa != null ? placa.toUpperCase().substring(0, Math.min(placa.length(), 6)) : null;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalDateTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalDateTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        // Aseguramos que la ubicación se guarde en mayúsculas
        this.ubicacion = ubicacion != null ? ubicacion.toUpperCase() : null;
    }
    
    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(TipoVehiculo tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    // Método auxiliar para mostrar la hora de entrada formateada en la vista (Thymeleaf)
    public String getHoraEntradaFormateada() {
        return horaEntrada != null ? horaEntrada.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "";
    }
    
    // Método auxiliar para mostrar la hora de salida formateada en la vista
    public String getHoraSalidaFormateada() {
        return horaSalida != null ? horaSalida.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "PENDIENTE";
    }
}