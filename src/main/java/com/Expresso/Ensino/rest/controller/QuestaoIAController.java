package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.QuestaoIADTO; // Import corrigido
import com.Expresso.Ensino.service.QuestaoIAService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ia")
public class QuestaoIAController {

    private final QuestaoIAService iaService;

    public QuestaoIAController(QuestaoIAService iaService) {
        this.iaService = iaService;
    }

    @GetMapping("/gerar")
    public QuestaoIADTO gerar(@RequestParam String assunto, @RequestParam String disciplina) {
        return iaService.gerarQuestao(assunto, disciplina);
    }
}