package br.edu.ifpb.spendwise.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "correntistas")
public class Correntista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Informe o nome")
    @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres")
    private String nome;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Informe o login")
    @Size(max = 80, message = "O login pode ter no máximo 80 caracteres")
    private String login;

    @Column(nullable = false)
    @NotBlank(message = "Informe uma senha")
    @Size(min = 6, message = "A senha precisa ter pelo menos 6 caracteres")
    private String senha;

    private Boolean admin = false;

    private Boolean bloqueado = false;

    @OneToMany(mappedBy = "correntista", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Conta> contas = new ArrayList<>();

    public void adicionarConta(Conta conta) {
        contas.add(conta);
        conta.setCorrentista(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public boolean isAdmin() { return Boolean.TRUE.equals(admin); }
    public void setAdmin(boolean admin) { this.admin = admin; }
    public boolean isBloqueado() { return Boolean.TRUE.equals(bloqueado); }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }
    public List<Conta> getContas() { return contas; }
    public void setContas(List<Conta> contas) { this.contas = contas; }
}
