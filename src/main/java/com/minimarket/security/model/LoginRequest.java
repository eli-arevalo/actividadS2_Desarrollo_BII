package com.minimarket.security.model;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//esta clase convierte el json del request del user en un objeto, o sea representa la solicitud de inicio de sesión
//tiene la info necesario para iniciar sesion
@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {

    private String username;
    private String password;

}
