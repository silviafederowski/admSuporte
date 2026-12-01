package br.com.silsys.admsuporte.servlet;

import br.com.silsys.admsuporte.dao.ChecklistSalaoDao;
import br.com.silsys.admsuporte.dao.UserDao;
import br.com.silsys.admsuporte.model.ChecklistSalao;
import br.com.silsys.admsuporte.util.ChecklistSalaoPdfGenerator;
import br.com.silsys.admsuporte.util.ErrorMessages;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * PDF de um checklist do salao de festas ja gravado: /checklist-salao/pdf?id=..&lado=antes (so o
 * Antes) ou lado=depois (Antes e Depois lado a lado). Mesmo acesso da tela (ChecklistSalaoServlet.podeAcessar).
 */
public class ChecklistSalaoPdfServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ChecklistSalaoPdfServlet.class.getName());
    private static final DateTimeFormatter DATA_ARQUIVO = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ChecklistSalaoDao checklistDao = new ChecklistSalaoDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String lista = request.getContextPath() + "/checklist-salao";
        try {
            if (!ChecklistSalaoServlet.podeAcessar(request, userDao, checklistDao)) {
                response.sendRedirect(request.getContextPath() + "/menu");
                return;
            }
            ChecklistSalao c = checklistDao.findById(Integer.parseInt(request.getParameter("id")));
            if (c == null) {
                response.sendRedirect(lista);
                return;
            }
            boolean comDepois = "depois".equals(request.getParameter("lado"));

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            ChecklistSalaoPdfGenerator.generate((String) request.getAttribute("nomeCondominio"), c, comDepois, buffer);

            String unidade = c.getUnidadeCodigo() == null ? "" : c.getUnidadeCodigo().replaceAll("[^A-Za-z0-9_-]+", "");
            String fileName = "checklist-salao-" + (comDepois ? "depois" : "antes") + "-unidade-" + unidade
                    + "-" + (comDepois && c.getDataDepois() != null ? c.getDataDepois() : c.getData()).format(DATA_ARQUIVO) + ".pdf";
            response.setContentType("application/pdf");
            response.setContentLength(buffer.size());
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            buffer.writeTo(response.getOutputStream());
        } catch (Exception e) {
            ErrorMessages.logErro(LOGGER, ChecklistSalaoServlet.TELA_CODIGO, "Gerar PDF do checklist do salão de festas", e);
            response.sendRedirect(lista);
        }
    }
}
