// Archivo: co.edu.usco.springBoot_securityMemory.controller.ParqueaderoController.java

package co.edu.usco.springBoot_securityMemory.controller;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.security.access.prepost.PreAuthorize; // Importante para la autorización de métodos
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import co.edu.usco.springBoot_securityMemory.model.EntradaSalida;
import co.edu.usco.springBoot_securityMemory.model.TipoVehiculo;
import co.edu.usco.springBoot_securityMemory.repository.EntradaSalidaRepository;
import co.edu.usco.springBoot_securityMemory.repository.TipoVehiculoRepository;

@Controller
public class ParqueaderoController {

    private final EntradaSalidaRepository entradaSalidaRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;

    public ParqueaderoController(
        EntradaSalidaRepository entradaSalidaRepository, 
        TipoVehiculoRepository tipoVehiculoRepository
    ) {
        this.entradaSalidaRepository = entradaSalidaRepository;
        this.tipoVehiculoRepository = tipoVehiculoRepository;
    }

    // ----------------------------------------------------
    // VISTAS DE SEGURIDAD (Se mantienen sin cambios)
    // ----------------------------------------------------
    
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/403")
    public String accessDenied(Model model) {
        model.addAttribute("message", "No tienes permisos para realizar esta acción 😢");
        return "403";
    }

    // ----------------------------------------------------
    // 1. VISUALIZAR ENTRADAS (Roles: ADMINISTRADOR, ACOMODADOR, CLIENTE)
    // ----------------------------------------------------
    
    @GetMapping("/")
    // Nota: La autorización de roles se completará en el SecurityConfig
    public String home(Model model) {
        // Filtrar solo entradas que aún no tienen hora de salida (o mostrar todas, según el requisito)
        // Por simplicidad, mostramos todas las entradas registradas
        List<EntradaSalida> entradas = entradaSalidaRepository.findAll();
        model.addAttribute("entradas", entradas);
        return "home";
    }

    // ----------------------------------------------------
    // 2. REGISTRAR ENTRADA (Roles: ADMINISTRADOR)
    // ----------------------------------------------------

    @PreAuthorize("hasAuthority('ROLE_ADMINISTRADOR')") // Solo el administrador puede crear
    @GetMapping("/registrar/entrada")
    public String nuevaEntrada(Model model) {
        List<TipoVehiculo> tiposVehiculo = tipoVehiculoRepository.findAll();
        model.addAttribute("entrada", new EntradaSalida());
        model.addAttribute("tiposVehiculo", tiposVehiculo);
        return "new"; // Usaremos new.html para la entrada
    }

    @PreAuthorize("hasAuthority('ROLE_ADMINISTRADOR')") // Solo el administrador puede guardar
    @PostMapping("/guardar/entrada")
    public String guardarEntrada(@ModelAttribute EntradaSalida entrada) {
        // La horaEntrada se setea en el constructor de EntradaSalida
        // Aseguramos que la HoraSalida sea nula al registrar una entrada
        entrada.setHoraSalida(null); 
        entradaSalidaRepository.save(entrada);
        return "redirect:/";
    }

    // ----------------------------------------------------
    // 3. ACTUALIZAR UBICACIÓN (Roles: ADMINISTRADOR, ACOMODADOR)
    // ----------------------------------------------------
    
    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRADOR', 'ROLE_ACOMODADOR')")
    @GetMapping("/actualizar/ubicacion/{id}")
    public String editarUbicacion(@PathVariable Long id, Model model) {
        EntradaSalida entrada = entradaSalidaRepository.findById(id).orElse(null);
        model.addAttribute("entrada", entrada);
        return "edit"; // Usaremos edit.html para actualizar la ubicación
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMINISTRADOR', 'ROLE_ACOMODADOR')")
    @PostMapping("/actualizar/ubicacion")
    public String actualizarUbicacion(@ModelAttribute EntradaSalida entradaActualizada) {
        EntradaSalida entradaExistente = entradaSalidaRepository.findById(entradaActualizada.getId()).orElse(null);
        
        if (entradaExistente != null) {
            // Lo más importante: SOLO se permite modificar la ubicación
            entradaExistente.setUbicacion(entradaActualizada.getUbicacion());
            
            // Mantenemos la hora de salida existente (si la hay)
            // Para el acomodador solo es cambiar ubicación, no dar salida
            
            entradaSalidaRepository.save(entradaExistente);
        }
        return "redirect:/";
    }
    
    // ----------------------------------------------------
    // 4. REGISTRAR SALIDA (Roles: ADMINISTRADOR)
    // ----------------------------------------------------
    
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRADOR')")
    @GetMapping("/registrar/salida/{id}")
    public String registrarSalida(@PathVariable Long id) {
        EntradaSalida entradaExistente = entradaSalidaRepository.findById(id).orElse(null);
        
        if (entradaExistente != null && entradaExistente.getHoraSalida() == null) {
            // Registra la hora de salida actual (campo editable solo al salir)
            entradaExistente.setHoraSalida(LocalDateTime.now());
            entradaSalidaRepository.save(entradaExistente);
        }
        return "redirect:/";
    }

    // ----------------------------------------------------
    // 5. ELIMINAR REGISTRO (Roles: ADMINISTRADOR)
    // ----------------------------------------------------

    @PreAuthorize("hasAuthority('ROLE_ADMINISTRADOR')") // Solo el administrador puede eliminar
    @GetMapping("/eliminar/{id}")
    public String eliminarRegistro(@PathVariable Long id) {
        entradaSalidaRepository.deleteById(id);
        return "redirect:/";
    }
}