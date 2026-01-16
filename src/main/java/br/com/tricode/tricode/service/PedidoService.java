package br.com.tricode.tricode.service;

import br.com.tricode.tricode.dto.PedidoRequestDTO;
import br.com.tricode.tricode.model.*;
import br.com.tricode.tricode.repository.ClienteRepository;
import br.com.tricode.tricode.repository.PedidoRepository;
import br.com.tricode.tricode.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ProdutoRepository produtoRepository;
    
    @Transactional
    public Pedido criarPedido(PedidoRequestDTO request) {
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setStatus(Pedido.StatusPedido.PENDENTE);
        
        List<ItemPedido> itens = new ArrayList<>();
        BigDecimal valorTotal = BigDecimal.ZERO;
        
        for (PedidoRequestDTO.ItemPedidoDTO itemDTO : request.getItens()) {
            Produto produto = produtoRepository.findById(itemDTO.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + itemDTO.getProdutoId()));
            
            if (!produto.getAtivo()) {
                throw new RuntimeException("Produto inativo: " + produto.getNome());
            }
            
            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(produto.getPreco());
            item.setSubtotal(produto.getPreco().multiply(new BigDecimal(itemDTO.getQuantidade())));
            
            itens.add(item);
            valorTotal = valorTotal.add(item.getSubtotal());
        }
        
        pedido.setItens(itens);
        pedido.setValorTotal(valorTotal);
        
        return pedidoRepository.save(pedido);
    }
    
    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    }
    
    public List<Pedido> buscarPorCliente(Long clienteId) {
        return pedidoRepository.findByClienteId(clienteId);
    }
}
