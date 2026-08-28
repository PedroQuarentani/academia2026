package com.curso.academia2026.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class gymController {

    @GetMapping ("/api/gym")
    public String gym() {
        return "OK";
    }

}
