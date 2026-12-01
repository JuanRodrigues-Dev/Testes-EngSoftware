package br.edu.ifpb.tarefa;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String descricao;
    private boolean prioridade;

    @Enumerated(EnumType.STRING)
    private StatusTarefa status;

    public Tarefa() {
        this.prioridade = false;
        this.status = StatusTarefa.PENDENTE;
    }

    public Tarefa(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = false;
        this.status = StatusTarefa.PENDENTE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isPrioridade() {
        return prioridade;
    }

    public void setPrioridade(boolean prioridade) {
        this.prioridade = prioridade;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public void setStatus(StatusTarefa status) {
        this.status = status;
    }

    public void marcarComoPrioridade() {
        if (this.status == StatusTarefa.CANCELADA) {
            throw new OperacaoInvalidaException("Nao e possivel assinalar prioridade em tarefa cancelada");
        }
        if (this.status == StatusTarefa.FINALIZADA) {
            throw new OperacaoInvalidaException("Nao e possivel assinalar prioridade em tarefa finalizada");
        }
        this.prioridade = true;
    }

    public void cancelar() {
        if (this.status == StatusTarefa.FINALIZADA) {
            throw new OperacaoInvalidaException("Nao e possivel cancelar tarefa ja finalizada");
        }
        if (this.status == StatusTarefa.CANCELADA) {
            throw new OperacaoInvalidaException("Tarefa ja esta cancelada");
        }
        this.status = StatusTarefa.CANCELADA;
    }

    public void finalizar() {
        if (this.status == StatusTarefa.CANCELADA) {
            throw new OperacaoInvalidaException("Nao e possivel finalizar tarefa cancelada");
        }
        if (this.status == StatusTarefa.FINALIZADA) {
            throw new OperacaoInvalidaException("Tarefa ja esta finalizada");
        }
        this.status = StatusTarefa.FINALIZADA;
    }
}
