package br.edu.ifpb.spendwise.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.ifpb.spendwise.model.Conta;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.model.TipoConta;
import br.edu.ifpb.spendwise.repository.ContaRepository;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@Service
public class ContaService {
    private final ContaRepository contas;
    private final CorrentistaRepository correntistas;
    public ContaService(ContaRepository contas, CorrentistaRepository correntistas) {
        this.contas = contas;
        this.correntistas = correntistas;
    }
    @Transactional(readOnly = true)
    public Page<Conta> listar(Long usuarioId, boolean admin, Pageable pageable) {
        Page<Conta> pagina = admin
            ? contas.findAllByOrderByDescricaoAsc(pageable)
            : contas.findByCorrentistaIdOrderByDescricaoAsc(usuarioId, pageable);
        // A lista de contas mantém os cartões de transação da Etapa I.
        pagina.forEach(conta -> conta.getTransacoes().forEach(t -> {t.getCategoria().getNome(); t.getComentario();}));
        return pagina;
    }
    public List<Conta> listarParaFormulario(Long usuarioId, boolean admin) {
        return admin ? contas.findAllByOrderByDescricaoAsc() : contas.findAllByCorrentistaIdOrderByDescricaoAsc(usuarioId);
    }
    public Conta buscar(Long id) {
        return contas.findById(id).orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));
    }
    public Conta buscarAcessivel(Long id, Long usuarioId, boolean admin) {
        if (admin) return buscar(id);
        return contas.findByIdAndCorrentistaId(id, usuarioId)
            .orElseThrow(() -> new AccessDeniedException("Você não tem acesso a esta conta"));
    }
    @Transactional
    public Conta criar(Conta conta, Long correntistaId, Long usuarioId, boolean admin) {
        Long donoId = admin ? correntistaId : usuarioId;
        if (donoId == null) throw new IllegalArgumentException("Selecione o proprietário");
        Correntista dono = correntistas.findById(donoId)
            .orElseThrow(() -> new IllegalArgumentException("Correntista não encontrado"));
        if (dono.isBloqueado()) throw new IllegalArgumentException("O correntista selecionado está bloqueado");
        conta.setId(null);
        conta.setCorrentista(dono);
        if (conta.getTipo() == TipoConta.CORRENTE) conta.setDiaFechamento(null);
        return contas.save(conta);
    }
    @Transactional
    public Conta atualizarAdministrativamente(Conta dados, Long correntistaId) {
        Conta atual = buscar(dados.getId());
        Correntista dono = correntistas.findById(correntistaId)
            .orElseThrow(() -> new IllegalArgumentException("Correntista não encontrado"));
        atual.setNumero(dados.getNumero());
        atual.setDescricao(dados.getDescricao());
        atual.setTipo(dados.getTipo());
        atual.setDiaFechamento(dados.getTipo() == TipoConta.CORRENTE ? null : dados.getDiaFechamento());
        atual.setCorrentista(dono);
        return contas.save(atual);
    }
    @Transactional
    public void excluirAdministrativamente(Long id) { contas.delete(buscar(id)); }
}
