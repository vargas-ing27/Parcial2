// Archivo: co.edu.usco.springBoot_securityMemory.model.TipoVehiculo.java

package co.edu.usco.springBoot_securityMemory.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tipos_vehiculo")
public class TipoVehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre; // Ej: Carro, Motocicleta, Camioneta

    // Relación inversa para saber qué EntradasSalidas usan este tipo
    @OneToMany(mappedBy = "tipoVehiculo")
    private List<EntradaSalida> entradas;

    // --- Constructor, Getters y Setters ---
    
    public TipoVehiculo() {}
    
    public TipoVehiculo(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<EntradaSalida> getEntradas() {
        return entradas;
    }

    public void setEntradas(List<EntradaSalida> entradas) {
        this.entradas = entradas;
    }
}