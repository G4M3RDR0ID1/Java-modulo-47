package com.ebac.modulo47.controller;

import com.ebac.modulo47.model.Produto;
import com.ebac.modulo47.service.ProdutoService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para o recurso Produto.
 *
 * Endpoints disponíveis:
 *   GET    /produtos                          → lista paginada (page, size, sort)
 *   GET    /produtos/{id}                     → busca por ID
 *   GET    /produtos/buscar?nome=X            → busca por nome exato (JPQL)
 *   GET    /produtos/filtrar?nome=X&page=0&size=5&direcao=ASC  → filtro + paginação + ordenação
 *   POST   /produtos                          → cria novo produto
 *   PUT    /produtos/{id}                     → atualiza produto existente
 *   DELETE /produtos/{id}                     → remove produto
 */
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    /**
     * Lista todos os produtos com paginação e ordenação por nome ASC.
     * Parâmetros query: page (padrão 0), size (padrão 10)
     */
    @GetMapping
    public Page<Produto> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return produtoService.listarPaginado(page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
        return produtoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Busca produtos pelo nome exato via JPQL com parâmetro nomeado.
     * Exemplo: GET /produtos/buscar?nome=Teclado Mecânico
     */
    @GetMapping("/buscar")
    public List<Produto> buscarPorNome(@RequestParam String nome) {
        return produtoService.findByNomeExato(nome);
    }

    /**
     * Filtra por trecho do nome com paginação e ordenação configurável.
     * Exemplo: GET /produtos/filtrar?nome=teclado&page=0&size=5&direcao=DESC
     */
    @GetMapping("/filtrar")
    public Page<Produto> filtrar(
            @RequestParam String nome,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "ASC") String direcao) {
        return produtoService.filtrarPorNome(nome, page, size, direcao);
    }

    @PostMapping
    public ResponseEntity<Produto> criar(@RequestBody Produto produto) {
        Produto salvo = produtoService.save(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody Produto dados) {
        try {
            return ResponseEntity.ok(produtoService.update(id, dados));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        produtoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
