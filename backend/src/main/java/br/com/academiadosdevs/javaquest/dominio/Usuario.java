package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Usuário do MVP (id 1). Tabela javaquest.usuario.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", length = 80, nullable = false)
    private String nome;

    @Column(name = "xp_total", nullable = false)
    private int xpTotal;

    @Column(name = "streak_atual", nullable = false)
    private int streakAtual;

    @Column(name = "maior_streak", nullable = false)
    private int maiorStreak;

    @Column(name = "ultimo_dia_estudo")
    private LocalDate ultimoDiaEstudo;

    @Column(name = "meta_diaria", nullable = false)
    private int metaDiaria;

    protected Usuario() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getXpTotal() {
        return xpTotal;
    }

    public void setXpTotal(int xpTotal) {
        this.xpTotal = xpTotal;
    }

    public int getStreakAtual() {
        return streakAtual;
    }

    public void setStreakAtual(int streakAtual) {
        this.streakAtual = streakAtual;
    }

    public int getMaiorStreak() {
        return maiorStreak;
    }

    public void setMaiorStreak(int maiorStreak) {
        this.maiorStreak = maiorStreak;
    }

    public LocalDate getUltimoDiaEstudo() {
        return ultimoDiaEstudo;
    }

    public void setUltimoDiaEstudo(LocalDate ultimoDiaEstudo) {
        this.ultimoDiaEstudo = ultimoDiaEstudo;
    }

    public int getMetaDiaria() {
        return metaDiaria;
    }

    public void setMetaDiaria(int metaDiaria) {
        this.metaDiaria = metaDiaria;
    }
}
