package br.com.silsys.admsuporte.servlet;

import br.com.silsys.admsuporte.dao.ChecklistSalaoDao;
import br.com.silsys.admsuporte.dao.OperacaoLogDao;
import br.com.silsys.admsuporte.dao.UnidadeDao;
import br.com.silsys.admsuporte.dao.UserDao;
import br.com.silsys.admsuporte.model.ChecklistSalao;
import br.com.silsys.admsuporte.model.ChecklistSalaoItem;
import br.com.silsys.admsuporte.model.Unidade;
import br.com.silsys.admsuporte.util.DateFormatUtil;
import br.com.silsys.admsuporte.util.ErrorMessages;
import br.com.silsys.admsuporte.util.ValidationUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Inclusao/edicao de um checklist do salao de festas (/checklist-salao/form, ?id= para editar) e
 * exclusao (/checklist-salao/excluir). Cabecalho: data (editavel), condomino, unidade e o usuario
 * que fez (o logado, na inclusao). Cada item: situacao antes e depois (checado + observacao).
 */
public class ChecklistSalaoFormServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ChecklistSalaoFormServlet.class.getName());
    private static final String TELA_LOG = "Checklist salão de festas";
    private static final String TELA_CODIGO = ChecklistSalaoServlet.TELA_CODIGO;
    private static final int MAX_OBS = 1000;

    private final ChecklistSalaoDao checklistDao = new ChecklistSalaoDao();
    private final UnidadeDao unidadeDao = new UnidadeDao();
    private final UserDao userDao = new UserDao();
    private final OperacaoLogDao operacaoLogDao = new OperacaoLogDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String lista = request.getContextPath() + "/checklist-salao";
        try {
            if (!ChecklistSalaoServlet.podeAcessar(request, userDao, checklistDao)) {
                response.sendRedirect(request.getContextPath() + "/menu");
                return;
            }
            ChecklistSalao c;
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.trim().isEmpty()) {
                c = checklistDao.findById(Integer.parseInt(idParam.trim()));
                if (c == null) {
                    response.sendRedirect(lista);
                    return;
                }
            } else {
                c = new ChecklistSalao();
                c.setData(DateFormatUtil.hoje());
                c.setHora(DateFormatUtil.agora().toLocalTime().withSecond(0).withNano(0));
                c.setUsuario((String) request.getSession().getAttribute("userName"));
                c.setItens(checklistDao.listItensParaNovo());
            }
            // Depois de encerrar pelo icone do PDF: a pagina baixa o PDF ao abrir.
            String pdf = request.getParameter("pdf");
            if (c.getId() != 0 && ("antes".equals(pdf) || "depois".equals(pdf))) {
                request.setAttribute("pdfLado", pdf);
                request.setAttribute("infoMessage", ("antes".equals(pdf) ? "Antes" : "Depois")
                        + " encerrado. O PDF está sendo baixado.");
            } else if (request.getParameter("salvo") != null) {
                request.setAttribute("infoMessage", "Checklist gravado.");
            }
            String erroEncerrar = request.getParameter("erroEncerrar");
            if ("antes".equals(erroEncerrar)) {
                request.setAttribute("formError", "Para encerrar o Antes, informe a data e a hora e todos os itens precisam ter OK ou observação (e estar salvos).");
            } else if ("depois".equals(erroEncerrar)) {
                request.setAttribute("formError", "Para encerrar o Depois, o Antes precisa estar encerrado, o Depois precisa ter data e hora "
                        + "e todos os itens do Depois precisam ter OK ou observação (e estar salvos).");
            }
            request.setAttribute("checklist", c);
        } catch (NumberFormatException | SQLException e) {
            ErrorMessages.logErro(LOGGER, TELA_CODIGO, "Carregar checklist do salão de festas", e);
            response.sendRedirect(lista);
            return;
        }
        forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String lista = request.getContextPath() + "/checklist-salao";
        String usuarioLogado = (String) request.getSession().getAttribute("userName");
        try {
            if (!ChecklistSalaoServlet.podeAcessar(request, userDao, checklistDao)) {
                response.sendRedirect(request.getContextPath() + "/menu");
                return;
            }
        } catch (SQLException e) {
            ErrorMessages.logErro(LOGGER, TELA_CODIGO, "Verificar acesso ao checklist do salão de festas", e);
            response.sendRedirect(request.getContextPath() + "/menu");
            return;
        }

        if (request.getServletPath().endsWith("/excluir")) {
            excluir(request, response, usuarioLogado, lista);
            return;
        }
        if (request.getServletPath().endsWith("/encerrar")) {
            encerrar(request, response, usuarioLogado, lista);
            return;
        }

        Map<String, String> errors = new HashMap<>();
        ChecklistSalao c;
        ChecklistSalao antes = null;
        try {
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.trim().isEmpty()) {
                // Edicao: itens, autor e unidade original vem do banco; so o digitado muda.
                antes = checklistDao.findById(Integer.parseInt(idParam.trim()));
                if (antes == null) {
                    response.sendRedirect(lista);
                    return;
                }
                c = checklistDao.findById(antes.getId());
            } else {
                c = new ChecklistSalao();
                c.setUsuario(usuarioLogado);
                c.setItens(checklistDao.listItensParaNovo());
            }
        } catch (NumberFormatException | SQLException e) {
            ErrorMessages.logErro(LOGGER, TELA_CODIGO, "Carregar checklist do salão de festas para gravar", e);
            response.sendRedirect(lista);
            return;
        }

        String dataParam = request.getParameter("data");
        try {
            c.setData(LocalDate.parse(dataParam == null ? "" : dataParam.trim()));
        } catch (DateTimeParseException e) {
            errors.put("data", "Informe a data.");
        }
        String condomino = request.getParameter("condomino");
        if (ValidationUtil.isBlank(condomino)) {
            errors.put("condomino", "Informe o nome do condômino.");
        } else if (condomino.trim().length() > 255) {
            errors.put("condomino", "O nome deve ter no máximo 255 caracteres.");
        }
        c.setCondomino(ValidationUtil.toUpperOrNull(condomino));
        Unidade unidade = null;
        try {
            unidade = unidadeDao.findByChave(Integer.parseInt(request.getParameter("unidadeChave")));
        } catch (NumberFormatException | NullPointerException e) {
            // tratado abaixo
        } catch (SQLException e) {
            ErrorMessages.logErro(LOGGER, TELA_CODIGO, "Carregar unidade do checklist", e);
        }
        if (unidade == null) {
            errors.put("unidadeChave", "Selecione a unidade.");
        } else {
            c.setUnidadeChave(unidade.getChave());
            c.setUnidadeCodigo(unidade.getCodigo());
        }

        c.setHora(hora(request.getParameter("hora")));
        if (c.getHora() == null) {
            errors.put("data", "Informe a hora.");
        }

        // Em cada item, OK ou observacao (nunca os dois): com OK, a observacao e descartada.
        // O Depois so e lido com o Antes encerrado (como esta gravado); travado na tela, ele nao
        // vem no formulario e continua como esta gravado.
        boolean depoisLiberado = c.isAntesEncerrado();
        boolean algumDepois = false;
        for (ChecklistSalaoItem item : c.getItens()) {
            String id = String.valueOf(item.getItemId());
            item.setAntes(request.getParameter("antes_" + id) != null);
            item.setAntesObs(item.isAntes() ? null : obs(request.getParameter("antesObs_" + id)));
            if (depoisLiberado) {
                item.setDepois(request.getParameter("depois_" + id) != null);
                item.setDepoisObs(item.isDepois() ? null : obs(request.getParameter("depoisObs_" + id)));
            }
            algumDepois |= item.isDepoisPreenchido();
        }
        if (c.getItens().isEmpty()) {
            errors.put("form", "Não há itens de checklist ativos para a tela \"salão de festas\".");
        }

        if (depoisLiberado && algumDepois) {
            String dataDepoisParam = request.getParameter("dataDepois");
            try {
                c.setDataDepois(LocalDate.parse(dataDepoisParam == null ? "" : dataDepoisParam.trim()));
            } catch (DateTimeParseException e) {
                errors.put("dataDepois", "Informe a data do Depois.");
            }
            c.setHoraDepois(hora(request.getParameter("horaDepois")));
            if (c.getHoraDepois() == null) {
                errors.put("dataDepois", "Informe a hora do Depois.");
            }
            // Condomino do Depois: o digitado; em branco, o mesmo do Antes.
            String condominoDepois = request.getParameter("condominoDepois");
            if (condominoDepois != null && condominoDepois.trim().length() > 255) {
                errors.put("condominoDepois", "O nome deve ter no máximo 255 caracteres.");
            }
            c.setCondominoDepois(ValidationUtil.isBlank(condominoDepois)
                    ? c.getCondomino() : ValidationUtil.toUpperOrNull(condominoDepois));
            // Quem fez o Depois: o primeiro que o preencheu (o logado, se ainda nao havia).
            if (c.getUsuarioDepois() == null) {
                c.setUsuarioDepois(usuarioLogado);
            }
        } else if (depoisLiberado) {
            c.setDataDepois(null);
            c.setHoraDepois(null);
            c.setUsuarioDepois(null);
            c.setCondominoDepois(null);
        }

        // Encerrado = PDF gerado pelo icone. Alterou o bloco depois disso: volta a "em andamento".
        // Mudanca no Antes reabre tambem o Depois (o PDF do Depois traz o Antes ao lado).
        if (antes != null) {
            if (mudouAntes(antes, c)) {
                c.setAntesEncerrado(false);
                c.setDepoisEncerrado(false);
            }
            if (mudouDepois(antes, c)) {
                c.setDepoisEncerrado(false);
            }
        }

        if (errors.isEmpty()) {
            try {
                boolean novo = c.getId() == 0;
                checklistDao.salvar(c, DateFormatUtil.agora());
                // Volta ao formulario gravado: o PDF (icone) so e liberado com tudo salvo.
                String destino = request.getContextPath() + "/checklist-salao/form?id=" + c.getId() + "&salvo=1";
                String resumo = DateFormatUtil.formatar(c.getData()) + " - unidade " + c.getUnidadeCodigo()
                        + " - " + c.getCondomino();
                String registro = "checklist-salao:" + c.getId();
                if (novo) {
                    operacaoLogDao.registrar(usuarioLogado, TELA_LOG, "Criar checklist do salão de festas: " + resumo, registro);
                    response.sendRedirect(destino);
                } else {
                    operacaoLogDao.registrar(usuarioLogado, TELA_LOG, "Alterar checklist do salão de festas: " + resumo, registro,
                            descreverAlteracoes(antes, c));
                    response.sendRedirect(destino);
                }
                return;
            } catch (SQLException e) {
                errors.put("form", "Não foi possível gravar o checklist: "
                        + ErrorMessages.friendly(LOGGER, TELA_CODIGO, "Gravar checklist do salão de festas", e));
            }
        }

        request.setAttribute("errors", errors);
        request.setAttribute("checklist", c);
        forward(request, response);
    }

    /**
     * Icone do PDF (/checklist-salao/encerrar, id + lado): so para checklist ja gravado. Encerra o
     * bloco (exige todos os itens com OK ou observacao; o Depois exige o Antes encerrado e o Depois
     * gravado) e volta ao formulario, que baixa o PDF.
     */
    private void encerrar(HttpServletRequest request, HttpServletResponse response, String usuarioLogado, String lista)
            throws IOException {
        try {
            ChecklistSalao c = checklistDao.findById(Integer.parseInt(request.getParameter("id")));
            if (c == null) {
                response.sendRedirect(lista);
                return;
            }
            String form = request.getContextPath() + "/checklist-salao/form?id=" + c.getId();
            String lado = request.getParameter("lado");
            boolean ladoAntes = "antes".equals(lado);
            if (!ladoAntes && !"depois".equals(lado)) {
                response.sendRedirect(form);
                return;
            }
            boolean pode = ladoAntes
                    ? c.isAntesCompleto() && c.getHora() != null
                    : c.isAntesEncerrado() && c.getDataDepois() != null && c.getHoraDepois() != null && c.isDepoisCompleto();
            if (!pode) {
                response.sendRedirect(form + "&erroEncerrar=" + lado);
                return;
            }
            checklistDao.marcarEncerrado(c.getId(), ladoAntes);
            operacaoLogDao.registrar(usuarioLogado, TELA_LOG, "Encerrar " + (ladoAntes ? "Antes" : "Depois")
                    + " do checklist do salão de festas: " + DateFormatUtil.formatar(c.getData()) + " - unidade "
                    + c.getUnidadeCodigo() + " - " + c.getCondomino(), "checklist-salao:" + c.getId());
            response.sendRedirect(form + "&pdf=" + lado);
        } catch (NumberFormatException | SQLException e) {
            ErrorMessages.logErro(LOGGER, TELA_CODIGO, "Encerrar checklist do salão de festas", e);
            response.sendRedirect(lista);
        }
    }

    /** Algo do bloco Antes (cabecalho ou itens) mudou em relacao ao gravado? */
    private static boolean mudouAntes(ChecklistSalao a, ChecklistSalao b) {
        if (!Objects.equals(a.getData(), b.getData()) || !Objects.equals(a.getHora(), b.getHora())
                || !Objects.equals(a.getCondomino(), b.getCondomino()) || a.getUnidadeChave() != b.getUnidadeChave()) {
            return true;
        }
        for (int k = 0; k < a.getItens().size() && k < b.getItens().size(); k++) {
            ChecklistSalaoItem x = a.getItens().get(k);
            ChecklistSalaoItem y = b.getItens().get(k);
            if (x.isAntes() != y.isAntes() || !Objects.equals(x.getAntesObs(), y.getAntesObs())) {
                return true;
            }
        }
        return false;
    }

    /** Algo do bloco Depois (cabecalho ou itens) mudou em relacao ao gravado? */
    private static boolean mudouDepois(ChecklistSalao a, ChecklistSalao b) {
        if (!Objects.equals(a.getDataDepois(), b.getDataDepois()) || !Objects.equals(a.getHoraDepois(), b.getHoraDepois())
                || !Objects.equals(a.getCondominoDepois(), b.getCondominoDepois())) {
            return true;
        }
        for (int k = 0; k < a.getItens().size() && k < b.getItens().size(); k++) {
            ChecklistSalaoItem x = a.getItens().get(k);
            ChecklistSalaoItem y = b.getItens().get(k);
            if (x.isDepois() != y.isDepois() || !Objects.equals(x.getDepoisObs(), y.getDepoisObs())) {
                return true;
            }
        }
        return false;
    }

    private void excluir(HttpServletRequest request, HttpServletResponse response, String usuarioLogado, String lista)
            throws IOException {
        try {
            ChecklistSalao c = checklistDao.findById(Integer.parseInt(request.getParameter("id")));
            if (c != null) {
                checklistDao.delete(c.getId());
                operacaoLogDao.registrar(usuarioLogado, TELA_LOG, "Excluir checklist do salão de festas: "
                        + DateFormatUtil.formatar(c.getData()) + " - unidade " + c.getUnidadeCodigo() + " - " + c.getCondomino(),
                        "checklist-salao:" + c.getId());
            }
            response.sendRedirect(lista + "?excluido=1");
        } catch (NumberFormatException | NullPointerException | SQLException e) {
            ErrorMessages.logErro(LOGGER, TELA_CODIGO, "Excluir checklist do salão de festas", e);
            response.sendRedirect(lista);
        }
    }

    /** Hora HH:mm do campo; null se vazia ou invalida. */
    private static LocalTime hora(String valor) {
        try {
            return valor == null || valor.trim().isEmpty() ? null : LocalTime.parse(valor.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Observacao: vazia vira null; corta no tamanho da coluna. */
    private static String obs(String valor) {
        if (ValidationUtil.isBlank(valor)) {
            return null;
        }
        String v = valor.trim();
        return v.length() > MAX_OBS ? v.substring(0, MAX_OBS) : v;
    }

    /** O que mudou no cabecalho e em cada item, para o log (campo: antes -> depois). */
    private static String descreverAlteracoes(ChecklistSalao antes, ChecklistSalao depois) {
        StringBuilder sb = new StringBuilder();
        mudou(sb, "Data", DateFormatUtil.formatar(antes.getData()), DateFormatUtil.formatar(depois.getData()));
        mudou(sb, "Condômino", antes.getCondomino(), depois.getCondomino());
        mudou(sb, "Unidade", antes.getUnidadeCodigo(), depois.getUnidadeCodigo());
        mudou(sb, "Hora", DateFormatUtil.formatarHora(antes.getHora()), DateFormatUtil.formatarHora(depois.getHora()));
        mudou(sb, "Data do depois", DateFormatUtil.formatar(antes.getDataDepois()), DateFormatUtil.formatar(depois.getDataDepois()));
        mudou(sb, "Hora do depois", DateFormatUtil.formatarHora(antes.getHoraDepois()), DateFormatUtil.formatarHora(depois.getHoraDepois()));
        mudou(sb, "Antes", antes.isAntesEncerrado() ? "Encerrado" : "Em andamento", depois.isAntesEncerrado() ? "Encerrado" : "Em andamento");
        mudou(sb, "Depois", antes.isDepoisEncerrado() ? "Encerrado" : "Em andamento", depois.isDepoisEncerrado() ? "Encerrado" : "Em andamento");
        mudou(sb, "Condômino do depois", antes.getCondominoDepois(), depois.getCondominoDepois());
        Map<Integer, ChecklistSalaoItem> anteriores = new HashMap<>();
        for (ChecklistSalaoItem i : antes.getItens()) {
            anteriores.put(i.getItemId(), i);
        }
        for (ChecklistSalaoItem i : depois.getItens()) {
            ChecklistSalaoItem a = anteriores.get(i.getItemId());
            if (a == null) {
                continue;
            }
            String nome = i.getDescricao();
            mudou(sb, nome + " (antes)", a.isAntes() ? "OK" : "-", i.isAntes() ? "OK" : "-");
            mudou(sb, nome + " (obs. antes)", a.getAntesObs(), i.getAntesObs());
            mudou(sb, nome + " (depois)", a.isDepois() ? "OK" : "-", i.isDepois() ? "OK" : "-");
            mudou(sb, nome + " (obs. depois)", a.getDepoisObs(), i.getDepoisObs());
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static void mudou(StringBuilder sb, String campo, String de, String para) {
        String a = de == null ? "" : de;
        String b = para == null ? "" : para;
        if (!a.equals(b)) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(campo).append(": ").append(a.isEmpty() ? "(vazio)" : a).append(" -> ").append(b.isEmpty() ? "(vazio)" : b);
        }
    }

    private void forward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Unidade> unidades;
        try {
            unidades = unidadeDao.listAll();
        } catch (SQLException e) {
            ErrorMessages.logErro(LOGGER, TELA_CODIGO, "Carregar unidades para o checklist", e);
            unidades = Collections.emptyList();
        }
        request.setAttribute("unidades", unidades);
        request.setAttribute("hoje", DateFormatUtil.hoje());
        request.setAttribute("agoraHora", DateFormatUtil.formatarHora(DateFormatUtil.agora().toLocalTime()));
        request.getRequestDispatcher("/WEB-INF/jsp/checklistSalaoForm.jsp").forward(request, response);
    }
}
