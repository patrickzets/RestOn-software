package br.edu.reston.mesa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Acesso aos dados das mesas e validações de unicidade de numeração no salão
public interface MesaRepository extends JpaRepository<Mesa, Long> {

    List<Mesa> findAllByOrderByNumeroAsc();

    boolean existsByNumero(int numero);

    // Garante que o número alterado não colida com outra mesa já cadastrada
    boolean existsByNumeroAndIdNot(int numero, Long id);
}
