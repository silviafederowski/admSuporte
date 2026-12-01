package br.com.silsys.admsuporte.model;

import java.io.Serializable;

/** Item de checklist (tabela checklist_itens): o que verificar e qual tipo de usuario faz a verificacao. */
public class ChecklistItem implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String TELA_PORTARIA = "portaria";
    public static final String TELA_SALAO = "salão de festas";

    private int id;
    private int userTypeId;
    /** Tela a que o item pertence (texto livre; o checklist da portaria usa "portaria"). */
    private String tela = TELA_PORTARIA;
    private String descricao;
    /** So os itens ativos entram nos checklists novos. */
    private boolean ativo = true;

    /** Preenchido via join com user_types na leitura. */
    private String userTypeName;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserTypeId() {
        return userTypeId;
    }

    public void setUserTypeId(int userTypeId) {
        this.userTypeId = userTypeId;
    }

    public String getTela() {
        return tela;
    }

    public void setTela(String tela) {
        this.tela = tela;
    }

    public String getUserTypeName() {
        return userTypeName;
    }

    public void setUserTypeName(String userTypeName) {
        this.userTypeName = userTypeName;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
