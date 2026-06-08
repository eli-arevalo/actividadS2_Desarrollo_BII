package com.minimarket.security.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.RolRepository;

import com.minimarket.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(RolRepository rolRepository, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder){
        return args -> {

            if (rolRepository.findByNombre("CLIENTE").isEmpty()){

                Rol cliente = new Rol();
                cliente.setNombre("CLIENTE");

                rolRepository.save(cliente);
            }

            if (rolRepository.findByNombre("EMPLEADO").isEmpty()) {
                
                Rol empleado = new Rol();
                empleado.setNombre("EMPLEADO");

                rolRepository.save(empleado);
            }

            if (rolRepository.findByNombre("ADMIN").isEmpty()) {
                
                Rol admin = new Rol();
                admin.setNombre("ADMIN");

                rolRepository.save(admin);
            }
            System.out.println("Roles iniciales cargados :D");

            Rol adminRol = rolRepository.findByNombre("ADMIN").orElseThrow();
            Rol empleadoRol = rolRepository.findByNombre("EMPLEADO").orElseThrow();
    
            if (usuarioRepository.findByUsername("admin").isEmpty()) {
                
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin321"));
                admin.setRoles(Set.of(adminRol));

                usuarioRepository.save(admin);
            }

            if (usuarioRepository.findByUsername("empleado").isEmpty()) {
                
                Usuario empleado = new Usuario();
                empleado.setUsername("empleado");
                empleado.setPassword(passwordEncoder.encode("empleado321"));
                empleado.setRoles(Set.of(empleadoRol));
    
                usuarioRepository.save(empleado);
            }
    
            System.out.println("Usuarios iniciales cargados :D");


        };

    }

}
