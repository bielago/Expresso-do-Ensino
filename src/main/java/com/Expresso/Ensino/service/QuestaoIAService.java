package com.Expresso.Ensino.service;

import com.Expresso.Ensino.rest.DTO.QuestaoIADTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class QuestaoIAService {

    // Chave e URL da Groq
    @Value("${GROQ_API_KEY}")
    private String apiKey;
    private final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    public QuestaoIADTO gerarQuestao(String assunto, String disciplina) {
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();

        try {
            // Prompt otimizado para retorno JSON
            String prompt = String.format(
                    "Aja como um professor especialista. Gere uma questão de múltipla escolha sobre o assunto '%s' para a disciplina '%s'.\n\n" +
                            "REGRAS:\n" +
                            "1. Gere entre 2 e 5 alternativas.\n" +
                            "2. Responda APENAS o JSON puro com os campos: 'enunciado' e 'alternativas'.\n" +
                            "3. Use aspas duplas (\") obrigatoriamente.\n\n" +
                            "ESTRUTURA:\n" +
                            "{\n" +
                            "  \"enunciado\": \"...\",\n" +
                            "  \"alternativas\": [\n" +
                            "    {\"descricao\": \"...\", \"correta\": true},\n" +
                            "    {\"descricao\": \"...\", \"correta\": false}\n" +
                            "  ]\n" +
                            "}",
                    assunto, disciplina
            );

            // Corpo da requisição com o modelo ATUALIZADO (llama-3.1)
            Map<String, Object> body = Map.of(
                    "model", "llama-3.1-8b-instant",
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "response_format", Map.of("type", "json_object")
            );

            // Configuração dos cabeçalhos de autenticação
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            // Realiza a chamada
            var response = restTemplate.postForEntity(GROQ_URL, entity, JsonNode.class);

            if (response.getBody() == null) {
                throw new RuntimeException("Resposta da IA retornou vazia.");
            }

            // Extração do conteúdo JSON conforme o padrão OpenAI/Groq
            // Estrutura: choices[0] -> message -> content
            String content = response.getBody()
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            // Converte a string JSON diretamente para o seu DTO
            return mapper.readValue(content, QuestaoIADTO.class);

        } catch (Exception e) {
            // Captura erros de rede, autenticação ou parsing
            throw new RuntimeException("Erro ao processar questão com Groq: " + e.getMessage());
        }
    }
}