package com.ebac.modulo47;

import com.ebac.modulo47.model.Categoria;
import com.ebac.modulo47.model.Produto;
import com.ebac.modulo47.service.CategoriaService;
import com.ebac.modulo47.service.ProdutoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class ProdutoServiceTest {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private CategoriaService categoriaService;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = categoriaService.save(new Categoria("Eletrônicos", "Produtos eletrônicos em geral"));
    }

    @Test
    void deveSalvarEBuscarProdutoPorId() {
        Produto salvo = produtoService.save(new Produto("Teclado", "Desc", new BigDecimal("100"), categoria));
        Optional<Produto> encontrado = produtoService.findById(salvo.getId());

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNome()).isEqualTo("Teclado");
    }

    @Test
    void deveBuscarProdutoPorNomeExato() {
        produtoService.saveAll(List.of(
                new Produto("Teclado", "Desc", new BigDecimal("100"), categoria),
                new Produto("Mouse", "Desc", new BigDecimal("50"), categoria)
        ));

        List<Produto> resultado = produtoService.findByNomeExato("Teclado");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNome()).isEqualTo("Teclado");
    }

    @Test
    void deveListarComPaginacao() {
        produtoService.saveAll(List.of(
                new Produto("Produto A", "Desc", new BigDecimal("10"), categoria),
                new Produto("Produto B", "Desc", new BigDecimal("20"), categoria),
                new Produto("Produto C", "Desc", new BigDecimal("30"), categoria),
                new Produto("Produto D", "Desc", new BigDecimal("40"), categoria),
                new Produto("Produto E", "Desc", new BigDecimal("50"), categoria)
        ));

        Page<Produto> pagina = produtoService.listarPaginado(0, 3);

        assertThat(pagina.getContent()).hasSize(3);
        assertThat(pagina.getTotalElements()).isEqualTo(5);
        assertThat(pagina.getTotalPages()).isEqualTo(2);
    }

    @Test
    void deveFiltrarPorNomeComOrdenacao() {
        produtoService.saveAll(List.of(
                new Produto("Teclado Mecânico", "Desc", new BigDecimal("300"), categoria),
                new Produto("Teclado Membrana", "Desc", new BigDecimal("90"), categoria),
                new Produto("Mouse Gamer", "Desc", new BigDecimal("200"), categoria)
        ));

        Page<Produto> asc = produtoService.filtrarPorNome("teclado", 0, 10, "ASC");
        assertThat(asc.getContent()).hasSize(2);
        assertThat(asc.getContent().get(0).getNome()).isEqualTo("Teclado Mecânico");
        assertThat(asc.getContent().get(1).getNome()).isEqualTo("Teclado Membrana");

        Page<Produto> desc = produtoService.filtrarPorNome("teclado", 0, 10, "DESC");
        assertThat(desc.getContent().get(0).getNome()).isEqualTo("Teclado Membrana");
    }

    @Test
    void deveDeletarProduto() {
        Produto salvo = produtoService.save(new Produto("Temporário", "Desc", new BigDecimal("1"), categoria));
        Long id = salvo.getId();

        produtoService.delete(id);

        assertThat(produtoService.findById(id)).isEmpty();
    }
}
