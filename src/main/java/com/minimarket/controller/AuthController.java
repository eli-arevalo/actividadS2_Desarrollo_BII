
//esta clase tiene la responsabilidad de recibir las peticiones http, coordinar los componentes necesarios y devolver una respuesta http
//o sea recibe loginrequest, pide a spring que autentique, generar el jwt y devolver JwtResponse

package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.security.model.JwtResponse;
import com.minimarket.security.model.LoginRequest;
import com.minimarket.security.model.RegisterRequest;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.RolService;
import com.minimarket.service.UsuarioService;
import com.minimarket.entity.Rol;

import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtUtil jwtUtil;
    private final UsuarioService usuarioService;
    private final RolService rolService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            AuthenticationManager authenticationManager,
            CustomUserDetailsService customUserDetailsService,
            JwtUtil jwtUtil,
            UsuarioService usuarioService,
            RolService rolService,
            PasswordEncoder passwordEncoder) {

        this.authenticationManager = authenticationManager;
        this.customUserDetailsService = customUserDetailsService;
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
        this.rolService = rolService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public JwtResponse login(
            @RequestBody LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(
                        request.getUsername()
                );

        String token =
                jwtUtil.generateToken(userDetails);

        return new JwtResponse(token);
    }

    @PostMapping("/register")
    public String register(

        @RequestBody RegisterRequest request) {

            if (usuarioService.findByUsername(request.getUsername()).isPresent()) {
                return "El usuario ya existe";
            }

            Rol rolCliente = rolService.findByNombre("CLIENTE").orElseThrow(() -> 
                new RuntimeException("Rol CLIENTE no encontrado :c"));
            
            Usuario usuario = new Usuario();

            usuario.setUsername( request.getUsername());

            usuario.setPassword(passwordEncoder.encode(request.getPassword()));

            usuario.setRoles(Set.of(rolCliente));
            usuarioService.save(usuario);

            return "Usuario registrado de forma exitosa :D";
        }
    
    @GetMapping("/test")
    public String test(){
        return "JWT funcionando correctamente >:D";
    }
    
}
