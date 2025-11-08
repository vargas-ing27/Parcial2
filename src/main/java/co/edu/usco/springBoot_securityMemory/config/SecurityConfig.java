package co.edu.usco.springBoot_securityMemory.config;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

// Importaciones necesarias para manejar la codificación de contraseñas
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories; 

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    // 1. DEFINICIÓN DEL PASSWORD ENCODER
    // Este bean es CLAVE. El DelegatingPasswordEncoder reconoce el prefijo {noop}.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
    
    // 2. CONFIGURACIÓN DEL DETALLE DEL USUARIO (JDBC)
    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
        manager.setUsersByUsernameQuery("SELECT username, password, true as enabled FROM users WHERE username = ?");
        manager.setAuthoritiesByUsernameQuery("SELECT username, authority FROM authorities WHERE username = ?");
        
        // NO agregamos setPasswordEncoder aquí. El bean global lo maneja.
        
        return manager;
    }

    // 3. REGLAS DE AUTORIZACIÓN Y ACCESO
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
        .csrf(csrf -> csrf.disable()) // Desactiva CSRF
        
        .authorizeHttpRequests((auth) -> auth
            // Rutas generales y estáticas
            .requestMatchers("/css/**", "/login", "/403").permitAll()
            
            // 1. RUTA PRINCIPAL (Visualización): Accesible para todos los roles del Parqueadero
            .requestMatchers("/").hasAnyAuthority("ROLE_ADMINISTRADOR", "ROLE_ACOMODADOR", "ROLE_CLIENTE")

            // 2. REGISTRAR ENTRADA: Solo ADMINISTRADOR
            .requestMatchers("/registrar/entrada", "/guardar/entrada").hasAuthority("ROLE_ADMINISTRADOR")

            // 3. ACTUALIZAR UBICACIÓN: ADMINISTRADOR y ACOMODADOR
            .requestMatchers("/actualizar/ubicacion/**").hasAnyAuthority("ROLE_ADMINISTRADOR", "ROLE_ACOMODADOR")

            // 4. ELIMINAR/REGISTRAR SALIDA: Solo ADMINISTRADOR
            .requestMatchers("/eliminar/**", "/registrar/salida/**").hasAuthority("ROLE_ADMINISTRADOR")
            
            // Cualquier otra petición requiere autenticación
            .anyRequest().authenticated()
        )
        // Configuración del Formulario de Login
        .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
        )
        // Configuración de Logout
        .logout(logout -> logout 
            .permitAll()
        )
        // Manejo de excepciones
        .exceptionHandling(ex -> ex.accessDeniedPage("/403"));
        
        return http.build();
    }
}