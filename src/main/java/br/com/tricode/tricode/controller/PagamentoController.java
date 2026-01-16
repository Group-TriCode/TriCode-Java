package br.com.tricode.tricode.controller;

import br.com.tricode.tricode.dto.PagamentoRequestDTO;
import br.com.tricode.tricode.dto.PagamentoResponseDTO;
import br.com.tricode.tricode.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {
    
    @Autowired
    private PagamentoService pagamentoService;
    
    @PostMapping
    public ResponseEntity<PagamentoResponseDTO> processarPagamento(
            @Valid @RequestBody PagamentoRequestDTO request) {
        try {
            PagamentoResponseDTO response = pagamentoService.processarPagamento(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PagamentoResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            PagamentoResponseDTO response = pagamentoService.buscarPorId(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/pedido/{pedidoId}")
    public ResponseEntity<List<PagamentoResponseDTO>> buscarPorPedido(@PathVariable Long pedidoId) {
        List<PagamentoResponseDTO> pagamentos = pagamentoService.buscarPorPedido(pedidoId);
        return ResponseEntity.ok(pagamentos);
    }
    
    @PutMapping("/atualizar/{idPagarme}")
    public ResponseEntity<PagamentoResponseDTO> atualizarStatus(@PathVariable String idPagarme) {
        try {
            PagamentoResponseDTO response = pagamentoService.atualizarStatus(idPagarme);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
