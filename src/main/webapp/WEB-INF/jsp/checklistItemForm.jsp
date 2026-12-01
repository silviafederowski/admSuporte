<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- readOnly vem de request (definido pelo MenuAutorizacaoFilter, tela "checklist-itens") --%>
<c:set var="dis" value="${readOnly ? 'disabled' : ''}" />
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Item de checklist - admSuporte</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=48">
</head>
<body>
<div class="page">
    <div class="card card-wide">
        <p class="condominio-nome" style="text-align:left;">${nomeCondominio}</p>
        <div class="toolbar">
            <h1 class="title" style="text-align:left;margin:0;">
                <c:choose>
                    <c:when test="${readOnly}">Consultar item de checklist</c:when>
                    <c:when test="${empty param.id}">Novo item de checklist</c:when>
                    <c:otherwise>Editar item de checklist</c:otherwise>
                </c:choose>
            </h1>
            <div class="toolbar-actions">
                <c:if test="${!readOnly}">
                    <button type="submit" form="checklistItemForm" class="menu-icon-link" title="Salvar" aria-label="Salvar">💾</button>
                </c:if>
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/checklist-itens" title="Cancelar" aria-label="Cancelar">↩️</a>
                <c:if test="${!readOnly && not empty param.id}">
                    <button type="submit" form="checklistItemExcluirForm" class="menu-icon-link" title="Excluir" aria-label="Excluir">🗑️</button>
                </c:if>
                <c:set var="logTela" value="Itens de checklist" />
                <c:set var="logRegistro" value="${empty param.id ? '' : 'checklist-item:'.concat(param.id)}" />
                <%@ include file="logsIcone.jspf" %>
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/menu" title="Voltar ao menu" aria-label="Voltar ao menu">🏠</a>
            </div>
        </div>

        <c:if test="${not empty errors.form}">
            <p class="form-error">${errors.form}</p>
        </c:if>

        <form id="checklistItemForm" method="post" action="${pageContext.request.contextPath}/checklist-itens/form">
            <input type="hidden" name="id" value="${param.id}">

            <div class="field-row">
                <div class="field">
                    <label for="userTypeId">Tipo usuário</label>
                    <select id="userTypeId" name="userTypeId" ${dis} required>
                        <option value="" ${item.userTypeId == 0 ? 'selected' : ''}>Selecione...</option>
                        <c:forEach var="t" items="${userTypes}">
                            <option value="${t.id}" ${item.userTypeId == t.id ? 'selected' : ''}>${t.name}</option>
                        </c:forEach>
                    </select>
                    <c:if test="${not empty errors.userTypeId}"><div class="field-error">${errors.userTypeId}</div></c:if>
                </div>
            </div>

            <%-- Escolhe uma das telas ja existentes nos itens (sem repeticao) ou "Nova tela..." para digitar. --%>
            <c:set var="telaExistente" value="false" />
            <c:forEach var="t" items="${telas}">
                <c:if test="${t == item.tela}"><c:set var="telaExistente" value="true" /></c:if>
            </c:forEach>
            <c:set var="telaNova" value="${!telaExistente}" />
            <div class="field-row">
                <div class="field">
                    <label for="telaOpcao">Tela</label>
                    <select id="telaOpcao" name="telaOpcao" ${dis} required onchange="alternarTelaNova()">
                        <c:forEach var="t" items="${telas}">
                            <option value="${t}" ${t == item.tela ? 'selected' : ''}>${t}</option>
                        </c:forEach>
                        <option value="__nova__" ${telaNova ? 'selected' : ''}>Nova tela...</option>
                    </select>
                    <c:if test="${not empty errors.tela}"><div class="field-error">${errors.tela}</div></c:if>
                </div>
                <div class="field" id="telaNovaCampo" style="${telaNova ? '' : 'display:none;'}">
                    <label for="telaNova">Nome da nova tela</label>
                    <input type="text" id="telaNova" name="telaNova" value="${telaNova ? item.tela : ''}" maxlength="30" autocomplete="off" ${dis}>
                </div>
            </div>

            <div class="field">
                <label for="descricao">Descrição</label>
                <input type="text" id="descricao" name="descricao" value="${item.descricao}" maxlength="255" ${dis} required>
                <c:if test="${not empty errors.descricao}"><div class="field-error">${errors.descricao}</div></c:if>
            </div>

            <%-- So os itens ativos entram nos checklists novos. --%>
            <div class="field">
                <label class="row-item" style="padding-left:0;">
                    <input type="checkbox" name="ativo" ${item.ativo ? 'checked' : ''} ${dis}>
                    <span>Ativo</span>
                </label>
            </div>
        </form>

        <c:if test="${!readOnly && not empty param.id}">
            <form id="checklistItemExcluirForm" method="post" action="${pageContext.request.contextPath}/checklist-itens/excluir"
                  onsubmit="return confirm('Excluir este item? Isso só é possível se ele ainda não foi usado em nenhum checklist.');">
                <input type="hidden" name="id" value="${param.id}">
            </form>
        </c:if>
    </div>
<script>
    function alternarTelaNova() {
        var nova = document.getElementById('telaOpcao').value === '__nova__';
        document.getElementById('telaNovaCampo').style.display = nova ? '' : 'none';
        document.getElementById('telaNova').required = nova;
    }
    alternarTelaNova();
</script>
</div>
</body>
</html>
