package br.com.tricode.tricode.service;

import br.com.tricode.tricode.dto.PagamentoRequestDTO;
import br.com.tricode.tricode.dto.PagamentoResponseDTO;
import br.com.tricode.tricode.model.Pagamento;
import br.com.tricode.tricode.model.Pedido;
import br.com.tricode.tricode.repository.PagamentoRepository;
import br.com.tricode.tricode.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PagamentoService {
    
    @Autowired
    private PagamentoRepository pagamentoRepository;
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private PagarmeService pagarmeService;
    
    @Transactional
    public PagamentoResponseDTO processarPagamento(PagamentoRequestDTO request) {
        Pedido pedido = pedidoRepository.findById(request.getPedidoId())
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
        
        // Validar se o valor corresponde ao pedido
        if (request.getValor().compareTo(pedido.getValorTotal()) != 0) {
            throw new RuntimeException("Valor do pagamento não corresponde ao valor do pedido");
        }
        
        // Processar pagamento no Pagarme
        Map<String, Object> resultadoPagarme = pagarmeService.processarPagamento(request);
        
        // Criar registro de pagamento
        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        pagamento.setTipoPagamento(request.getTipoPagamento());
        pagamento.setValor(request.getValor());
        pagamento.setIdPagarme(resultadoPagarme.get("id").toString());
        
        // Mapear status do Pagarme
        String statusPagarme = resultadoPagarme.get("status").toString();
        pagamento.setStatus(mapearStatusPagarme(statusPagarme));
        
        // Adicionar dados específicos conforme tipo
        if (request.getTipoPagamento() == Pagamento.TipoPagamento.PIX && resultadoPagarme.containsKey("qrCode")) {
            pagamento.setQrCode(resultadoPagarme.get("qrCode").toString());
        }
        
        if (request.getTipoPagamento() == Pagamento.TipoPagamento.BOLETO) {
            if (resultadoPagarme.containsKey("codigoBarras")) {
                pagamento.setCodigoBarras(resultadoPagarme.get("codigoBarras").toString());
            }
        }
        
        pagamento = pagamentoRepository.save(pagamento);
        
        // Atualizar status do pedido
        if (pagamento.getStatus() == Pagamento.StatusPagamento.APROVADO) {
            pedido.setStatus(Pedido.StatusPedido.CONCLUIDO);
            pedidoRepository.save(pedido);
        } else if (pagamento.getStatus() == Pagamento.StatusPagamento.PROCESSANDO) {
            pedido.setStatus(Pedido.StatusPedido.PROCESSANDO);
            pedidoRepository.save(pedido);
        }
        
        return converterParaDTO(pagamento);
    }
    
    private Pagamento.StatusPagamento mapearStatusPagarme(String statusPagarme) {
        String status = statusPagarme.toLowerCase();
        if ("paid".equals(status) || "authorized".equals(status)) {
            return Pagamento.StatusPagamento.APROVADO;
        } else if ("pending_payment".equals(status) || "waiting_payment".equals(status)) {
            return Pagamento.StatusPagamento.PENDENTE;
        } else if ("processing".equals(status)) {
            return Pagamento.StatusPagamento.PROCESSANDO;
        } else if ("refused".equals(status) || "failed".equals(status)) {
            return Pagamento.StatusPagamento.RECUSADO;
        } else {
            return Pagamento.StatusPagamento.PENDENTE;
        }
    }
    
    public PagamentoResponseDTO buscarPorId(Long id) {
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));
        return converterParaDTO(pagamento);
    }
    
    public List<PagamentoResponseDTO> buscarPorPedido(Long pedidoId) {
        List<Pagamento> pagamentos = pagamentoRepository.findByPedidoId(pedidoId);
        return pagamentos.stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public PagamentoResponseDTO atualizarStatus(String idPagarme) {
        Map<String, Object> resultadoPagarme = pagarmeService.consultarTransacao(idPagarme);
        
        Pagamento pagamento = pagamentoRepository.findByIdPagarme(idPagarme)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));
        
        String statusPagarme = resultadoPagarme.get("status").toString();
        pagamento.setStatus(mapearStatusPagarme(statusPagarme));
        
        pagamento = pagamentoRepository.save(pagamento);
        
        // Atualizar status do pedido se necessário
        Pedido pedido = pagamento.getPedido();
        if (pagamento.getStatus() == Pagamento.StatusPagamento.APROVADO) {
            pedido.setStatus(Pedido.StatusPedido.CONCLUIDO);
            pedidoRepository.save(pedido);
        }
        
        return converterParaDTO(pagamento);
    }
    
    private PagamentoResponseDTO converterParaDTO(Pagamento pagamento) {
        PagamentoResponseDTO dto = new PagamentoResponseDTO();
        dto.setId(pagamento.getId());
        dto.setPedidoId(pagamento.getPedido().getId());
        dto.setTipoPagamento(pagamento.getTipoPagamento());
        dto.setStatus(pagamento.getStatus());
        dto.setValor(pagamento.getValor());
        dto.setIdPagarme(pagamento.getIdPagarme());
        dto.setCodigoBarras(pagamento.getCodigoBarras());
        dto.setQrCode(pagamento.getQrCode());
        dto.setDataCriacao(pagamento.getDataCriacao());
        dto.setDataAtualizacao(pagamento.getDataAtualizacao());
        return dto;
    }
}
