package com.ebac.modulo47.service;

import com.ebac.modulo47.model.Categoria;
import com.ebac.modulo47.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public Categoria save(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }

    public List<Categoria> saveAll(List<Categoria> categorias) {
        return categoriaRepository.saveAll(categorias);
    }

    @Transactional(readOnly = true)
    public Optional<Categoria> findById(Long id) {
        return categoriaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Categoria> findAll() {
        return categoriaRepository.findAll();
    }

    public Categoria update(Long id, Categoria dados) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada: " + id));
        existente.setNome(dados.getNome());
        existente.setDescricao(dados.getDescricao());
        return categoriaRepository.save(existente);
    }

    public void delete(Long id) {
        categoriaRepository.deleteById(id);
    }
}
