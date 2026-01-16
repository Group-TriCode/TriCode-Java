package br.com.tricode.tricode.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PedidoRequestDTO {
    
    @NotNull(message = "ID do cliente é obrigatório")
    private Long clienteId;
    
    @NotEmpty(message = "Pedido deve ter pelo menos um item")
    private List<ItemPedidoDTO> itens;
    
    @Data
    public static class ItemPedidoDTO {
        @NotNull(message = "ID do produto é obrigatório")
        private Long produtoId;
        
        @NotNull(message = "Quantidade é obrigatória")
        private Integer quantidade;
    }
}
