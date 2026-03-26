package com.ebac.modulo47.repository;

import com.ebac.modulo47.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /**
     * Busca produtos pelo nome exato usando JPQL com parâmetro nomeado.
     * JOIN FETCH carrega a categoria junto para evitar o problema N+1.
     */
    @Query("SELECT p FROM Produto p JOIN FETCH p.categoria WHERE p.nome = :nome")
    List<Produto> findByNomeExato(@Param("nome") String nome);

    /**
     * Busca parcial por nome (case-insensitive) com suporte a paginação.
     */
    @Query("SELECT p FROM Produto p JOIN FETCH p.categoria c " +
           "WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :trecho, '%'))")
    Page<Produto> findByNomeContendo(@Param("trecho") String trecho, Pageable pageable);

    /**
     * Lista todos os produtos com paginação.
     * countQuery separada é necessária quando JOIN FETCH é usado com Page.
     */
    @Query(value = "SELECT p FROM Produto p JOIN FETCH p.categoria",
           countQuery = "SELECT COUNT(p) FROM Produto p")
    Page<Produto> findAllComPaginacao(Pageable pageable);
}
