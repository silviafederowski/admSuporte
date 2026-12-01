package br.com.silsys.admsuporte.servlet;

import br.com.silsys.admsuporte.dao.ChecklistSalaoDao;
import br.com.silsys.admsuporte.dao.UserDao;
import br.com.silsys.admsuporte.model.User;
import br.com.silsys.admsuporte.util.ErrorMessages;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Lista dos checklists do salao de festas. Acesso fixo no codigo (nao usa autorizacoes_menu):
 * nivel 0 ou usuario de um tipo que esteja em algum item ativo da tela "salão de festas"
 * (ver podeAcessar).
 */
public class ChecklistSalaoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ChecklistSalaoServlet.class.getName());
    static final String TELA_CODIGO = "checklist-salao";

    private final ChecklistSalaoDao checklistDao = new ChecklistSalaoDao();

    /** Usuario logado pode usar a tela? Lido do cadastro, para refletir uma troca de tipo na hora. */
    static boolean podeAcessar(HttpServletRequest request, UserDao userDao, ChecklistSalaoDao dao) throws SQLException {
        Object userId = request.getSession().getAttribute("userId");
        User user = userId instanceof Integer ? userDao.findById((Integer) userId) : null;
        return user != null && dao.podeAcessar(user.getUserTypeNivel(), user.getUserTypeId());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (!podeAcessar(request, new UserDao(), checklistDao)) {
                response.sendRedirect(request.getContextPath() + "/menu");
                return;
            }
            request.setAttribute("checklists", checklistDao.listAll());
        } catch (SQLException e) {
            request.setAttribute("formError", "Não foi possível carregar os checklists: "
                    + ErrorMessages.friendly(LOGGER, TELA_CODIGO, "Listar checklists do salão de festas", e));
        }
        if (request.getParameter("criado") != null) {
            request.setAttribute("infoMessage", "Checklist gravado com sucesso.");
        } else if (request.getParameter("atualizado") != null) {
            request.setAttribute("infoMessage", "Checklist atualizado com sucesso.");
        } else if (request.getParameter("excluido") != null) {
            request.setAttribute("infoMessage", "Checklist excluído com sucesso.");
        }
        request.getRequestDispatcher("/WEB-INF/jsp/checklistSalaoList.jsp").forward(request, response);
    }
}
