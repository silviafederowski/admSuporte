package br.com.silsys.admsuporte.dao;

import br.com.silsys.admsuporte.model.UserType;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cria as tabelas (se nao existirem) e carrega o logotipo padrao no banco MySQL "condo",
 * equivalente ao initDatabase()/syncLogo() de src/db/database.ts no app mobile.
 */
public final class SchemaInitializer {

    private static final String LOGO_SEED_RESOURCE = "/seed/logo-placeholder.jpg";
    private static final String LOGO_KEY = "logo";
    private static final String LOGO_MIME_TYPE = "image/jpeg";

    /** Chave do asset (app_assets) para a imagem de cada pavimento de garagem, por valor de vagas.pavimento. */
    private static final String[][] PAVIMENTO_IMAGE_SEEDS = {
        {"0", "/seed/pavimento-0.jpg"},
        {"-1", "/seed/pavimento-menos1.jpg"},
        {"-2", "/seed/pavimento-menos2.jpg"},
    };
    private static final String PAVIMENTO_KEY_PREFIX = "pavimento_";
    private static final String PAVIMENTO_MIME_TYPE = "image/jpeg";

    /**
     * Autorizacoes padrao das opcoes do menu (tela_codigo, tela_descricao, nivel, tipo_acesso),
     * replicando o comportamento que os filtros antigos (AdminOrZeladorFilter, EscritaRestritaFilter,
     * SemCondominoFilter) ja aplicavam. So e usada para semear a tabela na primeira vez (se ja tiver
     * qualquer linha, nao mexe mais - a tela de Autorizacoes passa a ser a fonte da verdade).
     */
    private static final String[][] AUTORIZACOES_MENU_PADRAO = {
        {"prestadores", "Cadastro de prestadores de serviço", "0", "edicao"},
        {"prestadores", "Cadastro de prestadores de serviço", "5", "edicao"},
        {"prestadores", "Cadastro de prestadores de serviço", "10", "consulta"},
        {"prestadores", "Cadastro de prestadores de serviço", "15", "consulta"},
        {"servicos", "Cadastro de serviços de manutenção", "0", "edicao"},
        {"servicos", "Cadastro de serviços de manutenção", "5", "edicao"},
        {"servicos", "Cadastro de serviços de manutenção", "10", "consulta"},
        {"servicos", "Cadastro de serviços de manutenção", "15", "consulta"},
        {"pendencias-servico", "Histórico de serviços", "0", "edicao"},
        {"pendencias-servico", "Histórico de serviços", "5", "edicao"},
        {"pendencias-servico", "Histórico de serviços", "10", "consulta"},
        {"pendencias-servico", "Histórico de serviços", "15", "consulta"},
        {"agenda", "Agenda", "0", "edicao"},
        {"agenda", "Agenda", "5", "edicao"},
        {"agenda", "Agenda", "10", "consulta"},
        {"agenda", "Agenda", "15", "consulta"},
        {"produtos", "Cadastro de produtos", "0", "edicao"},
        {"produtos", "Cadastro de produtos", "5", "edicao"},
        {"produtos", "Cadastro de produtos", "10", "consulta"},
        {"produtos", "Cadastro de produtos", "15", "consulta"},
        {"tipos-produtos", "Cadastro de tipos de produtos", "0", "edicao"},
        {"tipos-produtos", "Cadastro de tipos de produtos", "5", "edicao"},
        {"tipos-produtos", "Cadastro de tipos de produtos", "10", "consulta"},
        {"tipos-produtos", "Cadastro de tipos de produtos", "15", "consulta"},
        {"fornecedores", "Cadastro de fornecedores", "0", "edicao"},
        {"fornecedores", "Cadastro de fornecedores", "5", "edicao"},
        {"fornecedores", "Cadastro de fornecedores", "10", "consulta"},
        {"fornecedores", "Cadastro de fornecedores", "15", "consulta"},
        {"usuarios", "Cadastro de usuários", "0", "edicao"},
        {"usuarios", "Cadastro de usuários", "5", "edicao"},
        {"usuarios", "Cadastro de usuários", "10", "consulta"},
        {"vagas", "Consulta de vagas de garagem", "0", "consulta"},
        {"vagas", "Consulta de vagas de garagem", "5", "consulta"},
        {"vagas", "Consulta de vagas de garagem", "10", "consulta"},
        {"vagas", "Consulta de vagas de garagem", "15", "consulta"},
        {"sorteio-vagas", "Sorteio de vagas", "0", "edicao"},
        {"sorteio-vagas", "Sorteio de vagas", "5", "consulta"},
        {"sorteio-vagas", "Sorteio de vagas", "10", "consulta"},
        {"sorteio-vagas", "Sorteio de vagas", "15", "consulta"},
        {"unidades", "Cadastro de unidades", "0", "edicao"},
        {"unidades", "Cadastro de unidades", "5", "consulta"},
        {"unidades", "Cadastro de unidades", "10", "consulta"},
        {"unidades", "Cadastro de unidades", "15", "consulta"},
        {"veiculos", "Cadastro de veículos por unidade", "0", "edicao"},
        {"veiculos", "Cadastro de veículos por unidade", "5", "edicao"},
        {"veiculos", "Cadastro de veículos por unidade", "10", "edicao"},
        {"veiculos", "Cadastro de veículos por unidade", "15", "edicao"},
        {"documentos", "Documentos (Google Drive)", "0", "consulta"},
        {"documentos", "Documentos (Google Drive)", "5", "consulta"},
        {"documentos", "Documentos (Google Drive)", "10", "consulta"},
        {"documentos", "Documentos (Google Drive)", "15", "consulta"},
        {"operacoes", "Log de operações", "0", "consulta"},
        {"operacoes", "Log de operações", "5", "consulta"},
        {"google-form", "Formulário Google", "0", "edicao"},
        {"google-form", "Formulário Google", "5", "edicao"},
        {"documento-condominio", "Dados do condomínio", "0", "edicao"},
        {"documento-condominio", "Dados do condomínio", "5", "edicao"},
        {"documento-condominio", "Dados do condomínio", "10", "consulta"},
        {"documento-condominio", "Dados do condomínio", "15", "consulta"},
        {"tipos-usuario", "Tipos de usuário", "0", "edicao"},
        {"tipos-usuario", "Tipos de usuário", "5", "edicao"},
        {"checklist-itens", "Cadastro de itens de checklist", "0", "edicao"},
        {"checklist-itens", "Cadastro de itens de checklist", "5", "edicao"},
        {"checklist-itens", "Cadastro de itens de checklist", "10", "consulta"},
        {"checklist-portaria", "Checklist portaria", "0", "edicao"},
        {"checklist-portaria", "Checklist portaria", "5", "edicao"},
        {"checklist-portaria", "Checklist portaria", "10", "edicao"},
        // "autorizacoes" e so informativa nesta lista: o acesso a propria tela de Autorizacoes
        // e sempre fixo no codigo (AutorizacaoMenuFormServlet/DeleteServlet), nunca controlado
        // por esta tabela - assim nao ha risco de alguem se trancar fora editando essa linha.
        {"autorizacoes", "Autorizações do menu (administrador e síndico)", "0", "edicao"},
    };

    /** E-mail que deve sempre ter o perfil "administrador", independente de como o usuário foi criado. */
    private static final String BUILTIN_ADMIN_EMAIL = "s070460@gmail.com";

    private static final String[] DEFAULT_USER_TYPES = {
        UserType.ADMINISTRADOR, UserType.ZELADOR, UserType.CONDOMINO, UserType.PORTEIRO
    };

    /** Nivel de acesso de cada tipo de usuario: <= 9 tem escrita liberada, > 9 e somente consulta. */
    private static final int[] DEFAULT_USER_TYPE_NIVEIS = {
        0, 5, 15, 10
    };

    private SchemaInitializer() {
    }

    /**
     * Codigo de tela -> descricao de todas as telas do app que podem ter autorizacao no menu
     * (mesma fonte usada para semear autorizacoes_menu num banco novo). Usado pelo formulario de
     * Autorizacoes para sugerir toda tela existente, mesmo uma que ainda nao tenha nenhuma linha
     * na tabela (banco ja em producao, tela nova adicionada depois do primeiro deploy).
     */
    public static Map<String, String> telasConhecidas() {
        Map<String, String> result = new LinkedHashMap<>();
        for (String[] linha : AUTORIZACOES_MENU_PADRAO) {
            result.putIfAbsent(linha[0], linha[1]);
        }
        return result;
    }

    public static void initialize() throws SQLException {
        try (Connection conn = ConnectionProvider.getConnection()) {
            createTables(conn);
            dropChecklistItensPeriodicidade(conn);
            seedUserTypes(conn);
            ensureUserTypeNivelColumn(conn);
            syncUserTypeNiveis(conn);
            ensureUserTypeColumn(conn);
            backfillUserTypes(conn);
            promoteBuiltinAdmin(conn);
            ensureUsersNameUnico(conn);
            ensureUsersTrocarSenhaColumn(conn);
            ajustarOperacoesLogParaBrasilia(conn);
            if (!columnExists(conn, "operacoes_log", "registro")) {
                // Referencia do registro alterado (ex.: "agenda:12"), para o historico de cada item.
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE operacoes_log ADD COLUMN registro VARCHAR(100) NULL");
                    stmt.executeUpdate("ALTER TABLE operacoes_log ADD INDEX idx_operacoes_log_registro (registro)");
                }
            }
            if (!columnExists(conn, "operacoes_log", "alteracao")) {
                // Nas edicoes, o que mudou (campo: antes -> depois); vazio em inclusoes e exclusoes.
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE operacoes_log ADD COLUMN alteracao TEXT NULL AFTER registro");
                }
            }
            ensureChecklistItensTipoUsuario(conn);
            ensureChecklistItensAtivoColumn(conn);
            ensureChecklistItensTelaColumn(conn);
            if (!columnExists(conn, "checklist_salao", "data_depois")) {
                // Data e usuario do "Depois" do checklist do salao de festas.
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE checklist_salao ADD COLUMN data_depois DATE NULL");
                    stmt.executeUpdate("ALTER TABLE checklist_salao ADD COLUMN usuario_depois VARCHAR(255) NULL");
                }
            }
            if (!columnExists(conn, "checklist_salao", "hora")) {
                // Hora do Antes e do Depois, e se cada um foi encerrado (PDF gerado pelo icone); senao, em andamento.
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE checklist_salao ADD COLUMN hora TIME NULL AFTER data");
                    stmt.executeUpdate("ALTER TABLE checklist_salao ADD COLUMN hora_depois TIME NULL");
                    stmt.executeUpdate("ALTER TABLE checklist_salao ADD COLUMN antes_encerrado CHAR(1) NOT NULL DEFAULT 'N'");
                    stmt.executeUpdate("ALTER TABLE checklist_salao ADD COLUMN depois_encerrado CHAR(1) NOT NULL DEFAULT 'N'");
                }
            }
            // Checklists do salao gravados antes de existir a hora: usa a hora em que foram criados (Antes)
            // e a da ultima alteracao (Depois), para a hora sair na tela e nos PDFs.
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("UPDATE checklist_salao SET hora = TIME(criado_em) WHERE hora IS NULL");
                stmt.executeUpdate("UPDATE checklist_salao SET hora_depois = TIME(COALESCE(alterado_em, criado_em)) "
                        + "WHERE hora_depois IS NULL AND data_depois IS NOT NULL");
            }
            if (!columnExists(conn, "checklist_salao", "condomino_depois")) {
                // Condomino no Depois (pode ser outro que o do Antes).
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE checklist_salao ADD COLUMN condomino_depois VARCHAR(255) NULL");
                }
            }
            // Validacao do checklist por um colega do mesmo tipo de usuario (ou por quem ve todos):
            // quem/quando/observacao geral no cabecalho (colunas verificado_*), mais o status.
            if (!columnExists(conn, "checklist_cabecalho", "verificado_por")) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE checklist_cabecalho ADD COLUMN verificado_por VARCHAR(255) NULL");
                    stmt.executeUpdate("ALTER TABLE checklist_cabecalho ADD COLUMN verificado_em DATETIME NULL");
                    stmt.executeUpdate("ALTER TABLE checklist_cabecalho ADD COLUMN verificacao_obs VARCHAR(1000) NULL");
                }
            }
            if (!columnExists(conn, "checklist_cabecalho", "status")) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate(
                        "ALTER TABLE checklist_cabecalho ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'em_andamento'");
                    // Ja validados pela versao anterior (so verificado_em preenchido) ficam como validada.
                    stmt.executeUpdate("UPDATE checklist_cabecalho SET status = 'validada' WHERE verificado_em IS NOT NULL");
                    stmt.executeUpdate(
                        "ALTER TABLE checklist_cabecalho ADD CONSTRAINT chk_checklist_cabecalho_status " +
                        "CHECK (status IN " + STATUS_CHECKLIST + ")");
                }
            }
            ensureChecklistValidacaoEncomendas(conn);
            // Validacao item a item: confirmado (S/N) ou a observacao de quem validou.
            if (!columnExists(conn, "checklist_portaria", "validado")) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE checklist_portaria ADD COLUMN validado CHAR(1) NULL");
                    stmt.executeUpdate("ALTER TABLE checklist_portaria ADD COLUMN validacao_obs VARCHAR(1000) NULL");
                }
            }
            if (!columnExists(conn, "checklist_portaria", "observacao")) {
                // Observacao livre por item do checklist.
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE checklist_portaria ADD COLUMN observacao VARCHAR(1000) NULL AFTER checado");
                }
            }
            ensureServicoUltimoPrestadorColumn(conn);
            ensureServicoValorPagoColumn(conn);
            dropServicoProximaExecucaoColumns(conn);
            ensureAppAssetsDataColumn(conn);
            ensureAppAssetsKeyUnique(conn);
            ensurePrestadorFornecedorContatoColumns(conn);
            ensurePeriodicidadePorDemanda(conn, "servicos");
            ensureProdutosTipoColumn(conn);
            migrarFornecedorProdutosParaTipo(conn);
            limparTiposProdutoEspelho(conn);
            ensureProdutosRestructure(conn);
            ensureProdutosCamposDecimais(conn);
            ensureProdutosEstoqueMinimoAtualInteiros(conn);
            ensureUserAtivoColumn(conn);
            ensureUnidadeCandidataIdosoColumn(conn);
            seedVagasGaragemChaveMaiorQue8(conn);
            ensureClassificacaoNaoAvaliado(conn, "prestadores");
            ensureClassificacaoNaoAvaliado(conn, "fornecedores");
            ensureVagasColumnsRemoved(conn);
            ensureVagaObservacaoAmpliada(conn);
            ensureHistvagasVagasChaveColumn(conn);
            ensureServicoTipoColumn(conn);
            ensurePrestadorTipoColumn(conn);
            ensureModelosMarcaColumn(conn);
            seedModeloFordKa(conn);
            seedModeloHarleyDavidsonFXBB(conn);
            ensureVeiculosCorObrigatoria(conn);
            ensureServicoObservacaoColumn(conn);
            ensureEmailAceitaVarios(conn, "prestadores");
            ensureEmailAceitaVarios(conn, "fornecedores");
            ensureAgendaDataHoraOpcionais(conn);
            ensureAgendaServicoPrestadorColumns(conn);
            ensureAgendaStatusColumns(conn);
            migrarHistoricoServicosParaAgenda(conn);
            preencherPontoFocalVazioAgenda(conn);
            seedLogo(conn);
            seedNomeCondominio(conn);
            seedPavimentoImagens(conn);
            seedAutorizacoesMenu(conn);
            seedAutorizacoesTelaNova(conn, "checklist-itens");
            seedAutorizacoesTelaNova(conn, "checklist-portaria");
            vincularLogsAntigosAosRegistros(conn);
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS user_types (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  name VARCHAR(50) NOT NULL," +
                "  nivel INT NOT NULL DEFAULT 0," +
                "  UNIQUE KEY uq_user_types_name (name)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  name VARCHAR(255) NOT NULL," +
                "  email VARCHAR(255) NOT NULL," +
                "  phone VARCHAR(30) NOT NULL," +
                "  password_hash VARCHAR(255) NOT NULL," +
                "  password_salt VARCHAR(64) NOT NULL," +
                "  ativo CHAR(1) NOT NULL DEFAULT 'S'," +
                "  created_at DATETIME NOT NULL," +
                "  UNIQUE KEY uq_users_email (email)," +
                "  UNIQUE KEY uq_users_phone (phone)," +
                "  CONSTRAINT chk_users_ativo CHECK (ativo IN ('S', 'N'))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS password_resets (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  user_id INT NOT NULL," +
                "  code VARCHAR(6) NOT NULL," +
                "  method VARCHAR(10) NOT NULL," +
                "  destination VARCHAR(255) NOT NULL," +
                "  expires_at DATETIME NOT NULL," +
                "  used TINYINT(1) NOT NULL DEFAULT 0," +
                "  created_at DATETIME NOT NULL," +
                "  CONSTRAINT fk_password_resets_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS app_assets (" +
                "  asset_key VARCHAR(50) PRIMARY KEY," +
                "  mime_type VARCHAR(100) NOT NULL," +
                "  data LONGBLOB NOT NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS servicos (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  descricao VARCHAR(255) NOT NULL," +
                "  periodicidade INT NULL," +
                "  unidade_periodicidade VARCHAR(15) NOT NULL," +
                "  ultima_execucao DATE NULL," +
                "  ultimo_prestador_id INT NULL," +
                "  valor_pago_ultima_execucao DECIMAL(10,2) NULL," +
                "  tipo VARCHAR(15) NOT NULL DEFAULT 'contratado'," +
                "  observacao LONGTEXT NULL," +
                "  CONSTRAINT chk_servicos_unidade_periodicidade_v2 " +
                "    CHECK (unidade_periodicidade IN ('dia', 'mes', 'ano', 'por_demanda'))," +
                "  CONSTRAINT chk_servicos_tipo " +
                "    CHECK (tipo IN ('contratado', 'solicitar'))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS prestadores (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  nome_razao_social VARCHAR(255) NOT NULL," +
                "  email TEXT NULL," +
                "  contato1_nome VARCHAR(255) NULL," +
                "  contato1_cargo VARCHAR(100) NULL," +
                "  contato1_telefone VARCHAR(30) NULL," +
                "  contato2_nome VARCHAR(255) NULL," +
                "  contato2_cargo VARCHAR(100) NULL," +
                "  contato2_telefone VARCHAR(30) NULL," +
                "  contato3_nome VARCHAR(255) NULL," +
                "  contato3_cargo VARCHAR(100) NULL," +
                "  contato3_telefone VARCHAR(30) NULL," +
                "  classificacao VARCHAR(15) NOT NULL," +
                "  tipo VARCHAR(15) NOT NULL DEFAULT 'contratado'," +
                "  observacao LONGTEXT NULL," +
                "  CONSTRAINT chk_prestadores_classificacao_v2 " +
                "    CHECK (classificacao IN ('nao_avaliado', 'muito_bom', 'bom', 'medio', 'ruim', 'muito_ruim'))," +
                "  CONSTRAINT chk_prestadores_tipo " +
                "    CHECK (tipo IN ('contratado', 'solicitar'))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS prestador_servicos (" +
                "  prestador_id INT NOT NULL," +
                "  servico_id INT NOT NULL," +
                "  PRIMARY KEY (prestador_id, servico_id)," +
                "  CONSTRAINT fk_prestador_servicos_prestador FOREIGN KEY (prestador_id) " +
                "    REFERENCES prestadores(id) ON DELETE CASCADE," +
                "  CONSTRAINT fk_prestador_servicos_servico FOREIGN KEY (servico_id) " +
                "    REFERENCES servicos(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS agenda (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  data DATE NULL," +
                "  hora TIME NULL," +
                "  ponto_focal VARCHAR(255) NOT NULL," +
                "  assunto VARCHAR(255) NOT NULL," +
                "  observacao LONGTEXT NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS operacoes_log (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  usuario VARCHAR(255) NOT NULL," +
                "  tela VARCHAR(100) NOT NULL," +
                "  operacao VARCHAR(255) NOT NULL," +
                "  data_hora DATETIME NOT NULL COMMENT 'horario de Brasilia'," +
                "  registro VARCHAR(100) NULL," +
                "  alteracao TEXT NULL COMMENT 'edicoes: campo antes -> depois'," +
                "  INDEX idx_operacoes_log_data_hora (data_hora)," +
                "  INDEX idx_operacoes_log_registro (registro)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fornecedores (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  nome_razao_social VARCHAR(255) NOT NULL," +
                "  email TEXT NULL," +
                "  contato1_nome VARCHAR(255) NULL," +
                "  contato1_cargo VARCHAR(100) NULL," +
                "  contato1_telefone VARCHAR(30) NULL," +
                "  contato2_nome VARCHAR(255) NULL," +
                "  contato2_cargo VARCHAR(100) NULL," +
                "  contato2_telefone VARCHAR(30) NULL," +
                "  contato3_nome VARCHAR(255) NULL," +
                "  contato3_cargo VARCHAR(100) NULL," +
                "  contato3_telefone VARCHAR(30) NULL," +
                "  classificacao VARCHAR(15) NOT NULL," +
                "  observacao LONGTEXT NULL," +
                "  CONSTRAINT chk_fornecedores_classificacao_v2 " +
                "    CHECK (classificacao IN ('nao_avaliado', 'muito_bom', 'bom', 'medio', 'ruim', 'muito_ruim'))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS produtos (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  descricao VARCHAR(255) NOT NULL," +
                "  unidade VARCHAR(20) NOT NULL DEFAULT 'unidades'," +
                "  conversao_unidades DECIMAL(10,2) NOT NULL DEFAULT 1.00," +
                "  estoque_ideal DECIMAL(10,2) NOT NULL DEFAULT 0.00," +
                "  estoque_minimo INT NOT NULL DEFAULT 0," +
                "  estoque_atual INT NOT NULL DEFAULT 0," +
                "  comprar DECIMAL(10,2) NOT NULL DEFAULT 0.00," +
                "  ultimo_fornecedor_id INT NULL," +
                "  valor_ultima_compra DECIMAL(10,2) NULL," +
                "  CONSTRAINT chk_produtos_unidade " +
                "    CHECK (unidade IN ('unidades', 'duzias', 'kgs', 'litros'))," +
                "  CONSTRAINT fk_produtos_ultimo_fornecedor FOREIGN KEY (ultimo_fornecedor_id) " +
                "    REFERENCES fornecedores(id) ON DELETE SET NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS produtos_tipo (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  descricao VARCHAR(255) NOT NULL," +
                "  UNIQUE KEY uq_produtos_tipo_descricao (descricao)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fornecedor_produtos (" +
                "  fornecedor_id INT NOT NULL," +
                "  produto_id INT NOT NULL," +
                "  PRIMARY KEY (fornecedor_id, produto_id)," +
                "  CONSTRAINT fk_fornecedor_produtos_fornecedor FOREIGN KEY (fornecedor_id) " +
                "    REFERENCES fornecedores(id) ON DELETE CASCADE," +
                "  CONSTRAINT fk_fornecedor_produtos_produto FOREIGN KEY (produto_id) " +
                "    REFERENCES produtos(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Substitui fornecedor_produtos (fornecedor <-> produto especifico): fornecedores
            // agora sao associados ao tipo de produto que fornecem, nao a um produto especifico.
            // A tabela antiga fornecedor_produtos fica intacta (nao mais usada), so para nao
            // perder o historico.
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fornecedor_produtos_tipo (" +
                "  fornecedor_id INT NOT NULL," +
                "  tipo_produto_id INT NOT NULL," +
                "  PRIMARY KEY (fornecedor_id, tipo_produto_id)," +
                "  CONSTRAINT fk_fornecedor_produtos_tipo_fornecedor FOREIGN KEY (fornecedor_id) " +
                "    REFERENCES fornecedores(id) ON DELETE CASCADE," +
                "  CONSTRAINT fk_fornecedor_produtos_tipo_tipo FOREIGN KEY (tipo_produto_id) " +
                "    REFERENCES produtos_tipo(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Chave nao e auto-incrementada de proposito: o valor vem de fora (sistema de origem).
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS vagas (" +
                "  chave INT(11) PRIMARY KEY," +
                "  codigo VARCHAR(15) NULL," +
                "  pavimento VARCHAR(15) NULL," +
                "  internaExterna VARCHAR(1) NULL," +
                "  independente VARCHAR(1) NULL," +
                "  quantasVagas INT(1) NULL," +
                "  especial VARCHAR(15) NULL," +
                "  observacao VARCHAR(15) NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Somente para uso interno: sem tela/consulta. Chave nao e auto-incrementada
            // (mesmo padrao de "vagas": o valor vem de fora).
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS unidades (" +
                "  chave INT(11) PRIMARY KEY," +
                "  codigo VARCHAR(15) NULL," +
                "  quantasVagas INT(2) NULL," +
                "  candidata_idoso CHAR(1) NOT NULL DEFAULT 'N'," +
                "  vagas_garagem TINYINT NOT NULL DEFAULT 1," +
                "  CONSTRAINT chk_unidades_candidata_idoso CHECK (candidata_idoso IN ('S', 'N'))," +
                "  CONSTRAINT chk_unidades_vagas_garagem CHECK (vagas_garagem IN (1, 2))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS histvagas (" +
                "  chave INT(11) PRIMARY KEY AUTO_INCREMENT," +
                "  unidadesChave INT(11) NULL," +
                "  vagasChave INT(11) NULL," +
                "  ano INT(4) NULL," +
                "  internaExterna VARCHAR(1) NULL," +
                "  observacao VARCHAR(20) NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS marcas (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  descricao VARCHAR(100) NOT NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS modelos (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  marca_id INT NOT NULL," +
                "  descricao VARCHAR(100) NOT NULL," +
                "  CONSTRAINT fk_modelos_marca FOREIGN KEY (marca_id) REFERENCES marcas(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS cores (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  descricao VARCHAR(100) NOT NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Varios veiculos por unidade: unidade_chave nao e unico. FK garante que a unidade
            // informada exista mesmo na tabela unidades.
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS veiculos (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  unidade_chave INT(11) NOT NULL," +
                "  cor_id INT NOT NULL," +
                "  marca_id INT NOT NULL," +
                "  modelo_id INT NOT NULL," +
                "  placas VARCHAR(20) NOT NULL," +
                "  CONSTRAINT fk_veiculos_unidade FOREIGN KEY (unidade_chave) REFERENCES unidades(chave)," +
                "  CONSTRAINT fk_veiculos_marca FOREIGN KEY (marca_id) REFERENCES marcas(id)," +
                "  CONSTRAINT fk_veiculos_modelo FOREIGN KEY (modelo_id) REFERENCES modelos(id)," +
                "  CONSTRAINT fk_veiculos_cor FOREIGN KEY (cor_id) REFERENCES cores(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Fonte unica de autorizacao das opcoes do menu: sem linha para (tela_codigo, nivel),
            // a opcao nem aparece no menu nem pode ser acessada diretamente pela URL.
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS autorizacoes_menu (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  tela_codigo VARCHAR(50) NOT NULL," +
                "  tela_descricao VARCHAR(255) NOT NULL," +
                "  nivel INT NOT NULL," +
                "  tipo_acesso VARCHAR(15) NOT NULL," +
                "  CONSTRAINT uq_autorizacoes_menu_tela_nivel UNIQUE (tela_codigo, nivel)," +
                "  CONSTRAINT chk_autorizacoes_menu_tipo_acesso CHECK (tipo_acesso IN ('consulta', 'edicao'))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Itens de checklist, cada um do tipo de usuario que deve fazer a verificacao.
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS checklist_itens (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  user_type_id INT NOT NULL," +
                "  descricao VARCHAR(255) NOT NULL," +
                "  tela VARCHAR(30) NOT NULL DEFAULT 'portaria'," +
                "  CONSTRAINT fk_checklist_itens_user_type FOREIGN KEY (user_type_id) REFERENCES user_types(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Checklist do salao de festas: cabecalho (data, condomino, unidade, quem fez) e, por item
            // de checklist da tela "salão de festas", a situacao antes e depois do uso (checado + observacao).
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS checklist_salao (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  data DATE NOT NULL," +
                "  hora TIME NULL," +
                "  condomino VARCHAR(255) NOT NULL," +
                "  unidade_chave INT(11) NOT NULL," +
                "  usuario VARCHAR(255) NOT NULL," +
                "  criado_em DATETIME NOT NULL," +
                "  alterado_em DATETIME NULL," +
                "  data_depois DATE NULL," +
                "  hora_depois TIME NULL," +
                "  antes_encerrado CHAR(1) NOT NULL DEFAULT 'N'," +
                "  depois_encerrado CHAR(1) NOT NULL DEFAULT 'N'," +
                "  usuario_depois VARCHAR(255) NULL," +
                "  condomino_depois VARCHAR(255) NULL," +
                "  CONSTRAINT fk_checklist_salao_unidade FOREIGN KEY (unidade_chave) REFERENCES unidades(chave)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS checklist_salao_itens (" +
                "  checklist_id INT NOT NULL," +
                "  item_id INT NOT NULL," +
                "  antes CHAR(1) NOT NULL DEFAULT 'N'," +
                "  antes_obs VARCHAR(1000) NULL," +
                "  depois CHAR(1) NOT NULL DEFAULT 'N'," +
                "  depois_obs VARCHAR(1000) NULL," +
                "  PRIMARY KEY (checklist_id, item_id)," +
                "  CONSTRAINT fk_checklist_salao_itens_checklist FOREIGN KEY (checklist_id) REFERENCES checklist_salao(id) ON DELETE CASCADE," +
                "  CONSTRAINT fk_checklist_salao_itens_item FOREIGN KEY (item_id) REFERENCES checklist_itens(id)," +
                "  CONSTRAINT chk_checklist_salao_itens_antes CHECK (antes IN ('S', 'N'))," +
                "  CONSTRAINT chk_checklist_salao_itens_depois CHECK (depois IN ('S', 'N'))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Dados do checklist como um todo (um por data+usuario, como o agrupamento de checklist_portaria):
            // quantas encomendas estao no aplicativo sem baixa no momento do checklist.
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS checklist_cabecalho (" +
                "  data DATE NOT NULL," +
                "  usuario VARCHAR(255) NOT NULL," +
                "  encomendas_sem_baixa INT NOT NULL," +
                "  verificado_por VARCHAR(255) NULL," +
                "  verificado_em DATETIME NULL," +
                "  verificacao_obs VARCHAR(1000) NULL," +
                "  status VARCHAR(20) NOT NULL DEFAULT 'em_andamento'," +
                "  PRIMARY KEY (data, usuario)," +
                "  CONSTRAINT chk_checklist_cabecalho_status CHECK (status IN " + STATUS_CHECKLIST + ")," +
                "  CONSTRAINT chk_checklist_cabecalho_encomendas CHECK (encomendas_sem_baixa >= 0)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Encomendas em estoque por unidade, contadas no checklist (data+usuario). So as
            // unidades com quantidade > 0 tem linha; a soma aparece ao lado das encomendas do app.
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS checklist_encomendas (" +
                "  data DATE NOT NULL," +
                "  usuario VARCHAR(255) NOT NULL," +
                "  unidade_chave INT(11) NOT NULL," +
                "  quantidade INT NOT NULL," +
                "  PRIMARY KEY (data, usuario, unidade_chave)," +
                "  CONSTRAINT fk_checklist_encomendas_unidade FOREIGN KEY (unidade_chave) REFERENCES unidades(chave) ON DELETE CASCADE," +
                "  CONSTRAINT chk_checklist_encomendas_quantidade CHECK (quantidade BETWEEN 1 AND 999)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Checklist (tabela com o nome antigo, de quando era so da portaria): um registro por
            // item; (data, usuario) agrupa um checklist feito.
            // alterado_em guarda quando o item foi checado/desmarcado depois de o checklist ser criado.
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS checklist_portaria (" +
                "  id INT PRIMARY KEY AUTO_INCREMENT," +
                "  data DATE NOT NULL," +
                "  hora TIME NOT NULL," +
                "  usuario VARCHAR(255) NOT NULL," +
                "  item_id INT NOT NULL," +
                "  checado CHAR(1) NOT NULL DEFAULT 'N'," +
                "  observacao VARCHAR(1000) NULL," +
                "  validado CHAR(1) NULL," +
                "  validacao_obs VARCHAR(1000) NULL," +
                "  alterado_em DATETIME NULL," +
                "  CONSTRAINT uq_checklist_portaria_data_usuario_item UNIQUE (data, usuario, item_id)," +
                "  CONSTRAINT fk_checklist_portaria_item FOREIGN KEY (item_id) REFERENCES checklist_itens(id)," +
                "  CONSTRAINT chk_checklist_portaria_checado CHECK (checado IN ('S', 'N'))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
    }

    private static void ensureServicoUltimoPrestadorColumn(Connection conn) throws SQLException {
        boolean columnExists;
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = 'servicos' AND column_name = 'ultimo_prestador_id'")) {
            try (ResultSet rs = check.executeQuery()) {
                columnExists = rs.next();
            }
        }

        if (!columnExists) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE servicos ADD COLUMN ultimo_prestador_id INT NULL AFTER ultima_execucao");
            }
        }

        boolean fkExists;
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.table_constraints " +
                "WHERE table_schema = DATABASE() AND table_name = 'servicos' AND constraint_name = 'fk_servicos_ultimo_prestador'")) {
            try (ResultSet rs = check.executeQuery()) {
                fkExists = rs.next();
            }
        }

        if (!fkExists) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE servicos ADD CONSTRAINT fk_servicos_ultimo_prestador " +
                    "FOREIGN KEY (ultimo_prestador_id) REFERENCES prestadores(id) ON DELETE SET NULL");
            }
        }
    }

    private static void ensureServicoValorPagoColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "servicos", "valor_pago_ultima_execucao")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE servicos ADD COLUMN valor_pago_ultima_execucao DECIMAL(10,2) NULL " +
                    "AFTER ultimo_prestador_id");
            }
        }
    }

    /** Data, prestador e valor orcado da proxima execucao deixaram de existir no cadastro de servicos. */
    private static void dropServicoProximaExecucaoColumns(Connection conn) throws SQLException {
        if (constraintExists(conn, "servicos", "fk_servicos_prestador_proxima_execucao")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE servicos DROP FOREIGN KEY fk_servicos_prestador_proxima_execucao");
            }
        }
        dropColumnIfExists(conn, "servicos", "data_agendada_proxima_execucao");
        dropColumnIfExists(conn, "servicos", "prestador_proxima_execucao_id");
        dropColumnIfExists(conn, "servicos", "valor_orcado_proxima_execucao");
    }

    /**
     * Migracao unica (roda so na primeira vez, quando produtos.produtos_tipo ainda nao existe):
     * cria produtos_tipo (id, descricao) a partir das descricoes ja usadas em produtos.descricao
     * (uma linha por descricao distinta), cria a coluna produtos.produtos_tipo (FK) e preenche
     * essa coluna casando pela descricao. Depois da primeira vez, novos produtos devem escolher
     * um tipo ja existente na tela (nao cria mais tipo novo automaticamente a cada start).
     */
    private static void ensureProdutosTipoColumn(Connection conn) throws SQLException {
        boolean colunaJaExiste = columnExists(conn, "produtos", "produtos_tipo");

        if (!colunaJaExiste) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "INSERT IGNORE INTO produtos_tipo (descricao) " +
                    "SELECT DISTINCT descricao FROM produtos WHERE descricao IS NOT NULL");
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE produtos ADD COLUMN produtos_tipo INT NULL AFTER descricao");
            }
        }

        if (!constraintExists(conn, "produtos", "fk_produtos_produtos_tipo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE produtos ADD CONSTRAINT fk_produtos_produtos_tipo " +
                    "FOREIGN KEY (produtos_tipo) REFERENCES produtos_tipo(id)");
            }
        }

        if (!colunaJaExiste) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "UPDATE produtos p JOIN produtos_tipo pt ON pt.descricao = p.descricao " +
                    "SET p.produtos_tipo = pt.id WHERE p.produtos_tipo IS NULL");
            }
        }
    }

    /**
     * Limpeza do efeito colateral do backfill antigo (que rodava a cada start, nao so uma vez):
     * remove de produtos_tipo os tipos "espelho", cuja descricao e identica a descricao de algum
     * produto (ou seja, tipos criados automaticamente para um unico produto, e nao uma categoria
     * real usada por mais de um produto). Antes de excluir, desvincula produtos.produtos_tipo dos
     * produtos que apontavam para o proprio tipo espelho. Idempotente: nao ha mais nada a fazer
     * depois da primeira limpeza.
     */
    private static void limparTiposProdutoEspelho(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "UPDATE produtos p JOIN produtos_tipo pt ON pt.id = p.produtos_tipo " +
                "SET p.produtos_tipo = NULL WHERE pt.descricao = p.descricao");
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "DELETE FROM produtos_tipo WHERE descricao IN (SELECT descricao FROM produtos)");
        }
    }

    /**
     * Preenche fornecedor_produtos_tipo a partir das associacoes antigas em fornecedor_produtos
     * (fornecedor <-> produto especifico), traduzindo cada produto para o seu tipo (produtos.
     * produtos_tipo). So preenche o que ainda faltar; nao apaga fornecedor_produtos.
     */
    private static void migrarFornecedorProdutosParaTipo(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "INSERT IGNORE INTO fornecedor_produtos_tipo (fornecedor_id, tipo_produto_id) " +
                "SELECT DISTINCT fp.fornecedor_id, p.produtos_tipo " +
                "FROM fornecedor_produtos fp " +
                "JOIN produtos p ON p.id = fp.produto_id " +
                "WHERE p.produtos_tipo IS NOT NULL");
        }
    }

    /**
     * Transforma produtos de "servico recorrente" em cadastro de estoque: remove periodicidade,
     * unidade_periodicidade, ultima_execucao, data_agendada_proxima_execucao,
     * fornecedor_proxima_execucao_id e valor_orcado_proxima_execucao; renomeia
     * valor_pago_ultima_execucao para valor_ultima_compra; adiciona unidade (medida), estoque_minimo
     * e estoque_atual. Idempotente.
     */
    private static void ensureProdutosRestructure(Connection conn) throws SQLException {
        if (constraintExists(conn, "produtos", "chk_produtos_unidade_periodicidade_v2")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE produtos DROP CONSTRAINT chk_produtos_unidade_periodicidade_v2");
            }
        }
        if (constraintExists(conn, "produtos", "chk_produtos_unidade_periodicidade")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE produtos DROP CONSTRAINT chk_produtos_unidade_periodicidade");
            }
        }
        if (constraintExists(conn, "produtos", "fk_produtos_fornecedor_proxima_execucao")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE produtos DROP FOREIGN KEY fk_produtos_fornecedor_proxima_execucao");
            }
        }
        dropColumnIfExists(conn, "produtos", "periodicidade");
        dropColumnIfExists(conn, "produtos", "unidade_periodicidade");
        dropColumnIfExists(conn, "produtos", "ultima_execucao");
        dropColumnIfExists(conn, "produtos", "data_agendada_proxima_execucao");
        dropColumnIfExists(conn, "produtos", "fornecedor_proxima_execucao_id");
        dropColumnIfExists(conn, "produtos", "valor_orcado_proxima_execucao");

        if (columnExists(conn, "produtos", "valor_pago_ultima_execucao")
                && !columnExists(conn, "produtos", "valor_ultima_compra")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE produtos CHANGE COLUMN valor_pago_ultima_execucao " +
                    "valor_ultima_compra DECIMAL(10,2) NULL");
            }
        }

        if (!columnExists(conn, "produtos", "unidade")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE produtos ADD COLUMN unidade VARCHAR(20) NOT NULL DEFAULT 'unidades' " +
                    "AFTER produtos_tipo");
            }
        }
        if (!constraintExists(conn, "produtos", "chk_produtos_unidade")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE produtos ADD CONSTRAINT chk_produtos_unidade " +
                    "CHECK (unidade IN ('unidades', 'duzias', 'kgs', 'litros'))");
            }
        }
        if (!columnExists(conn, "produtos", "estoque_ideal")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE produtos ADD COLUMN estoque_ideal INT NOT NULL DEFAULT 0 AFTER unidade");
            }
        }
        if (!columnExists(conn, "produtos", "estoque_minimo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE produtos ADD COLUMN estoque_minimo INT NOT NULL DEFAULT 0");
            }
        }
        if (!columnExists(conn, "produtos", "estoque_atual")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE produtos ADD COLUMN estoque_atual INT NOT NULL DEFAULT 0");
            }
        }
        if (!columnExists(conn, "produtos", "comprar")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE produtos ADD COLUMN comprar INT NOT NULL DEFAULT 0 AFTER estoque_atual");
            }
        }
    }

    /**
     * Adiciona produtos.conversao_unidades (fator de conversao da unidade de medida do produto
     * para unidades, ex.: duzia = 12; usado para calculos que precisem do total em unidades) e
     * amplia estoque_ideal/comprar de INT para DECIMAL(10,2), para permitir quantidades
     * fracionadas (ex.: 1,5 kg) nesses dois campos (digitados na unidade de medida do produto).
     * Estoque minimo/atual ficam de fora: sao digitados direto em unidades, sempre inteiros (ver
     * ensureProdutosEstoqueMinimoAtualInteiros). Idempotente.
     */
    private static void ensureProdutosCamposDecimais(Connection conn) throws SQLException {
        if (!columnExists(conn, "produtos", "conversao_unidades")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE produtos ADD COLUMN conversao_unidades DECIMAL(10,2) NOT NULL DEFAULT 1.00 " +
                    "AFTER unidade");
            }
        }
        for (String coluna : new String[] {"estoque_ideal", "comprar"}) {
            if (columnExists(conn, "produtos", coluna) && !columnIsDecimal(conn, "produtos", coluna)) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate(
                        "ALTER TABLE produtos MODIFY COLUMN " + coluna + " DECIMAL(10,2) NOT NULL DEFAULT 0.00");
                }
            }
        }
    }

    /**
     * Estoque minimo/atual voltam a ser inteiros (digitados direto em unidades, ver getComprar em
     * Produto.java): reverte de DECIMAL(10,2) para INT quando ja tiverem sido ampliados por uma
     * versao anterior. Idempotente.
     */
    private static void ensureProdutosEstoqueMinimoAtualInteiros(Connection conn) throws SQLException {
        for (String coluna : new String[] {"estoque_minimo", "estoque_atual"}) {
            if (columnExists(conn, "produtos", coluna) && columnIsDecimal(conn, "produtos", coluna)) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE produtos MODIFY COLUMN " + coluna + " INT NOT NULL DEFAULT 0");
                }
            }
        }
    }

    private static void dropColumnIfExists(Connection conn, String table, String column) throws SQLException {
        if (columnExists(conn, table, column)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " DROP COLUMN " + column);
            }
        }
    }

    /**
     * Substitui o campo unico "telefones" por email (no nivel do prestador/fornecedor) e um
     * telefone proprio para cada um dos 3 contatos. Tambem inclui "regular_ou_contratado" em
     * prestadores. Idempotente, aplicavel tanto a bancos novos quanto a bancos ja existentes.
     */
    private static void ensurePrestadorFornecedorContatoColumns(Connection conn) throws SQLException {
        migrarTelefoneParaContatos(conn, "prestadores");
        migrarTelefoneParaContatos(conn, "fornecedores");

        if (!columnExists(conn, "prestadores", "regular_ou_contratado")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE prestadores ADD COLUMN regular_ou_contratado VARCHAR(15) NOT NULL DEFAULT 'regular'");
            }
        }
        if (!constraintExists(conn, "prestadores", "chk_prestadores_regular_ou_contratado")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE prestadores ADD CONSTRAINT chk_prestadores_regular_ou_contratado " +
                    "CHECK (regular_ou_contratado IN ('regular', 'contratado'))");
            }
        }
    }

    private static void migrarTelefoneParaContatos(Connection conn, String table) throws SQLException {
        if (!columnExists(conn, table, "email")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN email TEXT NULL AFTER nome_razao_social");
            }
        }
        if (!columnExists(conn, table, "contato1_telefone")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN contato1_telefone VARCHAR(30) NULL AFTER contato1_cargo");
            }
        }
        if (!columnExists(conn, table, "contato2_telefone")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN contato2_telefone VARCHAR(30) NULL AFTER contato2_cargo");
            }
        }
        if (!columnExists(conn, table, "contato3_telefone")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN contato3_telefone VARCHAR(30) NULL AFTER contato3_cargo");
            }
        }
        if (columnExists(conn, table, "telefones")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " DROP COLUMN telefones");
            }
        }
    }

    /**
     * Adiciona a opcao "por demanda" a unidade_periodicidade (sem exigir quantidade) em
     * servicos/produtos: amplia a coluna, torna periodicidade opcional e atualiza o CHECK.
     * Usa um nome de constraint versionado (_v2) para ficar idempotente sem precisar
     * inspecionar o texto do CHECK antigo.
     */
    private static void ensurePeriodicidadePorDemanda(Connection conn, String table) throws SQLException {
        String newConstraint = "chk_" + table + "_unidade_periodicidade_v2";
        if (constraintExists(conn, table, newConstraint)) {
            return;
        }
        String oldConstraint = "chk_" + table + "_unidade_periodicidade";
        if (constraintExists(conn, table, oldConstraint)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " DROP CONSTRAINT " + oldConstraint);
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE " + table + " MODIFY COLUMN unidade_periodicidade VARCHAR(15) NOT NULL");
            stmt.executeUpdate("ALTER TABLE " + table + " MODIFY COLUMN periodicidade INT NULL");
            stmt.executeUpdate(
                "ALTER TABLE " + table + " ADD CONSTRAINT " + newConstraint +
                " CHECK (unidade_periodicidade IN ('dia', 'mes', 'ano', 'por_demanda'))");
        }
    }

    private static void ensureClassificacaoNaoAvaliado(Connection conn, String table) throws SQLException {
        String newConstraint = "chk_" + table + "_classificacao_v2";
        if (constraintExists(conn, table, newConstraint)) {
            return;
        }
        String oldConstraint = "chk_" + table + "_classificacao";
        if (constraintExists(conn, table, oldConstraint)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " DROP CONSTRAINT " + oldConstraint);
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "ALTER TABLE " + table + " ADD CONSTRAINT " + newConstraint +
                " CHECK (classificacao IN ('nao_avaliado', 'muito_bom', 'bom', 'medio', 'ruim', 'muito_ruim'))");
        }
    }

    /**
     * Garante a marca Ford e o modelo Ka (faltava na lista de veiculos). Busca a marca por nome
     * sem diferenciar maiusculas/minusculas para nao duplicar se ja existir com outra grafia;
     * cria a marca se faltar. Idempotente: so insere o que ainda nao existir.
     */
    private static void seedModeloFordKa(Connection conn) throws SQLException {
        Integer marcaId = null;
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT id FROM marcas WHERE UPPER(descricao) = UPPER(?)")) {
            check.setString(1, "Ford");
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    marcaId = rs.getInt(1);
                }
            }
        }
        if (marcaId == null) {
            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO marcas (descricao) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                insert.setString(1, "Ford");
                insert.executeUpdate();
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    if (keys.next()) {
                        marcaId = keys.getInt(1);
                    }
                }
            }
        }
        if (marcaId == null) {
            return;
        }

        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM modelos WHERE marca_id = ? AND UPPER(descricao) = UPPER(?)")) {
            check.setInt(1, marcaId);
            check.setString(2, "Ka");
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }
        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO modelos (marca_id, descricao) VALUES (?, ?)")) {
            insert.setInt(1, marcaId);
            insert.setString(2, "Ka");
            insert.executeUpdate();
        }
    }

    /**
     * Garante a marca Harley Davidson e o modelo FX BB (faltava na lista de veiculos). Mesmo
     * padrao de seedModeloFordKa: busca a marca por nome sem diferenciar maiusculas/minusculas
     * para nao duplicar se ja existir com outra grafia; cria a marca se faltar. Idempotente.
     */
    private static void seedModeloHarleyDavidsonFXBB(Connection conn) throws SQLException {
        Integer marcaId = null;
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT id FROM marcas WHERE UPPER(descricao) = UPPER(?)")) {
            check.setString(1, "Harley Davidson");
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    marcaId = rs.getInt(1);
                }
            }
        }
        if (marcaId == null) {
            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO marcas (descricao) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                insert.setString(1, "Harley Davidson");
                insert.executeUpdate();
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    if (keys.next()) {
                        marcaId = keys.getInt(1);
                    }
                }
            }
        }
        if (marcaId == null) {
            return;
        }

        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM modelos WHERE marca_id = ? AND UPPER(descricao) = UPPER(?)")) {
            check.setInt(1, marcaId);
            check.setString(2, "FX BB");
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }
        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO modelos (marca_id, descricao) VALUES (?, ?)")) {
            insert.setInt(1, marcaId);
            insert.setString(2, "FX BB");
            insert.executeUpdate();
        }
    }

    /**
     * Amplia vagas.observacao de VARCHAR(15) para VARCHAR(45): a tela de Veiculos passou a
     * permitir editar esse campo (campo "Obs:") com ate 45 caracteres.
     */
    private static void ensureVagaObservacaoAmpliada(Connection conn) throws SQLException {
        if (columnLengthAtLeast(conn, "vagas", "observacao", 45)) {
            return;
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE vagas MODIFY COLUMN observacao VARCHAR(45) NULL");
        }
    }

    /**
     * O campo "garagensChave" (histvagas -> tabela vagas) foi renomeado para "vagasChave", para
     * refletir melhor que ele aponta para a tabela "vagas", nao "garagens".
     */
    private static void ensureHistvagasVagasChaveColumn(Connection conn) throws SQLException {
        if (columnExists(conn, "histvagas", "garagensChave") && !columnExists(conn, "histvagas", "vagasChave")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE histvagas CHANGE COLUMN garagensChave vagasChave INT(11) NULL");
            }
        }
    }

    private static void ensureVagasColumnsRemoved(Connection conn) throws SQLException {
        if (columnExists(conn, "vagas", "sistemasChave")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE vagas DROP COLUMN sistemasChave");
            }
        }
        if (!columnExists(conn, "vagas", "codigo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE vagas ADD COLUMN codigo VARCHAR(15) NULL AFTER chave");
            }
        }
        if (columnExists(conn, "vagas", "clientesCodigo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE vagas DROP COLUMN clientesCodigo");
            }
        }
    }

    /**
     * O campo antigo "automatico_ou_contratado" (automatico/contratado) virou "tipo"
     * (contratado/solicitar): automatico -> contratado, contratado (antigo) -> solicitar.
     * Remapeia os valores antes de renomear a coluna, para nao colidir com o novo significado
     * de "contratado".
     */
    private static void ensureServicoTipoColumn(Connection conn) throws SQLException {
        if (columnExists(conn, "servicos", "automatico_ou_contratado") && !columnExists(conn, "servicos", "tipo")) {
            if (constraintExists(conn, "servicos", "chk_servicos_automatico_ou_contratado")) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE servicos DROP CONSTRAINT chk_servicos_automatico_ou_contratado");
                }
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "UPDATE servicos SET automatico_ou_contratado = 'solicitar' WHERE automatico_ou_contratado = 'contratado'");
                stmt.executeUpdate(
                    "UPDATE servicos SET automatico_ou_contratado = 'contratado' WHERE automatico_ou_contratado = 'automatico'");
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE servicos CHANGE COLUMN automatico_ou_contratado tipo VARCHAR(15) NOT NULL DEFAULT 'contratado'");
            }
        }
        if (!columnExists(conn, "servicos", "tipo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE servicos ADD COLUMN tipo VARCHAR(15) NOT NULL DEFAULT 'contratado'");
            }
        }
        if (!constraintExists(conn, "servicos", "chk_servicos_tipo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE servicos ADD CONSTRAINT chk_servicos_tipo " +
                    "CHECK (tipo IN ('contratado', 'solicitar'))");
            }
        }
    }

    /**
     * O campo antigo "regular_ou_contratado" (regular/contratado) vira "tipo"
     * (contratado/solicitar): contratado (antigo) -> solicitar, regular -> contratado.
     * Remapeia os valores antes de renomear a coluna, para nao colidir com o novo significado
     * de "contratado".
     */
    private static void ensurePrestadorTipoColumn(Connection conn) throws SQLException {
        if (columnExists(conn, "prestadores", "regular_ou_contratado") && !columnExists(conn, "prestadores", "tipo")) {
            if (constraintExists(conn, "prestadores", "chk_prestadores_regular_ou_contratado")) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE prestadores DROP CONSTRAINT chk_prestadores_regular_ou_contratado");
                }
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "UPDATE prestadores SET regular_ou_contratado = 'solicitar' WHERE regular_ou_contratado = 'contratado'");
                stmt.executeUpdate(
                    "UPDATE prestadores SET regular_ou_contratado = 'contratado' WHERE regular_ou_contratado = 'regular'");
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE prestadores CHANGE COLUMN regular_ou_contratado tipo VARCHAR(15) NOT NULL DEFAULT 'contratado'");
            }
        }
        if (!columnExists(conn, "prestadores", "tipo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE prestadores ADD COLUMN tipo VARCHAR(15) NOT NULL DEFAULT 'contratado'");
            }
        }
        if (!constraintExists(conn, "prestadores", "chk_prestadores_tipo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE prestadores ADD CONSTRAINT chk_prestadores_tipo " +
                    "CHECK (tipo IN ('contratado', 'solicitar'))");
            }
        }
    }

    /** Cada modelo pertence a uma marca (coluna modelos.marca_id, FK para marcas.id). */
    private static void ensureModelosMarcaColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "modelos", "marca_id")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE modelos ADD COLUMN marca_id INT NULL FIRST");
            }
        }
        if (!constraintExists(conn, "modelos", "fk_modelos_marca")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE modelos ADD CONSTRAINT fk_modelos_marca " +
                    "FOREIGN KEY (marca_id) REFERENCES marcas(id)");
            }
        }
    }

    /** Todos os campos de um veiculo sao obrigatorios; garante que veiculos.cor_id seja NOT NULL. */
    private static void ensureVeiculosCorObrigatoria(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE veiculos MODIFY cor_id INT NOT NULL");
        }
    }

    private static void ensureServicoObservacaoColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "servicos", "observacao")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE servicos ADD COLUMN observacao LONGTEXT NULL");
            }
        }
    }

    /** O campo email de prestadores/fornecedores pode ter varios enderecos; garante que a coluna seja TEXT. */
    private static void ensureEmailAceitaVarios(Connection conn, String table) throws SQLException {
        String dataType = null;
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT DATA_TYPE FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = 'email'")) {
            check.setString(1, table);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    dataType = rs.getString(1);
                }
            }
        }
        if (dataType != null && !"text".equalsIgnoreCase(dataType)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE " + table + " MODIFY COLUMN email TEXT NULL");
            }
        }
    }

    /** A data e a hora do compromisso da agenda podem ficar sem informar. */
    private static void ensureAgendaDataHoraOpcionais(Connection conn) throws SQLException {
        if (!columnIsNullable(conn, "agenda", "data")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE agenda MODIFY COLUMN data DATE NULL");
            }
        }
        if (!columnIsNullable(conn, "agenda", "hora")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE agenda MODIFY COLUMN hora TIME NULL");
            }
        }
    }

    /**
     * Migracao unica: o historico de servicos passou a ser a propria agenda. Cada pendencia de
     * pendencias_servico_itens vira um compromisso (com o servico, prestador, data, ponto focal e
     * status do registro; resolvidos ganham a data do registro como data do status). Registros sem
     * nenhuma pendencia viram um compromisso so. Tecnico e descricoes maiores que o assunto vao para
     * a observacao. Depois as duas tabelas sao renomeadas com sufixo _bkp (dados preservados ate
     * serem apagados manualmente). So roda enquanto pendencias_servico existir.
     */
    private static void migrarHistoricoServicosParaAgenda(Connection conn) throws SQLException {
        if (!tableExists(conn, "pendencias_servico")) {
            return;
        }
        boolean temItens = tableExists(conn, "pendencias_servico_itens");
        String descricao = temItens ? "COALESCE(i.descricao, p.descricao_ocorrencia)" : "p.descricao_ocorrencia";
        String status = temItens ? "COALESCE(i.status, p.status)" : "p.status";
        String pontoFocal = temItens ? "i.ponto_focal" : "NULL";
        String sql =
            "INSERT INTO agenda (data, hora, ponto_focal, assunto, observacao, servico_id, prestador_id, " +
            "status, data_status) " +
            "SELECT p.data, NULL, UPPER(COALESCE(TRIM(" + pontoFocal + "), '')), " +
            "UPPER(COALESCE(NULLIF(LEFT(TRIM(" + descricao + "), 255), ''), 'SEM DESCRIÇÃO')), " +
            "UPPER(CONCAT_WS('\n', 'Migrado do histórico de serviços.', " +
            "  CASE WHEN TRIM(p.nome_tecnico) <> '' THEN CONCAT('Técnico: ', TRIM(p.nome_tecnico)) END, " +
            "  CASE WHEN CHAR_LENGTH(TRIM(" + descricao + ")) > 255 THEN TRIM(" + descricao + ") END)), " +
            "p.servico_id, p.prestador_id, " + status + ", " +
            "CASE WHEN " + status + " = 'resolvido' THEN p.data END " +
            "FROM pendencias_servico p " +
            (temItens ? "LEFT JOIN pendencias_servico_itens i ON i.pendencia_id = p.id " : "") +
            "ORDER BY p.data, p.id" + (temItens ? ", i.id" : "");

        boolean autoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommit);
        }

        try (Statement stmt = conn.createStatement()) {
            String renomear = "RENAME TABLE pendencias_servico TO pendencias_servico_bkp";
            if (temItens) {
                renomear += ", pendencias_servico_itens TO pendencias_servico_itens_bkp";
            }
            stmt.executeUpdate(renomear);
        }
    }

    /**
     * Compromissos sem ponto focal (vindos da migracao do historico, que nem sempre tinha) ficam
     * com TUKKA. O formulario da agenda exige ponto focal, entao isso so pega registros antigos.
     */
    private static void preencherPontoFocalVazioAgenda(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "UPDATE agenda SET ponto_focal = 'TUKKA' WHERE ponto_focal IS NULL OR TRIM(ponto_focal) = ''");
            // Corrige a grafia antiga "TUKA" (com um K so).
            stmt.executeUpdate("UPDATE agenda SET ponto_focal = 'TUKKA' WHERE UPPER(TRIM(ponto_focal)) = 'TUKA'");
        }
    }

    /**
     * Registros de cada tela para ligar o log antigo: {tabela, coluna id, expressao do nome, prefixo
     * da referencia, objeto como aparece no texto do log}. A ordem importa: "veiculos da unidade"
     * vem antes de "unidade", porque "% unidade: 101" tambem casaria com o texto dos veiculos.
     */
    private static final String[][] LOG_REGISTROS = {
        {"agenda", "id", "assunto", "agenda:", "compromisso"},
        {"fornecedores", "id", "nome_razao_social", "fornecedor:", "fornecedor"},
        {"prestadores", "id", "nome_razao_social", "prestador:", "prestador"},
        {"produtos", "id", "descricao", "produto:", "produto"},
        {"produtos_tipo", "id", "descricao", "tipo-produto:", "tipo de produto"},
        {"servicos", "id", "descricao", "servico:", "serviço"},
        {"user_types", "id", "name", "tipo-usuario:", "tipo de usuário"},
        {"users", "id", "name", "usuario:", "usuário"},
        {"unidades", "chave", "codigo", "veiculos-unidade:", "veículos da unidade"},
        {"unidades", "chave", "codigo", "unidade:", "unidade"},
        {"autorizacoes_menu", "id", "CONCAT(tela_codigo, ' / nível ', nivel)", "autorizacao:", "autorização"},
    };

    /**
     * Entradas do log gravadas antes da coluna operacoes_log.registro existir ficaram sem a
     * referencia do registro (ex.: "agenda:12") e nao aparecem no icone de log de cada item. Liga
     * essas entradas ao registro pelo texto "<acao> <objeto>: <nome>" (ou "<nome> (...)"), so quando
     * o nome e unico na tabela (nome repetido nao da para saber de qual registro era). Mexe so em
     * entradas ainda sem referencia, entao rodar de novo nao altera nada ja ligado.
     */
    private static void vincularLogsAntigosAosRegistros(Connection conn) throws SQLException {
        for (String[] r : LOG_REGISTROS) {
            String tabela = r[0];
            String id = r[1];
            String nome = r[2];
            String sql =
                "UPDATE operacoes_log l " +
                "JOIN (SELECT MIN(" + id + ") AS id, TRIM(" + nome + ") AS nome FROM " + tabela + " " +
                "      WHERE TRIM(" + nome + ") <> '' GROUP BY TRIM(" + nome + ") HAVING COUNT(*) = 1) r " +
                "  ON l.operacao LIKE CONCAT('% ', ?, ': ', r.nome) " +
                "  OR l.operacao LIKE CONCAT('% ', ?, ': ', r.nome, ' (%') " +
                "SET l.registro = CONCAT(?, r.id) " +
                "WHERE l.registro IS NULL";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, r[4]);
                stmt.setString(2, r[4]);
                stmt.setString(3, r[3]);
                stmt.executeUpdate();
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "UPDATE operacoes_log SET registro = 'condominio' " +
                "WHERE registro IS NULL AND operacao = 'Atualizar dados do condomínio'");
        }
    }

    private static boolean tableExists(Connection conn, String table) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?")) {
            check.setString(1, table);
            try (ResultSet rs = check.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Compromisso da agenda pode ser ligado a um servico e ao prestador que vai executa-lo. */
    private static void ensureAgendaServicoPrestadorColumns(Connection conn) throws SQLException {
        if (!columnExists(conn, "agenda", "servico_id")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE agenda ADD COLUMN servico_id INT NULL AFTER assunto");
            }
        }
        if (!columnExists(conn, "agenda", "prestador_id")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE agenda ADD COLUMN prestador_id INT NULL AFTER servico_id");
            }
        }
        if (!constraintExists(conn, "agenda", "fk_agenda_servico")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE agenda ADD CONSTRAINT fk_agenda_servico " +
                    "FOREIGN KEY (servico_id) REFERENCES servicos(id) ON DELETE SET NULL");
            }
        }
        if (!constraintExists(conn, "agenda", "fk_agenda_prestador")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE agenda ADD CONSTRAINT fk_agenda_prestador " +
                    "FOREIGN KEY (prestador_id) REFERENCES prestadores(id) ON DELETE SET NULL");
            }
        }
    }

    /**
     * Situacao do compromisso da agenda (pendente/resolvido/cancelado) e a data em que passou a essa
     * situacao. O CHECK com "cancelado" usa nome versionado (_v2), como em ensurePeriodicidadePorDemanda.
     */
    private static void ensureAgendaStatusColumns(Connection conn) throws SQLException {
        if (!columnExists(conn, "agenda", "status")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE agenda ADD COLUMN status VARCHAR(10) NOT NULL DEFAULT 'pendente' AFTER prestador_id");
            }
        }
        if (!constraintExists(conn, "agenda", "chk_agenda_status_v2")) {
            if (constraintExists(conn, "agenda", "chk_agenda_status")) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE agenda DROP CONSTRAINT chk_agenda_status");
                }
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE agenda ADD CONSTRAINT chk_agenda_status_v2 " +
                    "CHECK (status IN ('pendente', 'resolvido', 'cancelado'))");
            }
        }
        if (!columnExists(conn, "agenda", "data_status")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE agenda ADD COLUMN data_status DATE NULL AFTER status");
            }
        }
        // Prioridade obrigatoria; os compromissos que ja existiam ficam com "media" pelo DEFAULT.
        if (!columnExists(conn, "agenda", "prioridade")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE agenda ADD COLUMN prioridade VARCHAR(5) NOT NULL DEFAULT 'media' AFTER data_status");
                stmt.executeUpdate(
                    "ALTER TABLE agenda ADD CONSTRAINT chk_agenda_prioridade " +
                    "CHECK (prioridade IN ('alta', 'media', 'baixa'))");
            }
        }
    }

    private static boolean columnIsNullable(Connection conn, String table, String column) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT is_nullable FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?")) {
            check.setString(1, table);
            check.setString(2, column);
            try (ResultSet rs = check.executeQuery()) {
                return !rs.next() || "YES".equalsIgnoreCase(rs.getString(1));
            }
        }
    }

    private static void ensureUserAtivoColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "users", "ativo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN ativo CHAR(1) NOT NULL DEFAULT 'S'");
            }
        }
        if (!constraintExists(conn, "users", "chk_users_ativo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE users ADD CONSTRAINT chk_users_ativo CHECK (ativo IN ('S', 'N'))");
            }
        }
    }

    /**
     * Marca se a unidade e candidata a vaga de idoso, e quantas vagas de garagem tem (1 ou 2) -
     * campos da tela "Unidades" (que agora permite incluir/excluir/alterar qualquer unidade).
     */
    private static void ensureUnidadeCandidataIdosoColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "unidades", "candidata_idoso")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE unidades ADD COLUMN candidata_idoso CHAR(1) NOT NULL DEFAULT 'N'");
            }
        }
        if (!constraintExists(conn, "unidades", "chk_unidades_candidata_idoso")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE unidades ADD CONSTRAINT chk_unidades_candidata_idoso " +
                    "CHECK (candidata_idoso IN ('S', 'N'))");
            }
        }
        if (!columnExists(conn, "unidades", "vagas_garagem")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE unidades ADD COLUMN vagas_garagem TINYINT NOT NULL DEFAULT 1");
            }
        }
        if (!constraintExists(conn, "unidades", "chk_unidades_vagas_garagem")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE unidades ADD CONSTRAINT chk_unidades_vagas_garagem " +
                    "CHECK (vagas_garagem IN (1, 2))");
            }
        }
    }

    /**
     * Migracao unica (nao repete em deploys seguintes, para nao sobrescrever edicoes manuais
     * feitas depois pela tela Unidades): marca vagas_garagem = 2 para toda unidade com chave > 8.
     * Usa uma linha marcadora em app_assets para saber se ja rodou (mesmo mecanismo de
     * seedNomeCondominio/seedLogo).
     */
    private static void seedVagasGaragemChaveMaiorQue8(Connection conn) throws SQLException {
        String chaveMarcador = "migracao_vagas_garagem_chave_maior_8";
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM app_assets WHERE asset_key = ?")) {
            check.setString(1, chaveMarcador);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("UPDATE unidades SET vagas_garagem = 2 WHERE chave > 8");
        }

        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO app_assets (asset_key, mime_type, data) VALUES (?, ?, ?)")) {
            insert.setString(1, chaveMarcador);
            insert.setString(2, "text/plain");
            insert.setBytes(3, "1".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            insert.executeUpdate();
        }
    }

    private static boolean columnExists(Connection conn, String table, String column) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?")) {
            check.setString(1, table);
            check.setString(2, column);
            try (ResultSet rs = check.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean columnIsDecimal(Connection conn, String table, String column) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT data_type FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?")) {
            check.setString(1, table);
            check.setString(2, column);
            try (ResultSet rs = check.executeQuery()) {
                return rs.next() && "decimal".equalsIgnoreCase(rs.getString(1));
            }
        }
    }

    private static boolean columnLengthAtLeast(Connection conn, String table, String column, int minLength)
            throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT character_maximum_length FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?")) {
            check.setString(1, table);
            check.setString(2, column);
            try (ResultSet rs = check.executeQuery()) {
                return rs.next() && rs.getInt(1) >= minLength;
            }
        }
    }

    private static boolean constraintExists(Connection conn, String table, String constraintName) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.table_constraints " +
                "WHERE table_schema = DATABASE() AND table_name = ? AND constraint_name = ?")) {
            check.setString(1, table);
            check.setString(2, constraintName);
            try (ResultSet rs = check.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void seedUserTypes(Connection conn) throws SQLException {
        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT IGNORE INTO user_types (name) VALUES (?)")) {
            for (String typeName : DEFAULT_USER_TYPES) {
                insert.setString(1, typeName);
                insert.executeUpdate();
            }
        }
    }

    private static void ensureUserTypeNivelColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "user_types", "nivel")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE user_types ADD COLUMN nivel INT NOT NULL DEFAULT 0");
            }
        }
    }

    /** Garante que o nivel de cada tipo padrao esteja sempre correto, mesmo que tenha sido alterado manualmente. */
    private static void syncUserTypeNiveis(Connection conn) throws SQLException {
        try (PreparedStatement update = conn.prepareStatement("UPDATE user_types SET nivel = ? WHERE name = ?")) {
            for (int i = 0; i < DEFAULT_USER_TYPES.length; i++) {
                update.setInt(1, DEFAULT_USER_TYPE_NIVEIS[i]);
                update.setString(2, DEFAULT_USER_TYPES[i]);
                update.executeUpdate();
            }
        }
    }

    private static void ensureUserTypeColumn(Connection conn) throws SQLException {
        boolean columnExists;
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'user_type_id'")) {
            try (ResultSet rs = check.executeQuery()) {
                columnExists = rs.next();
            }
        }

        if (!columnExists) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN user_type_id INT NULL AFTER phone");
            }
        }

        boolean fkExists;
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM information_schema.table_constraints " +
                "WHERE table_schema = DATABASE() AND table_name = 'users' AND constraint_name = 'fk_users_user_type'")) {
            try (ResultSet rs = check.executeQuery()) {
                fkExists = rs.next();
            }
        }

        if (!fkExists) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE users ADD CONSTRAINT fk_users_user_type " +
                    "FOREIGN KEY (user_type_id) REFERENCES user_types(id)");
            }
        }
    }

    private static void backfillUserTypes(Connection conn) throws SQLException {
        int condominoId = findTypeId(conn, UserType.CONDOMINO);
        try (PreparedStatement update = conn.prepareStatement(
                "UPDATE users SET user_type_id = ? WHERE user_type_id IS NULL")) {
            update.setInt(1, condominoId);
            update.executeUpdate();
        }
    }

    private static void promoteBuiltinAdmin(Connection conn) throws SQLException {
        int adminId = findTypeId(conn, UserType.ADMINISTRADOR);
        try (PreparedStatement update = conn.prepareStatement(
                "UPDATE users SET user_type_id = ? WHERE LOWER(email) = ?")) {
            update.setInt(1, adminId);
            update.setString(2, BUILTIN_ADMIN_EMAIL);
            update.executeUpdate();
        }
    }

    private static int findTypeId(Connection conn, String typeName) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT id FROM user_types WHERE name = ?")) {
            stmt.setString(1, typeName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Tipo de usuario '" + typeName + "' nao encontrado em user_types.");
    }

    /**
     * Tabelas app_assets criadas por versoes bem antigas deste projeto guardavam a imagem
     * em base64 (coluna data_base64), nao BLOB. Garante a coluna "data" (BLOB) que o
     * AppAssetDao atual espera, migrando o conteudo existente se necessario.
     */
    private static void ensureAppAssetsDataColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "app_assets", "data")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE app_assets ADD COLUMN data LONGBLOB NULL");
            }
        }
        if (columnExists(conn, "app_assets", "data_base64")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "UPDATE app_assets SET data = FROM_BASE64(data_base64) " +
                    "WHERE data IS NULL AND data_base64 IS NOT NULL");
            }
            // Coluna legada, nao usada mais pelo AppAssetDao atual. Precisa aceitar NULL,
            // senao qualquer INSERT novo (ex.: seedPavimentoImagens) falha com
            // "Field 'data_base64' doesn't have a default value".
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE app_assets MODIFY data_base64 LONGTEXT NULL");
            }
        }
    }

    /**
     * Versoes antigas de app_assets foram criadas sem chave primaria em asset_key, entao o
     * "ON DUPLICATE KEY UPDATE" do AppAssetDao.salvar nunca disparava: cada envio inseria uma
     * linha nova e a leitura devolvia sempre a mais antiga. Deixa so a linha mais recente de
     * cada chave (a ultima na varredura, que segue a ordem de insercao) e cria a chave primaria.
     */
    private static void ensureAppAssetsKeyUnique(Connection conn) throws SQLException {
        if (constraintExists(conn, "app_assets", "PRIMARY")) {
            return;
        }
        java.util.List<String> chavesDuplicadas = new java.util.ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT asset_key FROM app_assets GROUP BY asset_key HAVING COUNT(*) > 1")) {
            while (rs.next()) {
                chavesDuplicadas.add(rs.getString(1));
            }
        }
        for (String chave : chavesDuplicadas) {
            String mimeType = null;
            byte[] data = null;
            try (PreparedStatement select = conn.prepareStatement(
                    "SELECT mime_type, data FROM app_assets WHERE asset_key = ?")) {
                select.setString(1, chave);
                try (ResultSet rs = select.executeQuery()) {
                    while (rs.next()) {
                        mimeType = rs.getString("mime_type");
                        data = rs.getBytes("data");
                    }
                }
            }
            try (PreparedStatement delete = conn.prepareStatement(
                    "DELETE FROM app_assets WHERE asset_key = ?")) {
                delete.setString(1, chave);
                delete.executeUpdate();
            }
            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO app_assets (asset_key, mime_type, data) VALUES (?, ?, ?)")) {
                insert.setString(1, chave);
                insert.setString(2, mimeType);
                insert.setBytes(3, data);
                insert.executeUpdate();
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE app_assets ADD PRIMARY KEY (asset_key)");
        }
    }

    private static final String NOME_CONDOMINIO_KEY = "nome_condominio";
    private static final String NOME_CONDOMINIO_PADRAO = "Spotlight Pompéia";

    /** Semeia o nome do condominio em app_assets (guardado como texto/bytes UTF-8), se ainda nao existir. */
    private static void seedNomeCondominio(Connection conn) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM app_assets WHERE asset_key = ?")) {
            check.setString(1, NOME_CONDOMINIO_KEY);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO app_assets (asset_key, mime_type, data) VALUES (?, ?, ?)")) {
            insert.setString(1, NOME_CONDOMINIO_KEY);
            insert.setString(2, "text/plain");
            insert.setBytes(3, NOME_CONDOMINIO_PADRAO.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            insert.executeUpdate();
        }
    }

    private static void seedLogo(Connection conn) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM app_assets WHERE asset_key = ?")) {
            check.setString(1, LOGO_KEY);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        byte[] logoBytes = readLogoSeed();
        if (logoBytes == null) {
            return;
        }

        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO app_assets (asset_key, mime_type, data) VALUES (?, ?, ?)")) {
            insert.setString(1, LOGO_KEY);
            insert.setString(2, LOGO_MIME_TYPE);
            insert.setBytes(3, logoBytes);
            insert.executeUpdate();
        }
    }

    private static byte[] readLogoSeed() throws SQLException {
        return readResourceSeed(LOGO_SEED_RESOURCE, "o logotipo padrao");
    }

    /**
     * Carrega no app_assets a imagem de cada pavimento de garagem (chaves "pavimento_0",
     * "pavimento_-1", "pavimento_-2"), usadas no popup da tela de consulta de Vagas.
     */
    private static void seedPavimentoImagens(Connection conn) throws SQLException {
        for (String[] seed : PAVIMENTO_IMAGE_SEEDS) {
            String pavimento = seed[0];
            String resource = seed[1];
            String assetKey = PAVIMENTO_KEY_PREFIX + pavimento;

            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT 1 FROM app_assets WHERE asset_key = ?")) {
                check.setString(1, assetKey);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        continue;
                    }
                }
            }

            byte[] imageBytes = readResourceSeed(resource, "a imagem do pavimento " + pavimento);
            if (imageBytes == null) {
                continue;
            }

            try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO app_assets (asset_key, mime_type, data) VALUES (?, ?, ?)")) {
                insert.setString(1, assetKey);
                insert.setString(2, PAVIMENTO_MIME_TYPE);
                insert.setBytes(3, imageBytes);
                insert.executeUpdate();
            }
        }
    }

    /** So semeia se a tabela estiver vazia: depois disso, a tela de Autorizacoes manda. */
    private static void seedAutorizacoesMenu(Connection conn) throws SQLException {
        try (Statement check = conn.createStatement();
             ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM autorizacoes_menu")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return;
            }
        }
        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO autorizacoes_menu (tela_codigo, tela_descricao, nivel, tipo_acesso) VALUES (?, ?, ?, ?)")) {
            for (String[] linha : AUTORIZACOES_MENU_PADRAO) {
                insert.setString(1, linha[0]);
                insert.setString(2, linha[1]);
                insert.setInt(3, Integer.parseInt(linha[2]));
                insert.setString(4, linha[3]);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    /**
     * O log de operacoes passou a gravar data_hora no horario de Brasilia (antes, no do servidor,
     * UTC). Converte uma unica vez os registros antigos (UTC - 3h; Brasilia nao tem horario de
     * verao desde 2019) e marca a coluna com um comentario para nao converter de novo.
     */
    private static void ajustarOperacoesLogParaBrasilia(Connection conn) throws SQLException {
        final String marca = "horario de Brasilia";
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT column_comment FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() AND table_name = 'operacoes_log' AND column_name = 'data_hora'");
             ResultSet rs = check.executeQuery()) {
            if (!rs.next() || marca.equals(rs.getString(1))) {
                return;
            }
        }
        boolean autoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("UPDATE operacoes_log SET data_hora = data_hora - INTERVAL 3 HOUR");
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommit);
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE operacoes_log MODIFY COLUMN data_hora DATETIME NOT NULL COMMENT '" + marca + "'");
        }
    }

    /**
     * trocar_senha = 'S': no proximo login o usuario so entra depois de criar a propria senha
     * (TrocarSenhaServlet). Marcado quando o administrador cria o usuario ou define a senha dele;
     * quem ja existia fica com 'N'.
     */
    private static void ensureUsersTrocarSenhaColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "users", "trocar_senha")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN trocar_senha CHAR(1) NOT NULL DEFAULT 'N'");
            }
        }
    }

    /**
     * O login passou a ser pelo nome do usuario, que por isso nao pode se repetir. O indice unico
     * so e criado se ja nao houver nomes repetidos (na collation da coluna, sem diferenca de
     * maiusculas/acentos); se houver, fica para a proxima subida e o cadastro (UserDao) ja barra novos.
     */
    private static void ensureUsersNameUnico(Connection conn) throws SQLException {
        if (constraintExists(conn, "users", "uq_users_name")) {
            return;
        }
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT 1 FROM users GROUP BY TRIM(name) HAVING COUNT(*) > 1 LIMIT 1")) {
            if (rs.next()) {
                java.util.logging.Logger.getLogger(SchemaInitializer.class.getName()).warning(
                        "Ha nomes de usuario repetidos; indice uq_users_name nao criado.");
                return;
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("UPDATE users SET name = TRIM(name)");
            stmt.executeUpdate("ALTER TABLE users ADD CONSTRAINT uq_users_name UNIQUE (name)");
        }
    }

    /**
     * Itens de checklist deixaram de ter "nivel" fixo (portaria/zelador/limpeza) e passaram a ser de
     * um tipo de usuario: portaria -> porteiro(a), zelador -> zelador(a), limpeza -> aux.limpeza; o
     * que nao achar tipo correspondente fica com porteiro(a). Tambem renomeia a tela no menu de
     * autorizacoes de "Checklist da portaria" para "Checklist".
     */
    private static void ensureChecklistItensTipoUsuario(Connection conn) throws SQLException {
        if (!columnExists(conn, "checklist_itens", "user_type_id")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE checklist_itens ADD COLUMN user_type_id INT NULL AFTER id");
                if (columnExists(conn, "checklist_itens", "nivel")) {
                    stmt.executeUpdate(
                        "UPDATE checklist_itens i SET user_type_id = (SELECT t.id FROM user_types t WHERE t.name = " +
                        "CASE i.nivel WHEN 'portaria' THEN 'porteiro(a)' WHEN 'zelador' THEN 'zelador(a)' " +
                        "WHEN 'limpeza' THEN 'aux.limpeza' END)");
                }
            }
            try (PreparedStatement update = conn.prepareStatement(
                    "UPDATE checklist_itens SET user_type_id = ? WHERE user_type_id IS NULL")) {
                update.setInt(1, findTypeId(conn, UserType.PORTEIRO));
                update.executeUpdate();
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE checklist_itens MODIFY COLUMN user_type_id INT NOT NULL");
            }
        }
        if (!constraintExists(conn, "checklist_itens", "fk_checklist_itens_user_type")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE checklist_itens ADD CONSTRAINT fk_checklist_itens_user_type " +
                    "FOREIGN KEY (user_type_id) REFERENCES user_types(id)");
            }
        }
        if (constraintExists(conn, "checklist_itens", "chk_checklist_itens_nivel")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE checklist_itens DROP CONSTRAINT chk_checklist_itens_nivel");
            }
        }
        dropColumnIfExists(conn, "checklist_itens", "nivel");
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "UPDATE autorizacoes_menu SET tela_descricao = 'Checklist' " +
                "WHERE tela_codigo = 'checklist-portaria' AND tela_descricao = 'Checklist da portaria'");
        }
    }

    /** Valores aceitos em checklist_cabecalho.status (CHECK da coluna). */
    private static final String STATUS_CHECKLIST =
            "('em_andamento', 'disponivel', 'validada', 'validada_diverg')";

    /**
     * Validacao com recontagem das encomendas: status "validada_diverg" (validado com divergencia),
     * encomendas sem baixa digitadas por quem validou (checklist_cabecalho.encomendas_validacao) e
     * as quantidades por unidade digitadas por quem validou (checklist_encomendas_validacao).
     */
    private static void ensureChecklistValidacaoEncomendas(Connection conn) throws SQLException {
        // O checklist e sempre "disponivel para validacao" ate ser validado: nao existe mais "em andamento".
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("UPDATE checklist_cabecalho SET status = 'disponivel' WHERE status = 'em_andamento'");
            stmt.executeUpdate("ALTER TABLE checklist_cabecalho ALTER COLUMN status SET DEFAULT 'disponivel'");
        }
        if (!checkContem(conn, "chk_checklist_cabecalho_status", "validada_diverg")) {
            try (Statement stmt = conn.createStatement()) {
                if (constraintExists(conn, "checklist_cabecalho", "chk_checklist_cabecalho_status")) {
                    stmt.executeUpdate("ALTER TABLE checklist_cabecalho DROP CONSTRAINT chk_checklist_cabecalho_status");
                }
                stmt.executeUpdate("ALTER TABLE checklist_cabecalho ADD CONSTRAINT chk_checklist_cabecalho_status " +
                        "CHECK (status IN " + STATUS_CHECKLIST + ")");
            }
        }
        if (!columnExists(conn, "checklist_cabecalho", "encomendas_validacao")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE checklist_cabecalho ADD COLUMN encomendas_validacao INT NULL");
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS checklist_encomendas_validacao (" +
                "  data DATE NOT NULL," +
                "  usuario VARCHAR(255) NOT NULL," +
                "  unidade_chave INT(11) NOT NULL," +
                "  quantidade INT NOT NULL," +
                "  PRIMARY KEY (data, usuario, unidade_chave)," +
                "  CONSTRAINT fk_checklist_enc_validacao_unidade FOREIGN KEY (unidade_chave) REFERENCES unidades(chave) ON DELETE CASCADE," +
                "  CONSTRAINT chk_checklist_enc_validacao_qtde CHECK (quantidade BETWEEN 1 AND 999)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
    }

    /** O CHECK informado existe e o texto dele contem "trecho"? */
    private static boolean checkContem(Connection conn, String constraintName, String trecho) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT check_clause FROM information_schema.check_constraints " +
                "WHERE constraint_schema = DATABASE() AND constraint_name = ?")) {
            check.setString(1, constraintName);
            try (ResultSet rs = check.executeQuery()) {
                return rs.next() && rs.getString(1) != null && rs.getString(1).contains(trecho);
            }
        }
    }

    /**
     * Item de checklist ativo ('S') ou inativo ('N'); so os ativos entram nos checklists novos.
     * Os itens que ja existiam ao criar a coluna ficam inativos; os novos nascem ativos (default 'S').
     */
    private static void ensureChecklistItensAtivoColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "checklist_itens", "ativo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE checklist_itens ADD COLUMN ativo CHAR(1) NOT NULL DEFAULT 'N'");
                stmt.executeUpdate("ALTER TABLE checklist_itens ALTER COLUMN ativo SET DEFAULT 'S'");
            }
        }
        if (!constraintExists(conn, "checklist_itens", "chk_checklist_itens_ativo")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                    "ALTER TABLE checklist_itens ADD CONSTRAINT chk_checklist_itens_ativo CHECK (ativo IN ('S', 'N'))");
            }
        }
    }

    /**
     * Tela a que o item de checklist pertence (hoje so "portaria"). Os itens que ja existiam ao criar
     * a coluna ficam todos com "portaria". Tambem renomeia a tela "Checklist" para "Checklist portaria"
     * no menu de autorizacoes.
     */
    private static void ensureChecklistItensTelaColumn(Connection conn) throws SQLException {
        if (!columnExists(conn, "checklist_itens", "tela")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE checklist_itens ADD COLUMN tela VARCHAR(30) NOT NULL DEFAULT 'portaria' AFTER user_type_id");
                stmt.executeUpdate("UPDATE checklist_itens SET tela = 'portaria'");
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "UPDATE autorizacoes_menu SET tela_descricao = 'Checklist portaria' " +
                "WHERE tela_codigo = 'checklist-portaria' AND tela_descricao IN ('Checklist', 'Checklist da portaria')");
        }
    }

    /** A periodicidade saiu dos itens de checklist: remove o CHECK (o MySQL 8 exige antes) e a coluna. */
    private static void dropChecklistItensPeriodicidade(Connection conn) throws SQLException {
        if (constraintExists(conn, "checklist_itens", "chk_checklist_itens_periodicidade")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("ALTER TABLE checklist_itens DROP CONSTRAINT chk_checklist_itens_periodicidade");
            }
        }
        dropColumnIfExists(conn, "checklist_itens", "periodicidade");
    }

    /**
     * Tela criada depois do primeiro deploy: seedAutorizacoesMenu nao roda mais (tabela ja tem
     * linhas), entao semeia so as linhas padrao desta tela, e so enquanto ela nao tiver nenhuma.
     */
    private static void seedAutorizacoesTelaNova(Connection conn, String telaCodigo) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM autorizacoes_menu WHERE tela_codigo = ?")) {
            check.setString(1, telaCodigo);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }
        try (PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO autorizacoes_menu (tela_codigo, tela_descricao, nivel, tipo_acesso) VALUES (?, ?, ?, ?)")) {
            for (String[] linha : AUTORIZACOES_MENU_PADRAO) {
                if (!linha[0].equals(telaCodigo)) {
                    continue;
                }
                insert.setString(1, linha[0]);
                insert.setString(2, linha[1]);
                insert.setInt(3, Integer.parseInt(linha[2]));
                insert.setString(4, linha[3]);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private static byte[] readResourceSeed(String resourcePath, String description) throws SQLException {
        try (InputStream in = SchemaInitializer.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return null;
            }
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int read;
            while ((read = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
            }
            return buffer.toByteArray();
        } catch (IOException e) {
            throw new SQLException("Falha ao ler " + description + " embutida no WAR.", e);
        }
    }
}
