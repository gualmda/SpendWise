package br.edu.ifpb.spendwise.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import br.edu.ifpb.spendwise.repository.CategoriaRepository;
import br.edu.ifpb.spendwise.repository.ComentarioRepository;
import br.edu.ifpb.spendwise.repository.ContaRepository;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;
import br.edu.ifpb.spendwise.repository.TransacaoRepository;

@DataJpaTest
class ModelMappingTest {

    @Autowired CorrentistaRepository correntistaRepository;
    @Autowired ContaRepository contaRepository;
    @Autowired CategoriaRepository categoriaRepository;
    @Autowired TransacaoRepository transacaoRepository;
    @Autowired ComentarioRepository comentarioRepository;

    @Test
    void persisteRelacionamentosEExcluiEmCascataAPartirDoCorrentista() {
        Correntista correntista = new Correntista();
        correntista.setNome("Ana");
        correntista.setLogin("ana");
        correntista.setSenha("senha123");
        correntistaRepository.save(correntista);

        Categoria categoria = new Categoria();
        categoria.setNome("Saúde e Remédios");
        categoria.setNatureza(Natureza.SAIDA);
        categoria.setOrdem(1);
        categoria.setAtiva(true);
        categoriaRepository.save(categoria);

        Conta conta = new Conta();
        conta.setNumero("3212-1");
        conta.setDescricao("Minha conta");
        conta.setTipo(TipoConta.CORRENTE);
        conta.setCorrentista(correntista);
        correntista.adicionarConta(conta);
        contaRepository.save(conta);

        Transacao transacao = new Transacao();
        transacao.setData(LocalDate.of(2026, 9, 28));
        transacao.setDescricao("Consulta");
        transacao.setValor(new BigDecimal("119.00"));
        transacao.setMovimento(Movimento.DEBITO);
        transacao.setConta(conta);
        transacao.setCategoria(categoria);
        conta.adicionarTransacao(transacao);
        transacaoRepository.save(transacao);

        Comentario comentario = new Comentario();
        comentario.setTexto("Consulta mensal");
        comentario.setTransacao(transacao);
        transacao.setComentario(comentario);
        comentarioRepository.save(comentario);

        Long categoriaId = categoria.getId();
        correntistaRepository.delete(correntista);
        correntistaRepository.flush();

        assertThat(contaRepository.count()).isZero();
        assertThat(transacaoRepository.count()).isZero();
        assertThat(comentarioRepository.count()).isZero();
        assertThat(categoriaRepository.findById(categoriaId)).isPresent();
    }

    @Test
    void loginDoCorrentistaEhUnico() {
        Correntista primeiro = new Correntista();
        primeiro.setNome("Ana");
        primeiro.setLogin("mesmo-login");
        primeiro.setSenha("senha123");
        correntistaRepository.saveAndFlush(primeiro);

        Correntista segundo = new Correntista();
        segundo.setNome("Bia");
        segundo.setLogin("mesmo-login");
        segundo.setSenha("senha123");

        org.junit.jupiter.api.Assertions.assertThrows(
            RuntimeException.class,
            () -> correntistaRepository.saveAndFlush(segundo)
        );
    }
}
