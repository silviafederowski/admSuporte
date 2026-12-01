package br.com.silsys.admsuporte.dao;

import br.com.silsys.admsuporte.model.ChecklistItem;
import br.com.silsys.admsuporte.model.ChecklistSalao;
import br.com.silsys.admsuporte.model.ChecklistSalaoItem;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Checklist do salao de festas (tabelas checklist_salao e checklist_salao_itens). */
public class ChecklistSalaoDao {

    /**
     * Pode usar a tela: nivel 0 (administracao) ou usuario cujo tipo esta em algum item de
     * checklist ativo da tela "salão de festas".
     */
    public boolean podeAcessar(int nivel, int userTypeId) throws SQLException {
        if (nivel == 0) {
            return true;
        }
        try (Connection conn = ConnectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT 1 FROM checklist_itens WHERE ativo = 'S' AND tela = ? AND user_type_id = ? LIMIT 1")) {
            stmt.setString(1, ChecklistItem.TELA_SALAO);
            stmt.setInt(2, userTypeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Itens ativos da tela "salão de festas", para um checklist novo. */
    public List<ChecklistSalaoItem> listItensParaNovo() throws SQLException {
        List<ChecklistSalaoItem> result = new ArrayList<>();
        try (Connection conn = ConnectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT id, descricao FROM checklist_itens WHERE ativo = 'S' AND tela = ? ORDER BY descricao")) {
            stmt.setString(1, ChecklistItem.TELA_SALAO);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChecklistSalaoItem item = new ChecklistSalaoItem();
                    item.setItemId(rs.getInt("id"));
                    item.setDescricao(rs.getString("descricao"));
                    result.add(item);
                }
            }
        }
        return result;
    }

    /** Lista dos checklists, mais recentes primeiro, com as contagens de itens ok antes/depois. */
    public List<ChecklistSalao> listAll() throws SQLException {
        List<ChecklistSalao> result = new ArrayList<>();
        try (Connection conn = ConnectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT c.*, u.codigo AS unidade_codigo, " +
                     "  (SELECT COUNT(*) FROM checklist_salao_itens s WHERE s.checklist_id = c.id) AS total_itens, " +
                     "  (SELECT COUNT(*) FROM checklist_salao_itens s WHERE s.checklist_id = c.id AND (s.antes = 'S' OR s.antes_obs IS NOT NULL)) AS itens_antes, " +
                     "  (SELECT COUNT(*) FROM checklist_salao_itens s WHERE s.checklist_id = c.id AND (s.depois = 'S' OR s.depois_obs IS NOT NULL)) AS itens_depois " +
                     "FROM checklist_salao c LEFT JOIN unidades u ON u.chave = c.unidade_chave " +
                     "ORDER BY c.data DESC, c.id DESC");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ChecklistSalao c = mapCabecalho(rs);
                c.setTotalItens(rs.getInt("total_itens"));
                c.setItensAntes(rs.getInt("itens_antes"));
                c.setItensDepois(rs.getInt("itens_depois"));
                result.add(c);
            }
        }
        return result;
    }

    /** Cabecalho e itens do checklist, ou null se nao existir. */
    public ChecklistSalao findById(int id) throws SQLException {
        try (Connection conn = ConnectionProvider.getConnection()) {
            ChecklistSalao c;
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT c.*, u.codigo AS unidade_codigo FROM checklist_salao c " +
                    "LEFT JOIN unidades u ON u.chave = c.unidade_chave WHERE c.id = ?")) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    c = mapCabecalho(rs);
                }
            }
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT s.*, i.descricao FROM checklist_salao_itens s " +
                    "JOIN checklist_itens i ON i.id = s.item_id WHERE s.checklist_id = ? ORDER BY i.descricao")) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        ChecklistSalaoItem item = new ChecklistSalaoItem();
                        item.setItemId(rs.getInt("item_id"));
                        item.setDescricao(rs.getString("descricao"));
                        item.setAntes("S".equals(rs.getString("antes")));
                        item.setAntesObs(rs.getString("antes_obs"));
                        item.setDepois("S".equals(rs.getString("depois")));
                        item.setDepoisObs(rs.getString("depois_obs"));
                        c.getItens().add(item);
                    }
                }
            }
            return c;
        }
    }

    /** Grava cabecalho e itens (inclusao se id = 0) numa transacao; devolve o id. */
    public int salvar(ChecklistSalao c, LocalDateTime agora) throws SQLException {
        try (Connection conn = ConnectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (c.getId() == 0) {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO checklist_salao (usuario, criado_em, data, hora, condomino, unidade_chave, " +
                            "data_depois, hora_depois, usuario_depois, condomino_depois, antes_encerrado, depois_encerrado) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        stmt.setString(1, c.getUsuario());
                        stmt.setTimestamp(2, Timestamp.valueOf(agora));
                        bindCabecalho(stmt, 3, c);
                        stmt.executeUpdate();
                        try (ResultSet keys = stmt.getGeneratedKeys()) {
                            keys.next();
                            c.setId(keys.getInt(1));
                        }
                    }
                } else {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE checklist_salao SET alterado_em = ?, data = ?, hora = ?, condomino = ?, unidade_chave = ?, " +
                            "data_depois = ?, hora_depois = ?, usuario_depois = ?, condomino_depois = ?, " +
                            "antes_encerrado = ?, depois_encerrado = ? WHERE id = ?")) {
                        stmt.setTimestamp(1, Timestamp.valueOf(agora));
                        bindCabecalho(stmt, 2, c);
                        stmt.setInt(12, c.getId());
                        stmt.executeUpdate();
                    }
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "DELETE FROM checklist_salao_itens WHERE checklist_id = ?")) {
                        stmt.setInt(1, c.getId());
                        stmt.executeUpdate();
                    }
                }
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO checklist_salao_itens (checklist_id, item_id, antes, antes_obs, depois, depois_obs) " +
                        "VALUES (?, ?, ?, ?, ?, ?)")) {
                    for (ChecklistSalaoItem item : c.getItens()) {
                        stmt.setInt(1, c.getId());
                        stmt.setInt(2, item.getItemId());
                        stmt.setString(3, item.isAntes() ? "S" : "N");
                        stmt.setString(4, item.getAntesObs());
                        stmt.setString(5, item.isDepois() ? "S" : "N");
                        stmt.setString(6, item.getDepoisObs());
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }
                conn.commit();
                return c.getId();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Marca o Antes (ou o Depois) como encerrado: PDF gerado pelo icone do bloco. */
    public void marcarEncerrado(int id, boolean antes) throws SQLException {
        try (Connection conn = ConnectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE checklist_salao SET "
                     + (antes ? "antes_encerrado" : "depois_encerrado") + " = 'S' WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /** Exclui o checklist (os itens saem junto, ON DELETE CASCADE). */
    public void delete(int id) throws SQLException {
        try (Connection conn = ConnectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM checklist_salao WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /** data, hora, condomino, unidade, data/hora/usuario/condomino do Depois e os dois "encerrado", a partir de i. */
    private static void bindCabecalho(PreparedStatement stmt, int i, ChecklistSalao c) throws SQLException {
        stmt.setDate(i, Date.valueOf(c.getData()));
        stmt.setTime(i + 1, c.getHora() == null ? null : Time.valueOf(c.getHora()));
        stmt.setString(i + 2, c.getCondomino());
        stmt.setInt(i + 3, c.getUnidadeChave());
        stmt.setDate(i + 4, c.getDataDepois() == null ? null : Date.valueOf(c.getDataDepois()));
        stmt.setTime(i + 5, c.getHoraDepois() == null ? null : Time.valueOf(c.getHoraDepois()));
        stmt.setString(i + 6, c.getUsuarioDepois());
        stmt.setString(i + 7, c.getCondominoDepois());
        stmt.setString(i + 8, c.isAntesEncerrado() ? "S" : "N");
        stmt.setString(i + 9, c.isDepoisEncerrado() ? "S" : "N");
    }

    private ChecklistSalao mapCabecalho(ResultSet rs) throws SQLException {
        ChecklistSalao c = new ChecklistSalao();
        c.setId(rs.getInt("id"));
        c.setData(rs.getDate("data").toLocalDate());
        c.setCondomino(rs.getString("condomino"));
        c.setUnidadeChave(rs.getInt("unidade_chave"));
        c.setUnidadeCodigo(rs.getString("unidade_codigo"));
        c.setUsuario(rs.getString("usuario"));
        Date dataDepois = rs.getDate("data_depois");
        c.setDataDepois(dataDepois == null ? null : dataDepois.toLocalDate());
        c.setUsuarioDepois(rs.getString("usuario_depois"));
        c.setCondominoDepois(rs.getString("condomino_depois"));
        Time hora = rs.getTime("hora");
        c.setHora(hora == null ? null : hora.toLocalTime());
        Time horaDepois = rs.getTime("hora_depois");
        c.setHoraDepois(horaDepois == null ? null : horaDepois.toLocalTime());
        c.setAntesEncerrado("S".equals(rs.getString("antes_encerrado")));
        c.setDepoisEncerrado("S".equals(rs.getString("depois_encerrado")));
        return c;
    }
}
