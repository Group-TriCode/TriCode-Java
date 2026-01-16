package br.com.tricode.tricode.dto;

import br.com.tricode.tricode.model.Pagamento;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PagamentoResponseDTO {
    private Long id;
    private Long pedidoId;
    private Pagamento.TipoPagamento tipoPagamento;
    private Pagamento.StatusPagamento status;
    private BigDecimal valor;
    private String idPagarme;
    private String codigoBarras;
    private String qrCode;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}
