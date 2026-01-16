package br.com.tricode.tricode.dto;

import br.com.tricode.tricode.model.Pagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PagamentoRequestDTO {
    
    @NotNull(message = "ID do pedido é obrigatório")
    private Long pedidoId;
    
    @NotNull(message = "Tipo de pagamento é obrigatório")
    private Pagamento.TipoPagamento tipoPagamento;
    
    @NotNull(message = "Valor é obrigatório")
    @Positive(message = "Valor deve ser positivo")
    private BigDecimal valor;
    
    // Dados do cartão (para débito/crédito)
    private DadosCartaoDTO dadosCartao;
    
    // Dados do cliente para o Pagarme
    @NotNull(message = "Dados do cliente são obrigatórios")
    private DadosClientePagarmeDTO cliente;
    
    @Data
    public static class DadosCartaoDTO {
        private String numero;
        private String nomePortador;
        private String validade;
        private String cvv;
        private Integer parcelas = 1;
    }
    
    @Data
    public static class DadosClientePagarmeDTO {
        @NotNull(message = "Nome é obrigatório")
        private String nome;
        
        @NotNull(message = "Email é obrigatório")
        private String email;
        
        @NotNull(message = "CPF é obrigatório")
        private String cpf;
        
        private String telefone;
        
        @NotNull(message = "Endereço é obrigatório")
        private EnderecoDTO endereco;
    }
    
    @Data
    public static class EnderecoDTO {
        @NotNull(message = "CEP é obrigatório")
        private String cep;
        
        @NotNull(message = "Rua é obrigatória")
        private String rua;
        
        @NotNull(message = "Número é obrigatório")
        private String numero;
        
        private String complemento;
        
        @NotNull(message = "Bairro é obrigatório")
        private String bairro;
        
        @NotNull(message = "Cidade é obrigatória")
        private String cidade;
        
        @NotNull(message = "Estado é obrigatório")
        private String estado;
    }
}
