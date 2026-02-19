package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.CadastroDTO;
import com.Expresso.Ensino.service.CadastroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class CadastroController {

    @Autowired
    private CadastroService cadastroService;

    @PostMapping("/cadastrar")
    public ResponseEntity<Object> cadastrar(@RequestBody CadastroDTO dto) {
        try {
            Object usuarioSalvo = cadastroService.salvar(dto);
            return ResponseEntity.ok(usuarioSalvo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}