// Archivo: co.edu.usco.springBoot_securityMemory.repository.TipoVehiculoRepository.java

package co.edu.usco.springBoot_securityMemory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import co.edu.usco.springBoot_securityMemory.model.TipoVehiculo;

@Repository
public interface TipoVehiculoRepository extends JpaRepository<TipoVehiculo, Long> {
}