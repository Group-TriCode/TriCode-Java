package br.com.tricode.tricode.repository;

import br.com.tricode.tricode.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    List<Pagamento> findByPedidoId(Long pedidoId);
    Optional<Pagamento> findByIdPagarme(String idPagarme);
}
