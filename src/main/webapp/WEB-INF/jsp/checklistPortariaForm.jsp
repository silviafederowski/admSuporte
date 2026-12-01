<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- readOnly vem de request (definido pelo MenuAutorizacaoFilter, tela "checklist-portaria").
     No checklist gravado, podeEditar (servlet) e false para o colega que so verifica e depois da
     verificacao, quando o checklist fica travado para todos. --%>
<c:set var="editavel" value="${!readOnly && (novo || podeEditar)}" />
<c:set var="dis" value="${editavel ? '' : 'disabled'}" />
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Checklist portaria - admSuporte</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=53">
</head>
<body>
<div class="page">
    <div class="card card-wide card-checklist">
        <p class="condominio-nome" style="text-align:left;">${nomeCondominio}</p>
        <div class="toolbar">
            <h1 class="title" style="text-align:left;margin:0;">
                <c:choose>
                    <c:when test="${novo}">Novo checklist portaria</c:when>
                    <c:when test="${modoValidacao}">Validar checklist portaria</c:when>
                    <c:when test="${readOnly}">Consultar checklist portaria</c:when>
                    <c:otherwise>Checklist portaria</c:otherwise>
                </c:choose>
            </h1>
            <div class="toolbar-actions">
                <c:if test="${editavel && not empty itens}">
                    <button type="submit" id="botaoSalvar" form="checklistForm" class="menu-icon-link" title="Salvar" aria-label="Salvar">💾</button>
                </c:if>
                <%-- Validacao (primeira ou alteracao por quem validou): salva pelo icone. --%>
                <c:if test="${modoValidacao && !readOnly}">
                    <button type="submit" form="validarForm" class="menu-icon-link" title="Salvar a validação" aria-label="Salvar a validação">💾</button>
                </c:if>
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/checklist-portaria" title="Cancelar" aria-label="Cancelar">↩️</a>
                <c:set var="logTela" value="Checklist portaria,Checklist" />
                <c:set var="logRegistro" value="${novo ? '' : 'checklist:'.concat(data).concat('|').concat(usuarioChecklist)}" />
                <%@ include file="logsIcone.jspf" %>
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/menu" title="Voltar ao menu" aria-label="Voltar ao menu">🏠</a>
            </div>
        </div>

        <c:if test="${not empty infoMessage}">
            <p class="form-info">${infoMessage}</p>
        </c:if>
        <c:if test="${not empty formError}">
            <p class="form-error">
                ${formError}
                <c:if test="${not empty dataExistente}">
                    <c:url var="urlDataExistente" value="/checklist-portaria/form">
                        <c:param name="data" value="${dataExistente}" />
                        <c:param name="usuario" value="${usuarioChecklist}" />
                    </c:url>
                    <br><a class="link" href="${urlDataExistente}">Abrir o checklist existente para alterar</a>
                </c:if>
            </p>
        </c:if>
        <c:if test="${novo}">
            <%-- Aviso imediato ao escolher uma data que ja tem checklist (ver script no fim). --%>
            <c:url var="urlChecklistUsuario" value="/checklist-portaria/form">
                <c:param name="usuario" value="${usuarioChecklist}" />
            </c:url>
            <p id="avisoDataExistente" class="form-error" hidden>
                Já existe um checklist seu nesta data. Não é possível incluir outro: altere o checklist que já existe.
                <br><a id="linkDataExistente" class="link" href="#">Abrir o checklist existente para alterar</a>
            </p>
        </c:if>

        <form id="checklistForm" method="post" action="${pageContext.request.contextPath}/checklist-portaria/form">
            <input type="hidden" name="modo" value="${novo ? 'novo' : 'editar'}">
            <%-- Estado do checklist quando a tela foi aberta: se mudar ate gravar, a gravacao e recusada. --%>
            <c:if test="${!novo}"><input type="hidden" name="impressao" value="${impressao}"></c:if>

            <%-- Uma linha: quem fez (data, hora, usuario) a esquerda; status e validacao a direita.
                 Os campos da validacao pertencem ao formulario "validarForm" (atributo form), fora deste. --%>
            <div class="checklist-topo">
                <div class="checklist-topo-lado">
                    <label for="data">Data</label>
                    <c:choose>
                        <c:when test="${novo}">
                            <input type="date" id="data" name="data" value="${data}" class="topo-data" ${dis} required>
                        </c:when>
                        <c:otherwise>
                            <input type="hidden" name="data" value="${data}">
                            <input type="text" id="data" value="${dataFormatada}" class="topo-curto" disabled>
                        </c:otherwise>
                    </c:choose>
                    <label for="hora">Hora</label>
                    <c:choose>
                        <c:when test="${novo}">
                            <input type="time" id="hora" name="hora" value="${hora}" class="topo-hora" ${dis} required>
                        </c:when>
                        <c:otherwise>
                            <input type="text" id="hora" value="${hora}" class="topo-curto" disabled>
                        </c:otherwise>
                    </c:choose>
                    <label for="usuario">Usuário</label>
                    <%-- So exibido: no checklist novo o servidor usa sempre o usuario logado. --%>
                    <input type="text" id="usuario" value="${usuarioChecklist}" class="topo-nome" disabled>
                    <c:if test="${!novo}"><input type="hidden" name="usuario" value="${usuarioChecklist}"></c:if>
                </div>

                <%-- Status e validacao. Status: o checklist e sempre "disponivel para validacao" (o autor
                     continua podendo alterar) ate alguem validar; ai vira "Validado" ou "Validado com
                     divergencia" e so quem validou altera a validacao. Quem valida e quando sao preenchidos
                     sozinhos (usuario logado e o momento do registro). --%>
                <div class="checklist-topo-lado checklist-topo-verificacao">
                    <label>Status</label>
                    <c:choose>
                        <c:when test="${novo || empty cabecalho}">
                            <span class="badge badge-prioridade-baixa">Disponível para validação</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge ${cabecalho.divergente ? 'badge-prioridade-alta' : (cabecalho.verificado ? 'badge-resolvido' : (cabecalho.status == 'disponivel' ? 'badge-prioridade-baixa' : 'badge-pendente'))}">${cabecalho.statusLabel}</span>
                        </c:otherwise>
                    </c:choose>
                    <c:choose>
                        <%-- Validacao (a primeira, ou a alteracao por quem validou). --%>
                        <c:when test="${modoValidacao}">
                            <span>Validação por <strong><c:out value="${sessionScope.userName}" /></strong>
                                <span class="field-hint" title="Data e hora gravadas no momento em que concluir">agora</span></span>
                            <input type="text" id="verificacaoObs" name="verificacaoObs" form="validarForm" maxlength="1000"
                                   class="topo-obs" placeholder="Observação geral (opcional)"
                                   value="<c:out value='${not empty verificacaoObsDigitada ? verificacaoObsDigitada : cabecalho.verificacaoObs}' />">
                        </c:when>
                        <c:when test="${!novo && cabecalho.verificado}">
                            <span>por <strong><c:out value="${cabecalho.verificadoPor}" /></strong> em ${cabecalho.verificadoEmFormatado}</span>
                            <c:if test="${not empty cabecalho.verificacaoObs}">
                                <input type="text" class="topo-obs" value="<c:out value='${cabecalho.verificacaoObs}' />"
                                       title="<c:out value='${cabecalho.verificacaoObs}' />" disabled>
                            </c:if>
                            <%-- Depois de validado, so quem validou altera a validacao. --%>
                            <c:if test="${podeVerificar && !readOnly}">
                                <c:url var="urlAlterarValidacao" value="/checklist-portaria/form">
                                    <c:param name="data" value="${data}" />
                                    <c:param name="usuario" value="${usuarioChecklist}" />
                                    <c:param name="validar" value="1" />
                                </c:url>
                                <a class="menu-icon-link" href="${urlAlterarValidacao}" title="Alterar a validação" aria-label="Alterar a validação">🔎</a>
                            </c:if>
                        </c:when>
                    </c:choose>
                </div>
            </div>

            <%-- Duas colunas: itens checaveis a esquerda; encomendas (quantidades e tabela) a direita.
                 Em tela estreita, uma embaixo da outra (ver .checklist-colunas no style.css). --%>
            <div class="checklist-colunas">
            <div class="checklist-col">
            <c:choose>
                <c:when test="${empty itens}">
                    <p class="empty-state">Não há itens de checklist para o seu tipo de usuário.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th style="width:40px;" title="Checado">OK</th>
                                <%-- Validacao item a item: so na tela de validacao e depois de validado. --%>
                                <c:set var="mostraValidacao" value="${!novo && (modoValidacao || cabecalho.verificado)}" />
                                <th style="text-align:left;">
                                    <c:choose>
                                        <c:when test="${modoValidacao}">Item <span class="field-hint">(clique em ✔ para concordar)</span></c:when>
                                        <c:otherwise>Item</c:otherwise>
                                    </c:choose>
                                </th>
                                <th style="text-align:left;min-width:150px;">Observação</th>
                                <c:if test="${!novo}"><th style="width:90px;">Alterado em</th></c:if>
                                <c:if test="${mostraValidacao}">
                                    <th style="text-align:left;min-width:150px;" title="Para discordar do item, escreva aqui o motivo">Discordância (motivo)</th>
                                </c:if>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="i" items="${itens}">
                                <%-- Clique na linha marca/desmarca, menos dentro da caixa ou da observacao;
                                     o evento "change" aplica a regra checado x observacao (script no fim). --%>
                                <tr class="linha-item" onclick="if (event.target.tagName !== 'INPUT' && event.target.tagName !== 'TEXTAREA') { var cb = this.querySelector('input[name=checado]'); if (!cb.disabled) { cb.checked = !cb.checked; cb.dispatchEvent(new Event('change')); } }"
                                    style="cursor:pointer;">
                                    <td>
                                        <%-- Checklist novo: valor e o item; existente: valor e a linha gravada. --%>
                                        <input type="checkbox" name="checado" value="${novo ? i.itemId : i.id}"
                                               style="width:18px;height:18px;accent-color:var(--primary);"
                                               ${i.checado ? 'checked' : ''} ${dis}>
                                    </td>
                                    <td style="text-align:left;">
                                        <%-- Validacao: icone de checagem ao lado do item (caixa "val" do formulario
                                             "validarForm"); ✅ confirmado, ⬜ a validar, ❌ nao confirmado. --%>
                                        <c:if test="${mostraValidacao}">
                                            <label class="val-icone ${!modoValidacao && i.validado != null && !i.validado ? 'val-recusado' : ''}"
                                                   title="${modoValidacao ? 'Clique para concordar com este item' : (i.validado ? 'Concordou na validação' : 'Discordou na validação')}">
                                                <input type="checkbox" name="val" value="${i.id}" form="validarForm"
                                                       ${i.validado ? 'checked' : ''} ${modoValidacao ? '' : 'disabled'}>
                                                <span aria-hidden="true"></span>
                                            </label>
                                        </c:if>
                                        <span class="item-descricao">${i.itemDescricao}</span>
                                    </td>
                                    <td style="text-align:left;">
                                        <textarea name="obs_${novo ? i.itemId : i.id}" rows="1" maxlength="1000"
                                                  placeholder="Observação (opcional)"
                                                  style="width:100%;min-height:0;resize:vertical;" ${dis}><c:out value="${i.observacao}" /></textarea>
                                    </td>
                                    <c:if test="${!novo}"><td>${empty i.alteradoEmFormatado ? '-' : i.alteradoEmFormatado}</td></c:if>
                                    <c:if test="${mostraValidacao}">
                                        <%-- Campo do formulario "validarForm" (atributo form); confirmado OU motivo. --%>
                                        <td style="text-align:left;">
                                            <textarea name="valobs_${i.id}" rows="1" maxlength="1000" form="validarForm"
                                                      placeholder="Para discordar, escreva o motivo"
                                                      style="width:100%;min-height:0;resize:vertical;"
                                                      ${modoValidacao ? '' : 'disabled'}><c:out value="${i.validacaoObs}" /></textarea>
                                        </td>
                                    </c:if>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
            </div>

            <div class="checklist-col">
                <%-- Rotulos e campos na mesma linha; ate 3 digitos. A soma fica em vermelho enquanto
                     for diferente das encomendas sem baixa no app (script no fim). --%>
                <%-- Uma linha so: "Encomendas - s/baixa no app [qtde] no estoque [soma]". --%>
                <%-- Na validacao, os campos sao do formulario "validarForm" (valEncomendas/valestoque_<chave>),
                     ja com os valores do checklist (data-original) para quem valida digitar por cima; o que
                     ficar diferente fica em vermelho, com a explicacao abaixo (script no fim). Depois de
                     validado, mostram os valores do checklist, em vermelho onde a recontagem divergiu. --%>
                <c:set var="mostraRecontagem" value="${!modoValidacao && temRecontagem}" />
                <div class="checklist-quantidades">
                    <strong>Encomendas -</strong>
                    <label for="encomendasSemBaixa">s/baixa no app</label>
                    <c:choose>
                        <c:when test="${modoValidacao}">
                            <input type="number" id="encomendasSemBaixa" name="valEncomendas" form="validarForm"
                                   min="0" max="999" step="1" inputmode="numeric" value="${valEncomendas}"
                                   data-original="${encomendas}" data-rotulo="encomendas s/baixa no app"
                                   class="campo-recontagem" placeholder="0" required>
                        </c:when>
                        <c:otherwise>
                            <c:set var="appDiverge" value="${mostraRecontagem && encomendas != valEncomendas}" />
                            <input type="number" id="encomendasSemBaixa" name="encomendasSemBaixa" min="0" max="999" step="1"
                                   inputmode="numeric" value="${encomendas}" placeholder="0" ${dis} required
                                   class="${appDiverge ? 'valor-divergente' : ''}"
                                   ${appDiverge ? 'title="Na validação: '.concat(valEncomendas).concat('"') : ''}>
                            <%-- Divergiu na validacao: o numero da validacao ao lado, em vermelho. --%>
                            <c:if test="${appDiverge}"><span class="valor-validacao" title="Na validação">${valEncomendas}</span></c:if>
                        </c:otherwise>
                    </c:choose>
                    <label for="somaEstoque" title="Soma das quantidades por unidade, abaixo">no estoque</label>
                    <input type="text" id="somaEstoque" value="0" readonly tabindex="-1"
                           title="Soma das quantidades por unidade, abaixo">
                    <c:if test="${mostraRecontagem && somaEstoqueChecklist != somaEstoqueValidacao}">
                        <span class="valor-validacao" title="Total na validação">${somaEstoqueValidacao}</span>
                    </c:if>
                </div>

                <%-- Encomendas em estoque por unidade: vazio = 0. Na validacao, unidade com encomenda no
                     checklist tem um ✔ ao lado: quem valida confirma (✔) ou altera a quantidade (obrigatorio);
                     unidade com zero nao precisa. --%>
                <div class="checklist-estoque-grade ${modoValidacao || mostraRecontagem ? 'validando' : ''}">
                    <c:forEach var="u" items="${unidades}">
                        <c:set var="chaveTexto">${u.chave}</c:set>
                        <label>
                            <span>${u.codigo}</span>
                            <c:choose>
                                <c:when test="${modoValidacao}">
                                    <input type="number" class="estoque-unidade campo-recontagem" name="valestoque_${u.chave}"
                                           form="validarForm" min="0" max="999" step="1" inputmode="numeric"
                                           value="${valEstoqueValores[chaveTexto]}" data-original="${estoqueValores[chaveTexto]}"
                                           data-rotulo="unidade ${u.codigo}" data-unidade="${u.codigo}" placeholder="0">
                                    <c:if test="${not empty estoqueValores[chaveTexto]}">
                                        <span class="val-icone unidade-conf" role="button" tabindex="0"
                                              title="Clique para confirmar a quantidade da unidade ${u.codigo}">
                                            <input type="checkbox" name="valconf" value="${u.chave}" form="validarForm" tabindex="-1"
                                                   ${valConfirmadas.contains(chaveTexto) ? 'checked' : ''}>
                                            <span aria-hidden="true"></span>
                                        </span>
                                    </c:if>
                                </c:when>
                                <c:otherwise>
                                    <c:set var="unidadeDiverge" value="${mostraRecontagem && estoqueValores[chaveTexto] != valEstoqueValores[chaveTexto]}" />
                                    <input type="number" class="estoque-unidade ${unidadeDiverge ? 'valor-divergente' : ''}" name="estoque_${u.chave}"
                                           min="0" max="999" step="1" inputmode="numeric" value="${estoqueValores[chaveTexto]}" placeholder="0" ${dis}
                                           ${unidadeDiverge ? 'title="Na validação: '.concat(empty valEstoqueValores[chaveTexto] ? '0' : valEstoqueValores[chaveTexto]).concat('"') : ''}>
                                    <c:if test="${unidadeDiverge}">
                                        <span class="valor-validacao" title="Na validação">${empty valEstoqueValores[chaveTexto] ? '0' : valEstoqueValores[chaveTexto]}</span>
                                    </c:if>
                                </c:otherwise>
                            </c:choose>
                        </label>
                    </c:forEach>
                </div>

                <%-- Diferencas entre o checklist e a recontagem da validacao. --%>
                <c:choose>
                    <c:when test="${modoValidacao}">
                        <p id="msgDivergencia" class="form-error msg-divergencia" hidden></p>
                    </c:when>
                    <c:when test="${mostraRecontagem && not empty divergenciasEncomendas}">
                        <p class="form-error msg-divergencia">
                            Recontagem da validação diferente do checklist (em vermelho; passe o mouse para ver o valor da validação):
                            <c:forEach var="d" items="${divergenciasEncomendas}"><br>- <c:out value="${d}" /></c:forEach>
                        </p>
                    </c:when>
                    <c:when test="${mostraRecontagem}">
                        <p class="form-info msg-divergencia">Recontagem da validação confere com o checklist.</p>
                    </c:when>
                </c:choose>
            </div>
            </div>
        </form>

        <%-- Formulario da validacao: os campos ficam no topo e nas linhas dos itens (atributo form="validarForm"). --%>
        <c:if test="${modoValidacao && !readOnly}">
            <%-- Confirmacao no envio: script no fim (avisa se vai ficar "Validado com divergência"). --%>
            <form id="validarForm" method="post" action="${pageContext.request.contextPath}/checklist-portaria/form">
                <input type="hidden" name="modo" value="validar">
                <input type="hidden" name="impressao" value="${impressao}">
                <input type="hidden" name="data" value="${data}">
                <input type="hidden" name="usuario" value="${usuarioChecklist}">
            </form>
        </c:if>
    </div>
</div>
<script>
    /* Soma das encomendas em estoque por unidade, ao lado das encomendas sem baixa no app;
       em vermelho enquanto as duas quantidades forem diferentes. */
    (function () {
        var campos = document.querySelectorAll('input.estoque-unidade');
        var soma = document.getElementById('somaEstoque');
        var app = document.getElementById('encomendasSemBaixa');
        function somar() {
            var total = 0;
            campos.forEach(function (c) {
                var n = parseInt(c.value, 10);
                var temEncomenda = !isNaN(n) && n > 0;
                if (temEncomenda) {
                    total += n;
                }
                // Unidade com encomenda: numero da unidade e quantidade em verde (zero/vazio volta ao normal).
                c.closest('label').classList.toggle('com-encomenda', temEncomenda);
            });
            soma.value = total;
            var noApp = parseInt(app.value, 10);
            soma.classList.toggle('estoque-diferente', isNaN(noApp) || noApp !== total);
        }
        campos.forEach(function (c) {
            c.addEventListener('input', somar);
        });
        app.addEventListener('input', somar);
        somar();
    })();
</script>
<c:if test="${modoValidacao}">
<script>
    /* Validacao: tambem so conclui com todos os itens confirmados ou com motivo (o servidor confere de novo). */
    document.getElementById('validarForm').addEventListener('submit', function (ev) {
        var faltando = [];
        document.querySelectorAll('tr.linha-item').forEach(function (tr) {
            var cb = tr.querySelector('input[name="val"]');
            var obs = tr.querySelector('textarea[name^="valobs_"]');
            if (cb && !cb.checked && (!obs || obs.value.trim() === '')) {
                faltando.push(tr.querySelector('.item-descricao').textContent.trim());
                tr.style.outline = '2px solid var(--error)';
            } else {
                tr.style.outline = '';
            }
        });
        if (faltando.length) {
            ev.preventDefault();
            ev.stopImmediatePropagation();
            alert('Em cada item, concorde (clique em ✔ ao lado do item) ou discorde escrevendo o motivo. Faltam:\n- '
                + faltando.join('\n- '));
        }
    }, true);
</script>
<script>
    /* Recontagem das encomendas: campo diferente do checklist fica em vermelho e a mensagem abaixo
       explica o que difere. Nao impede concluir: a validacao fica "Validado com divergência". */
    function divergenciasRecontagem() {
        var lista = [];
        document.querySelectorAll('input.campo-recontagem').forEach(function (c) {
            var original = parseInt(c.getAttribute('data-original'), 10) || 0;
            var atual = parseInt(c.value, 10) || 0;
            var difere = original !== atual;
            c.classList.toggle('valor-divergente', difere);
            c.title = difere ? 'No checklist: ' + original : '';
            if (difere) {
                lista.push(c.getAttribute('data-rotulo') + ': checklist ' + original + ', validação ' + atual);
            }
        });
        var msg = document.getElementById('msgDivergencia');
        msg.hidden = lista.length === 0;
        msg.innerHTML = '';
        if (lista.length) {
            msg.appendChild(document.createTextNode('Valores diferentes do checklist (em vermelho). Você pode concluir '
                + 'a validação mesmo assim; ela ficará como "Validado com divergência".'));
            lista.forEach(function (t) {
                msg.appendChild(document.createElement('br'));
                msg.appendChild(document.createTextNode('- ' + t));
            });
        }
        return lista;
    }
    /* Unidade com encomenda no checklist: o ✔ ao lado confirma a quantidade. Se a quantidade foi
       alterada, nao precisa confirmar (o ✔ some); voltando ao valor do checklist, ele reaparece. */
    function atualizarConfirmacoesUnidade() {
        document.querySelectorAll('.unidade-conf').forEach(function (icone) {
            var campo = icone.parentNode.querySelector('input.campo-recontagem');
            var original = parseInt(campo.getAttribute('data-original'), 10) || 0;
            var alterado = (parseInt(campo.value, 10) || 0) !== original;
            icone.style.visibility = alterado ? 'hidden' : '';
        });
    }
    document.querySelectorAll('.unidade-conf').forEach(function (icone) {
        var cb = icone.querySelector('input');
        function alternar(ev) {
            ev.preventDefault();
            ev.stopPropagation();
            cb.checked = !cb.checked;
            icone.closest('label').style.outline = '';
        }
        icone.addEventListener('click', alternar);
        icone.addEventListener('keydown', function (ev) {
            if (ev.key === ' ' || ev.key === 'Enter') {
                alternar(ev);
            }
        });
    });
    document.querySelectorAll('input.campo-recontagem').forEach(function (c) {
        c.addEventListener('input', function () {
            divergenciasRecontagem();
            atualizarConfirmacoesUnidade();
        });
    });
    divergenciasRecontagem();
    atualizarConfirmacoesUnidade();

    /* Confirmacao final: unidades com encomenda precisam de ✔ ou quantidade alterada; depois diz
       se vai ficar "Validado" ou "Validado com divergência" e por que. */
    document.getElementById('validarForm').addEventListener('submit', function (ev) {
        var faltandoUnidades = [];
        document.querySelectorAll('.unidade-conf').forEach(function (icone) {
            var label = icone.closest('label');
            var campo = label.querySelector('input.campo-recontagem');
            var original = parseInt(campo.getAttribute('data-original'), 10) || 0;
            var alterado = (parseInt(campo.value, 10) || 0) !== original;
            var falta = !alterado && !icone.querySelector('input').checked;
            label.style.outline = falta ? '2px solid var(--error)' : '';
            if (falta) {
                faltandoUnidades.push(campo.getAttribute('data-unidade'));
            }
        });
        if (faltandoUnidades.length) {
            ev.preventDefault();
            alert('Confirme (clique em ✔) ou altere a quantidade de encomendas de cada unidade que tem encomenda '
                + 'no checklist. Faltam as unidades: ' + faltandoUnidades.join(', '));
            return;
        }
        var motivos = divergenciasRecontagem();
        var naoConfirmados = document.querySelectorAll('input[name="val"]:not(:checked)').length;
        if (naoConfirmados) {
            motivos.unshift(naoConfirmados + ' item(ns) com discordância');
        }
        var texto = motivos.length
            ? 'A validação ficará como "Validado com divergência":\n- ' + motivos.join('\n- ')
            : 'Tudo confere: a validação ficará como "Validado".';
        texto += '\n\nDepois disso o checklist não poderá mais ser alterado (só você poderá alterar a validação). Concluir?';
        if (!confirm(texto)) {
            ev.preventDefault();
        }
    });
</script>
<script>
    /* Validacao: em cada item, confirmado OU motivo de nao confirmar (mesma regra do servidor). */
    document.querySelectorAll('tr.linha-item').forEach(function (tr) {
        var cb = tr.querySelector('input[name="val"]');
        var obs = tr.querySelector('textarea[name^="valobs_"]');
        if (!cb || !obs) {
            return;
        }
        function aplicar() {
            if (cb.checked) {
                obs.value = '';
            }
            obs.disabled = cb.checked;
        }
        cb.addEventListener('change', aplicar);
        obs.addEventListener('input', function () {
            if (obs.value.trim() !== '' && cb.checked) {
                cb.checked = false;
                aplicar();
            }
        });
        aplicar();
    });
</script>
</c:if>
<c:if test="${editavel}">
<script>
    /* So salva com todos os itens checados ou com observacao (o servidor confere de novo). */
    document.getElementById('checklistForm').addEventListener('submit', function (ev) {
        var faltando = [];
        document.querySelectorAll('tr.linha-item').forEach(function (tr) {
            var cb = tr.querySelector('input[name="checado"]');
            var obs = tr.querySelector('textarea[name^="obs_"]');
            if (cb && !cb.checked && (!obs || obs.value.trim() === '')) {
                faltando.push(tr.children[1].textContent.trim());
                tr.style.outline = '2px solid var(--error)';
            } else {
                tr.style.outline = '';
            }
        });
        if (faltando.length) {
            ev.preventDefault();
            alert('Todos os itens precisam estar checados ou com observação. Faltam:\n- ' + faltando.join('\n- '));
        }
    });
</script>
<script>
    /* Em cada linha: item checado nao tem observacao (apaga e bloqueia o campo); digitar uma
       observacao desfaz a checagem. O servidor aplica a mesma regra ao gravar. */
    document.querySelectorAll('tr.linha-item').forEach(function (tr) {
        var cb = tr.querySelector('input[name="checado"]');
        var obs = tr.querySelector('textarea');
        if (!cb || !obs) {
            return;
        }
        function aplicarChecado() {
            if (cb.checked) {
                obs.value = '';
            }
            obs.disabled = cb.checked;
            obs.placeholder = cb.checked ? 'Item checado: sem observação' : 'Observação (opcional)';
        }
        cb.addEventListener('change', aplicarChecado);
        obs.addEventListener('input', function () {
            if (obs.value.trim() !== '' && cb.checked) {
                cb.checked = false;
                aplicarChecado();
            }
        });
        aplicarChecado();
    });
</script>
</c:if>
<c:if test="${novo && !readOnly}">
<script>
    /* Ao marcar/desmarcar o primeiro item, data e hora ficam travadas. readOnly (e nao disabled),
       para que continuem sendo enviadas no formulario. */
    (function () {
        var data = document.getElementById('data');
        var hora = document.getElementById('hora');
        function travarDataHora() {
            data.readOnly = true;
            hora.readOnly = true;
            data.style.opacity = hora.style.opacity = '0.6';
        }
        document.querySelectorAll('input[name="checado"]').forEach(function (cb) {
            cb.addEventListener('change', travarDataHora);
        });
        // Clique na linha marca a caixa via script, o que nao dispara "change": trava tambem.
        document.querySelectorAll('#checklistForm tbody tr').forEach(function (tr) {
            tr.addEventListener('click', travarDataHora);
        });
    })();

    /* Data que ja tem checklist do usuario: avisa, mostra o link para o existente e bloqueia o salvar.
       O servidor confere de novo ao gravar. */
    (function () {
        var existentes = '${datasExistentes}'.split(',').filter(Boolean);
        var data = document.getElementById('data');
        var aviso = document.getElementById('avisoDataExistente');
        var link = document.getElementById('linkDataExistente');
        var salvar = document.getElementById('botaoSalvar');
        function conferirData() {
            var repetida = existentes.indexOf(data.value) !== -1;
            aviso.hidden = !repetida;
            link.href = '${urlChecklistUsuario}' + '&data=' + encodeURIComponent(data.value);
            if (salvar) {
                salvar.disabled = repetida;
                salvar.style.opacity = repetida ? '0.4' : '';
            }
        }
        data.addEventListener('change', conferirData);
        data.addEventListener('input', conferirData);
        conferirData();
    })();
</script>
</c:if>
</body>
</html>
