package br.com.tricode.tricode.service;

import br.com.tricode.tricode.dto.PagamentoRequestDTO;
import br.com.tricode.tricode.model.Pagamento;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class PagarmeService {
    
    @Autowired
    private WebClient pagarmeWebClient;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public Map<String, Object> processarPagamento(PagamentoRequestDTO request) {
        Map<String, Object> pagamentoData = new HashMap<>();
        
        // Montar dados do pagamento conforme tipo
        switch (request.getTipoPagamento()) {
            case CREDITO:
            case DEBITO:
                pagamentoData = criarPagamentoCartao(request);
                break;
            case PIX:
                pagamentoData = criarPagamentoPix(request);
                break;
            case BOLETO:
                pagamentoData = criarPagamentoBoleto(request);
                break;
        }
        
        // Fazer requisição para Pagarme
        Mono<String> response = pagarmeWebClient.post()
                .uri("/transactions")
                .bodyValue(pagamentoData)
                .retrieve()
                .bodyToMono(String.class);
        
        try {
            String responseBody = response.block();
            JsonNode jsonResponse = objectMapper.readTree(responseBody);
            
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("id", jsonResponse.get("id").asText());
            resultado.put("status", jsonResponse.get("status").asText());
            
            // Extrair dados específicos conforme tipo de pagamento
            if (request.getTipoPagamento() == Pagamento.TipoPagamento.PIX) {
                if (jsonResponse.has("qr_code")) {
                    resultado.put("qrCode", jsonResponse.get("qr_code").asText());
                }
            } else if (request.getTipoPagamento() == Pagamento.TipoPagamento.BOLETO) {
                if (jsonResponse.has("boleto_url")) {
                    resultado.put("urlBoleto", jsonResponse.get("boleto_url").asText());
                }
                if (jsonResponse.has("boleto_barcode")) {
                    resultado.put("codigoBarras", jsonResponse.get("boleto_barcode").asText());
                }
            }
            
            return resultado;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar pagamento no Pagarme: " + e.getMessage(), e);
        }
    }
    
    private Map<String, Object> criarPagamentoCartao(PagamentoRequestDTO request) {
        Map<String, Object> data = new HashMap<>();
        data.put("amount", request.getValor().multiply(new BigDecimal("100")).intValue()); // Converter para centavos
        data.put("payment_method", request.getTipoPagamento() == Pagamento.TipoPagamento.CREDITO ? "credit_card" : "debit_card");
        data.put("installments", request.getDadosCartao().getParcelas());
        
        // Dados do cartão
        Map<String, Object> cardData = new HashMap<>();
        cardData.put("card_number", request.getDadosCartao().getNumero().replaceAll("\\s", ""));
        cardData.put("card_holder_name", request.getDadosCartao().getNomePortador());
        cardData.put("card_expiration_date", request.getDadosCartao().getValidade().replace("/", ""));
        cardData.put("card_cvv", request.getDadosCartao().getCvv());
        data.put("card", cardData);
        
        // Dados do cliente
        data.putAll(criarDadosCliente(request.getCliente()));
        
        return data;
    }
    
    private Map<String, Object> criarPagamentoPix(PagamentoRequestDTO request) {
        Map<String, Object> data = new HashMap<>();
        data.put("amount", request.getValor().multiply(new BigDecimal("100")).intValue());
        data.put("payment_method", "pix");
        data.putAll(criarDadosCliente(request.getCliente()));
        return data;
    }
    
    private Map<String, Object> criarPagamentoBoleto(PagamentoRequestDTO request) {
        Map<String, Object> data = new HashMap<>();
        data.put("amount", request.getValor().multiply(new BigDecimal("100")).intValue());
        data.put("payment_method", "boleto");
        data.putAll(criarDadosCliente(request.getCliente()));
        return data;
    }
    
    private Map<String, Object> criarDadosCliente(PagamentoRequestDTO.DadosClientePagarmeDTO cliente) {
        Map<String, Object> customerData = new HashMap<>();
        customerData.put("name", cliente.getNome());
        customerData.put("email", cliente.getEmail());
        customerData.put("document_number", cliente.getCpf().replaceAll("[^0-9]", ""));
        customerData.put("phone", criarDadosTelefone(cliente.getTelefone()));
        customerData.put("address", criarDadosEndereco(cliente.getEndereco()));
        return customerData;
    }
    
    private Map<String, Object> criarDadosTelefone(String telefone) {
        Map<String, Object> phoneData = new HashMap<>();
        String telefoneLimpo = telefone.replaceAll("[^0-9]", "");
        if (telefoneLimpo.length() >= 10) {
            phoneData.put("ddd", telefoneLimpo.substring(0, 2));
            phoneData.put("number", telefoneLimpo.substring(2));
        }
        return phoneData;
    }
    
    private Map<String, Object> criarDadosEndereco(PagamentoRequestDTO.EnderecoDTO endereco) {
        Map<String, Object> addressData = new HashMap<>();
        addressData.put("street", endereco.getRua());
        addressData.put("street_number", endereco.getNumero());
        addressData.put("complementary", endereco.getComplemento() != null ? endereco.getComplemento() : "");
        addressData.put("neighborhood", endereco.getBairro());
        addressData.put("city", endereco.getCidade());
        addressData.put("state", endereco.getEstado());
        addressData.put("zipcode", endereco.getCep().replaceAll("[^0-9]", ""));
        return addressData;
    }
    
    public Map<String, Object> consultarTransacao(String idPagarme) {
        Mono<String> response = pagarmeWebClient.get()
                .uri("/transactions/{id}", idPagarme)
                .retrieve()
                .bodyToMono(String.class);
        
        try {
            String responseBody = response.block();
            JsonNode jsonResponse = objectMapper.readTree(responseBody);
            
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("id", jsonResponse.get("id").asText());
            resultado.put("status", jsonResponse.get("status").asText());
            
            return resultado;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao consultar transação no Pagarme: " + e.getMessage(), e);
        }
    }
}
