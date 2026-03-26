package com.ebac.modulo47.service;

import com.ebac.modulo47.model.Categoria;
import com.ebac.modulo47.model.Produto;
import com.ebac.modulo47.repository.CategoriaRepository;
import com.ebac.modulo47.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(ProdutoRepository produtoRepository, CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public Produto save(Produto produto) {
        return produtoRepository.save(produto);
    }

    public List<Produto> saveAll(List<Produto> produtos) {
        return produtoRepository.saveAll(produtos);
    }

    @Transactional(readOnly = true)
    public Optional<Produto> findById(Long id) {
        return produtoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Produto> findByNomeExato(String nome) {
        return produtoRepository.findByNomeExato(nome);
    }

    /**
     * Lista todos os produtos paginados, ordenados por nome ASC.
     */
    @Transactional(readOnly = true)
    public Page<Produto> listarPaginado(int pagina, int tamanho) {
        PageRequest pageRequest = PageRequest.of(pagina, tamanho, Sort.by("nome").ascending());
        return produtoRepository.findAllComPaginacao(pageRequest);
    }

    /**
     * Filtra por trecho do nome com paginação e ordenação configurável.
     *
     * @param direcao "ASC" ou "DESC"
     */
    @Transactional(readOnly = true)
    public Page<Produto> filtrarPorNome(String trecho, int pagina, int tamanho, String direcao) {
        Sort sort = "DESC".equalsIgnoreCase(direcao)
                ? Sort.by("nome").descending()
                : Sort.by("nome").ascending();
        return produtoRepository.findByNomeContendo(trecho, PageRequest.of(pagina, tamanho, sort));
    }

    public Produto update(Long id, Produto dados) {
        Produto existente = produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));

        Categoria categoria = categoriaRepository.findById(dados.getCategoria().getId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada: " + dados.getCategoria().getId()));

        existente.setNome(dados.getNome());
        existente.setDescricao(dados.getDescricao());
        existente.setPreco(dados.getPreco());
        existente.setCategoria(categoria);
        return produtoRepository.save(existente);
    }

    public void delete(Long id) {
        produtoRepository.deleteById(id);
    }
}
