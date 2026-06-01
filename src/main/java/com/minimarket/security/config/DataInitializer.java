package com.minimarket.security.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.minimarket.entity.Rol;
import com.minimarket.repository.RolRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(RolRepository rolRepository){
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

            if (rolRepository.findByNombre("GERENTE").isEmpty()) {
                
                Rol gerente = new Rol();
                gerente.setNombre("GERENTE");

                rolRepository.save(gerente);
            }
            System.out.println("Roles iniciales cargados :D");
        };
    }
}
