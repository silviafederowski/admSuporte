<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Checklist salão de festas - admSuporte</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=58">
</head>
<body>
<div class="page">
    <div class="card card-wide">
        <p class="condominio-nome" style="text-align:left;">${nomeCondominio}</p>
        <div class="toolbar">
            <div>
                <h1 class="title" style="text-align:left;margin:0;">Checklist salão de festas</h1>
            </div>
            <div class="toolbar-actions">
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/checklist-salao/form" title="Novo checklist" aria-label="Novo checklist">➕</a>
                <c:set var="logTela" value="Checklist salão de festas" />
                <c:set var="logRegistro" value="" />
                <%@ include file="logsIcone.jspf" %>
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/menu" title="Voltar ao menu" aria-label="Voltar ao menu">🏠</a>
            </div>
        </div>
        <p class="subtitle">Clique em uma linha para ver os itens daquele checklist.</p>

        <c:if test="${not empty infoMessage}">
            <p class="form-info">${infoMessage}</p>
        </c:if>
        <c:if test="${not empty formError}">
            <p class="form-error">${formError}</p>
        </c:if>

        <c:choose>
            <c:when test="${empty checklists}">
                <p class="empty-state">Nenhum checklist do salão de festas feito ainda.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table lista-compacta" data-sortable>
                        <thead>
                        <tr>
                            <th>Data antes</th>
                            <th>Data depois</th>
                            <th title="Unidade">Unid.</th>
                            <th style="text-align:left;">Condômino</th>
                            <th>Usuário antes</th>
                            <th>Usuário depois</th>
                            <th title="Encerrado = PDF gerado pelo ícone do bloco">Antes</th>
                            <th title="Encerrado = PDF gerado pelo ícone do bloco">Depois</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${checklists}">
                            <tr class="clickable-row"
                                onclick="window.location='${pageContext.request.contextPath}/checklist-salao/form?id=${r.id}'">
                                <td class="sem-quebra">${r.dataFormatada}<br><span class="field-hint">${r.horaFormatada}</span></td>
                                <td class="sem-quebra"><c:choose><c:when test="${empty r.dataDepois}">-</c:when><c:otherwise>${r.dataDepoisFormatada}<br><span class="field-hint">${r.horaDepoisFormatada}</span></c:otherwise></c:choose></td>
                                <td>${r.unidadeCodigo}</td>
                                <td style="text-align:left;"><c:out value="${r.condomino}" /></td>
                                <td><c:out value="${r.usuario}" /></td>
                                <td><c:out value="${empty r.usuarioDepois ? '-' : r.usuarioDepois}" /></td>
                                <td><span class="badge ${r.antesEncerrado ? 'badge-resolvido' : 'badge-pendente'}">${r.antesEncerrado ? 'Encerrado' : 'Em andamento'}</span></td>
                                <td><span class="badge ${r.depoisEncerrado ? 'badge-resolvido' : 'badge-pendente'}">${r.depoisEncerrado ? 'Encerrado' : 'Em andamento'}</span></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/dataTable.js?v=9"></script>
</body>
</html>
