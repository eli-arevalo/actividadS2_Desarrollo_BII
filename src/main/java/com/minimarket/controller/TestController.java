package com.minimarket.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/cliente/test")
    public String cliente(){
        return "Acceso cliente";
    }

    @GetMapping("/gerente/test")
    public String gerente(){
        return "Acceso Gerente";
    }
}
