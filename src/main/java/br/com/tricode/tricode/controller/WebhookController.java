package br.com.tricode.tricode.controller;

import br.com.tricode.tricode.service.PagamentoService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {
    
    @Autowired
    private PagamentoService pagamentoService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @PostMapping("/pagarme")
    public ResponseEntity<String> receberWebhookPagarme(@RequestBody String payload) {
        try {
            JsonNode jsonNode = objectMapper.readTree(payload);
            
            // Verificar se é um evento de transação
            if (jsonNode.has("type") && jsonNode.get("type").asText().equals("transaction")) {
                JsonNode data = jsonNode.get("data");
                if (data != null && data.has("id")) {
                    String idPagarme = data.get("id").asText();
                    
                    // Atualizar status do pagamento
                    pagamentoService.atualizarStatus(idPagarme);
                    
                    return ResponseEntity.ok("Webhook processado com sucesso");
                }
            }
            
            return ResponseEntity.ok("Webhook recebido mas não processado");
        } catch (Exception e) {
            // Log do erro (em produção, usar um logger adequado)
            System.err.println("Erro ao processar webhook: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao processar webhook");
        }
    }
}
