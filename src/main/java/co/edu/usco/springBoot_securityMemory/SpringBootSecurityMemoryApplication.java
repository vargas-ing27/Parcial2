// Archivo: SpringBootSecurityMemoryApplication.java
package co.edu.usco.springBoot_securityMemory;

import org.springframework.boot.CommandLineRunner; // Importar
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Autowired; // Importar
import javax.sql.DataSource; // Importar
import java.sql.Connection; // Importar

@SpringBootApplication
public class SpringBootSecurityMemoryApplication implements CommandLineRunner {

    // Inyectar el objeto DataSource que Spring creó a partir de application.properties
    @Autowired
    private DataSource dataSource;

    public static void main(String[] args) {
        SpringApplication.run(SpringBootSecurityMemoryApplication.class, args);
    }

    // Este método se ejecuta DESPUÉS de que Spring haya intentado conectar
    @Override
    public void run(String... args) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("✅ ✅ CONEXIÓN A LA BASE DE DATOS EXITOSA: " + connection.getMetaData().getDatabaseProductName());
        } catch (Exception e) {
            // Si falla, imprimirá el error exacto (por ejemplo, contraseña incorrecta)
            System.err.println("❌ ❌ ERROR CRÍTICO AL CONECTAR A LA BD:");
            e.printStackTrace();
        }
    }
}