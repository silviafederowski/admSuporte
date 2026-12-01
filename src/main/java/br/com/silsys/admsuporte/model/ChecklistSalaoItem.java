package br.com.silsys.admsuporte.model;

import java.io.Serializable;

/** Linha do checklist do salao de festas (tabela checklist_salao_itens): situacao antes e depois. */
public class ChecklistSalaoItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private int itemId;
    /** Preenchido via join com checklist_itens na leitura. */
    private String descricao;
    private boolean antes;
    private String antesObs;
    private boolean depois;
    private String depoisObs;

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isAntes() {
        return antes;
    }

    public void setAntes(boolean antes) {
        this.antes = antes;
    }

    public String getAntesObs() {
        return antesObs;
    }

    public void setAntesObs(String antesObs) {
        this.antesObs = antesObs;
    }

    public boolean isDepois() {
        return depois;
    }

    public void setDepois(boolean depois) {
        this.depois = depois;
    }

    /** Item do Antes preenchido: OK ou observacao (nunca os dois). */
    public boolean isAntesPreenchido() {
        return antes || (antesObs != null && !antesObs.trim().isEmpty());
    }

    /** Item do Depois preenchido: OK ou observacao (nunca os dois). */
    public boolean isDepoisPreenchido() {
        return depois || (depoisObs != null && !depoisObs.trim().isEmpty());
    }

    public String getDepoisObs() {
        return depoisObs;
    }

    public void setDepoisObs(String depoisObs) {
        this.depoisObs = depoisObs;
    }
}
