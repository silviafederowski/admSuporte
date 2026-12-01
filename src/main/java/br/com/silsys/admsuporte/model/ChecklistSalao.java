package br.com.silsys.admsuporte.model;

import br.com.silsys.admsuporte.util.DateFormatUtil;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Checklist do salao de festas (tabela checklist_salao): cabecalho com data, condomino, unidade e
 * usuario que fez; os itens (checklist_salao_itens) tem situacao antes e depois do uso do salao.
 */
public class ChecklistSalao implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private LocalDate data;
    private LocalTime hora;
    private String condomino;
    private int unidadeChave;
    /** Preenchido via join com unidades na leitura. */
    private String unidadeCodigo;
    private String usuario;
    /** Encerrado = PDF gerado pelo icone do bloco; ate la, "em andamento". */
    private boolean antesEncerrado;
    private boolean depoisEncerrado;
    /** Data e usuario do "Depois" (null enquanto o Depois nao foi preenchido). */
    private LocalDate dataDepois;
    private LocalTime horaDepois;
    private String usuarioDepois;
    /** Condomino no Depois (pode ser outro); null = o mesmo do Antes. */
    private String condominoDepois;
    private List<ChecklistSalaoItem> itens = new ArrayList<>();

    /** Resumo da lista (contagens feitas no SELECT). */
    private int totalItens;
    private int itensAntes;
    private int itensDepois;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getDataFormatada() {
        return DateFormatUtil.formatar(data);
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public String getHoraFormatada() {
        return DateFormatUtil.formatarHora(hora);
    }

    public LocalTime getHoraDepois() {
        return horaDepois;
    }

    public void setHoraDepois(LocalTime horaDepois) {
        this.horaDepois = horaDepois;
    }

    public String getHoraDepoisFormatada() {
        return DateFormatUtil.formatarHora(horaDepois);
    }

    public boolean isAntesEncerrado() {
        return antesEncerrado;
    }

    public void setAntesEncerrado(boolean antesEncerrado) {
        this.antesEncerrado = antesEncerrado;
    }

    public boolean isDepoisEncerrado() {
        return depoisEncerrado;
    }

    public void setDepoisEncerrado(boolean depoisEncerrado) {
        this.depoisEncerrado = depoisEncerrado;
    }

    public String getCondomino() {
        return condomino;
    }

    public void setCondomino(String condomino) {
        this.condomino = condomino;
    }

    public int getUnidadeChave() {
        return unidadeChave;
    }

    public void setUnidadeChave(int unidadeChave) {
        this.unidadeChave = unidadeChave;
    }

    public String getUnidadeCodigo() {
        return unidadeCodigo;
    }

    public void setUnidadeCodigo(String unidadeCodigo) {
        this.unidadeCodigo = unidadeCodigo;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public LocalDate getDataDepois() {
        return dataDepois;
    }

    public void setDataDepois(LocalDate dataDepois) {
        this.dataDepois = dataDepois;
    }

    public String getDataDepoisFormatada() {
        return DateFormatUtil.formatar(dataDepois);
    }

    public String getUsuarioDepois() {
        return usuarioDepois;
    }

    public void setUsuarioDepois(String usuarioDepois) {
        this.usuarioDepois = usuarioDepois;
    }

    public String getCondominoDepois() {
        return condominoDepois;
    }

    public void setCondominoDepois(String condominoDepois) {
        this.condominoDepois = condominoDepois;
    }

    /** Antes completo: todos os itens com OK ou observacao (exigido para encerrar). */
    public boolean isAntesCompleto() {
        for (ChecklistSalaoItem i : itens) {
            if (!i.isAntesPreenchido()) {
                return false;
            }
        }
        return !itens.isEmpty();
    }

    /** Depois completo: todos os itens com OK ou observacao (exigido para encerrar). */
    public boolean isDepoisCompleto() {
        for (ChecklistSalaoItem i : itens) {
            if (!i.isDepoisPreenchido()) {
                return false;
            }
        }
        return !itens.isEmpty();
    }

    public List<ChecklistSalaoItem> getItens() {
        return itens;
    }

    public void setItens(List<ChecklistSalaoItem> itens) {
        this.itens = itens;
    }

    public int getTotalItens() {
        return totalItens;
    }

    public void setTotalItens(int totalItens) {
        this.totalItens = totalItens;
    }

    public int getItensAntes() {
        return itensAntes;
    }

    public void setItensAntes(int itensAntes) {
        this.itensAntes = itensAntes;
    }

    public int getItensDepois() {
        return itensDepois;
    }

    public void setItensDepois(int itensDepois) {
        this.itensDepois = itensDepois;
    }
}
