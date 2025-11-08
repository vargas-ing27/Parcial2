// Archivo: co.edu.usco.springBoot_securityMemory.repository.EntradaSalidaRepository.java

package co.edu.usco.springBoot_securityMemory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import co.edu.usco.springBoot_securityMemory.model.EntradaSalida;

@Repository
public interface EntradaSalidaRepository extends JpaRepository<EntradaSalida, Long> {
}