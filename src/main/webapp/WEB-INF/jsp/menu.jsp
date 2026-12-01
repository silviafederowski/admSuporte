<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Menu - admSuporte</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=48">
</head>
<body>
<div class="page">
    <div class="card card-wide menu-page">
        <p class="condominio-nome">${nomeCondominio}</p>
        <img class="logo" src="${pageContext.request.contextPath}/logo" alt="Logotipo">
        <h1 class="title">Bem-vindo, <span style="text-transform:capitalize;">${sessionScope.userType}</span> ${sessionScope.userName}!</h1>

        <c:if test="${not empty infoMessage}">
            <p class="form-info">${infoMessage}</p>
        </c:if>

        <div class="menu-grid">
            <c:if test="${telasPermitidas.contains('agenda')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/agenda">Agenda</a>
            </c:if>
            <%-- Autorizacoes: fixo no codigo, so para o nivel 0 (ver AutorizacaoMenuServlet) --%>
            <c:if test="${sessionScope.userNivel == 0}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/autorizacoes">Autorizações</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('checklist-itens')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/checklist-itens">Itens de checklist</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('checklist-portaria')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/checklist-portaria">Checklist portaria</a>
            </c:if>
            <%-- Checklist salao de festas: nivel 0 ou tipo de usuario dos itens da tela "salão de festas" (ver MenuServlet). --%>
            <c:if test="${telasPermitidas.contains('checklist-salao')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/checklist-salao">Checklist salão de festas</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('documento-condominio')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/documento-condominio">Dados do condomínio</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('documentos')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/procedimentos">Documentos</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('google-form')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/google-form">Formulário Google</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('fornecedores')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/fornecedores">Fornecedores</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('vagas')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/vagas">Histórico de vagas</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('operacoes')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/operacoes">Log de operações</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('prestadores')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/prestadores">Prestadores</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('produtos')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/produtos">Produtos</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('servicos')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/servicos">Serviços</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('sorteio-vagas')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/sorteio-vagas">Sorteio vagas</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('tipos-produtos')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/tipos-produtos">Tipos de produtos</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('tipos-usuario')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/tipos-usuario">Tipos de usuário</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('unidades')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/unidades">Unidades</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('usuarios')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/usuarios">Usuários</a>
            </c:if>
            <c:if test="${telasPermitidas.contains('veiculos')}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/veiculos">Veículos</a>
            </c:if>
        </div>

        <a class="btn btn-secondary menu-logout" href="${pageContext.request.contextPath}/logout">Sair</a>
    </div>
</div>
</body>
</html>
