<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Acesso conferido no servlet (ChecklistSalaoServlet.podeAcessar). --%>
<c:set var="novo" value="${checklist.id == 0}" />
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
    <div class="card card-wide card-checklist">
        <p class="condominio-nome" style="text-align:left;">${nomeCondominio}</p>
        <div class="toolbar">
            <h1 class="title" style="text-align:left;margin:0;">
                ${novo ? 'Novo checklist salão de festas' : 'Checklist salão de festas'}
            </h1>
            <div class="toolbar-actions">
                <c:if test="${not empty checklist.itens}">
                    <button type="submit" form="checklistSalaoForm" class="menu-icon-link" title="Salvar" aria-label="Salvar">💾</button>
                </c:if>
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/checklist-salao" title="Cancelar" aria-label="Cancelar">↩️</a>
                <c:if test="${!novo}">
                    <button type="submit" form="checklistSalaoExcluirForm" class="menu-icon-link" title="Excluir" aria-label="Excluir">🗑️</button>
                </c:if>
                <c:set var="logTela" value="Checklist salão de festas" />
                <c:set var="logRegistro" value="${novo ? '' : 'checklist-salao:'.concat(checklist.id)}" />
                <%@ include file="logsIcone.jspf" %>
                <a class="menu-icon-link" href="${pageContext.request.contextPath}/menu" title="Voltar ao menu" aria-label="Voltar ao menu">🏠</a>
            </div>
        </div>

        <c:if test="${not empty infoMessage}">
            <p class="form-info">${infoMessage}</p>
        </c:if>
        <c:if test="${not empty formError}">
            <p class="form-error">${formError}</p>
        </c:if>
        <c:if test="${not empty errors.form}">
            <p class="form-error">${errors.form}</p>
        </c:if>

        <form id="checklistSalaoForm" method="post" action="${pageContext.request.contextPath}/checklist-salao/form">
            <c:if test="${!novo}"><input type="hidden" name="id" value="${checklist.id}"></c:if>

            <c:choose>
                <c:when test="${empty checklist.itens}">
                    <p class="empty-state">Nenhum item de checklist ativo com tela "salão de festas". Cadastre os itens em Itens de checklist.</p>
                </c:when>
                <c:otherwise>
                    <%-- Dois blocos: Antes e Depois, cada um com o cabecalho (data, hora, usuario, condomino,
                         unidade) e os itens. Em cada item vale OK ou observacao, nunca os dois. Cada bloco fica
                         "em andamento" ate o icone do PDF encerra-lo (so com tudo salvo); alterar e salvar o
                         bloco depois disso volta a "em andamento". O Depois so libera com o Antes encerrado. --%>
                    <div class="checklist-colunas checklist-salao">
                        <section id="blocoAntes" class="checklist-salao-bloco">
                            <div class="checklist-salao-cab">
                                <h2 class="checklist-salao-titulo">Antes
                                    <span class="badge ${checklist.antesEncerrado ? 'badge-resolvido' : 'badge-pendente'}">${checklist.antesEncerrado ? 'Encerrado' : 'Em andamento'}</span></h2>
                                <%-- Encerra o Antes e baixa o PDF so do Antes (so com o checklist salvo, sem alteracoes pendentes). --%>
                                <button type="button" class="menu-icon-link icone-pdf" onclick="encerrarComPdf('antes')"
                                        title="Encerrar o Antes e gerar o PDF" aria-label="Encerrar o Antes e gerar o PDF">🖨️</button>
                            </div>
                            <div class="checklist-salao-topo">
                                <div class="campo-topo">
                                    <label for="data">Data</label>
                                    <input type="date" id="data" name="data" value="${checklist.data}" required>
                                </div>
                                <div class="campo-topo">
                                    <label for="hora">Hora</label>
                                    <input type="time" id="hora" name="hora" value="${checklist.horaFormatada}" required>
                                </div>
                                <div class="campo-topo">
                                    <label for="usuario">Usuário</label>
                                    <input type="text" id="usuario" value="<c:out value='${checklist.usuario}' />" disabled>
                                </div>
                                <div class="campo-topo campo-topo-largo">
                                    <label for="condomino">Condômino</label>
                                    <input type="text" id="condomino" name="condomino" value="<c:out value='${checklist.condomino}' />"
                                           maxlength="255" required oninput="espelharCabecalho()">
                                </div>
                                <div class="campo-topo">
                                    <label for="unidadeChave">Unidade</label>
                                    <select id="unidadeChave" name="unidadeChave" required onchange="espelharCabecalho()">
                                        <option value="">Selecione...</option>
                                        <c:forEach var="u" items="${unidades}">
                                            <option value="${u.chave}" ${checklist.unidadeChave == u.chave ? 'selected' : ''}>${u.codigo}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>
                            <c:if test="${not empty errors.data}"><div class="field-error">${errors.data}</div></c:if>
                            <c:if test="${not empty errors.condomino}"><div class="field-error">${errors.condomino}</div></c:if>
                            <c:if test="${not empty errors.unidadeChave}"><div class="field-error">${errors.unidadeChave}</div></c:if>
                            <div class="table-wrap">
                                <table class="data-table">
                                    <thead>
                                    <tr>
                                        <th style="text-align:left;">Item</th>
                                        <th style="width:40px;">OK</th>
                                        <th style="text-align:left;min-width:140px;">Observação</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="i" items="${checklist.itens}">
                                        <tr class="linha-salao" data-lado="antes" data-item="${i.itemId}">
                                            <td style="text-align:left;"><c:out value="${i.descricao}" /></td>
                                            <td><input type="checkbox" name="antes_${i.itemId}" ${i.antes ? 'checked' : ''} aria-label="OK antes"></td>
                                            <td><input type="text" name="antesObs_${i.itemId}" maxlength="1000" style="width:100%;"
                                                       value="<c:out value='${i.antesObs}' />" aria-label="Observação antes"></td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </section>

                        <%-- Campos do Depois travados (pelo script) enquanto o Antes nao estiver encerrado. --%>
                        <section id="blocoDepois" class="checklist-salao-bloco">
                            <div class="checklist-salao-cab">
                                <h2 class="checklist-salao-titulo">Depois
                                    <span class="badge ${checklist.depoisEncerrado ? 'badge-resolvido' : 'badge-pendente'}">${checklist.depoisEncerrado ? 'Encerrado' : 'Em andamento'}</span></h2>
                                <%-- Encerra o Depois e baixa o PDF do Antes e do Depois lado a lado (so com tudo salvo). --%>
                                <button type="button" class="menu-icon-link icone-pdf" onclick="encerrarComPdf('depois')"
                                        title="Encerrar o Depois e gerar o PDF (Antes e Depois lado a lado)" aria-label="Encerrar o Depois e gerar o PDF">🖨️</button>
                            </div>
                            <div class="checklist-salao-topo">
                                <div class="campo-topo">
                                    <label for="dataDepois">Data</label>
                                    <input type="date" id="dataDepois" name="dataDepois"
                                           value="${empty checklist.dataDepois ? hoje : checklist.dataDepois}">
                                </div>
                                <div class="campo-topo">
                                    <label for="horaDepois">Hora</label>
                                    <input type="time" id="horaDepois" name="horaDepois"
                                           value="${empty checklist.horaDepois ? agoraHora : checklist.horaDepoisFormatada}">
                                </div>
                                <div class="campo-topo">
                                    <label for="usuarioDepois">Usuário</label>
                                    <input type="text" id="usuarioDepois" disabled
                                           value="<c:out value='${empty checklist.usuarioDepois ? sessionScope.userName : checklist.usuarioDepois}' />">
                                </div>
                                <div class="campo-topo campo-topo-largo">
                                    <label for="condominoDepois">Condômino</label>
                                    <%-- Editavel com o Antes encerrado; comeca com o condomino do Antes (copiado ate ser alterado aqui). --%>
                                    <input type="text" id="condominoDepois" name="condominoDepois" maxlength="255"
                                           value="<c:out value='${checklist.condominoDepois}' />" data-salvo="${not empty checklist.condominoDepois}">
                                </div>
                                <div class="campo-topo">
                                    <label for="unidadeDepois">Unidade</label>
                                    <input type="text" id="unidadeDepois" disabled>
                                </div>
                            </div>
                            <c:if test="${not empty errors.dataDepois}"><div class="field-error">${errors.dataDepois}</div></c:if>
                            <c:if test="${not empty errors.condominoDepois}"><div class="field-error">${errors.condominoDepois}</div></c:if>
                            <p id="avisoDepois" class="field-hint" hidden>O Depois libera quando o Antes for encerrado (ícone 🖨️ do Antes).</p>
                            <div class="table-wrap">
                                <table class="data-table">
                                    <thead>
                                    <tr>
                                        <th style="text-align:left;">Item</th>
                                        <th style="width:40px;">OK</th>
                                        <th style="text-align:left;min-width:140px;">Observação</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="i" items="${checklist.itens}">
                                        <tr class="linha-salao" data-lado="depois" data-item="${i.itemId}">
                                            <td style="text-align:left;"><c:out value="${i.descricao}" /></td>
                                            <td><input type="checkbox" name="depois_${i.itemId}" ${i.depois ? 'checked' : ''} aria-label="OK depois"></td>
                                            <td><input type="text" name="depoisObs_${i.itemId}" maxlength="1000" style="width:100%;"
                                                       value="<c:out value='${i.depoisObs}' />" aria-label="Observação depois"></td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </section>
                    </div>
                </c:otherwise>
            </c:choose>
        </form>

        <c:if test="${!novo}">
            <form id="checklistSalaoExcluirForm" method="post" action="${pageContext.request.contextPath}/checklist-salao/excluir"
                  onsubmit="return confirm('Excluir este checklist do salão de festas?');">
                <input type="hidden" name="id" value="${checklist.id}">
            </form>
            <%-- Icone do PDF: encerra o bloco (lado) e volta ao formulario, que baixa o PDF. --%>
            <form id="checklistSalaoEncerrarForm" method="post" action="${pageContext.request.contextPath}/checklist-salao/encerrar">
                <input type="hidden" name="id" value="${checklist.id}">
                <input type="hidden" name="lado" id="encerrarLado">
            </form>
        </c:if>
    </div>
</div>
<script>
    var ANTES_ENCERRADO = ${checklist.antesEncerrado};

    /* Copia a unidade do Antes para o Depois (so exibicao) e o condomino, enquanto o do Depois
       nao tiver sido gravado nem alterado a mao. */
    function espelharCabecalho() {
        var cond = document.getElementById('condomino');
        if (!cond) {
            return;
        }
        var sel = document.getElementById('unidadeChave');
        var condDepois = document.getElementById('condominoDepois');
        if (condDepois.getAttribute('data-salvo') !== 'true') {
            condDepois.value = cond.value;
        }
        document.getElementById('unidadeDepois').value = sel.value ? sel.options[sel.selectedIndex].text : '';
    }

    function linhaPreenchida(tr) {
        return tr.querySelector('input[type="checkbox"]').checked
            || tr.querySelector('input[type="text"]').value.trim() !== '';
    }

    /* Depois so libera com o Antes encerrado (todos os itens com OK ou observacao). */
    function atualizarDepois() {
        var bloco = document.getElementById('blocoDepois');
        if (!bloco) {
            return;
        }
        // Antes encerrado = PDF do Antes ja gerado (gravado no servidor); ate la o Depois fica travado.
        var encerrado = ANTES_ENCERRADO;
        bloco.classList.toggle('bloqueado', !encerrado);
        bloco.querySelectorAll('input:not([type="hidden"])').forEach(function (campo) {
            // Usuario e unidade do Depois sao sempre so exibicao.
            if (['usuarioDepois', 'unidadeDepois'].indexOf(campo.id) < 0) {
                campo.disabled = !encerrado;
            }
        });
        document.getElementById('avisoDepois').hidden = encerrado;
        // Com o Antes encerrado e o Depois vazio, as observacoes do Antes vao para o Depois (o operador
        // pode manter ou alterar); os itens OK nao: o operador precisa ticar cada um. Precisa ser salvo.
        if (encerrado && depoisVazio()) {
            var copiou = false;
            document.querySelectorAll('tr.linha-salao[data-lado="antes"]').forEach(function (tr) {
                copiou = copiarParaDepois(tr) || copiou;
            });
            if (copiou) {
                marcarSujo();
            }
        }
    }

    function depoisVazio() {
        var vazio = true;
        document.querySelectorAll('tr.linha-salao[data-lado="depois"]').forEach(function (tr) {
            vazio = vazio && !linhaPreenchida(tr);
        });
        return vazio;
    }

    /* Leva a observacao de uma linha do Antes para a mesma linha do Depois (so se houver observacao;
       item OK no Antes nao e copiado). Devolve true se copiou. */
    function copiarParaDepois(trAntes) {
        var trDepois = document.querySelector('tr.linha-salao[data-lado="depois"][data-item="' + trAntes.getAttribute('data-item') + '"]');
        var obsAntes = trAntes.querySelector('input[type="text"]').value;
        if (!trDepois || obsAntes.trim() === '') {
            return false;
        }
        var cb = trDepois.querySelector('input[type="checkbox"]');
        var obs = trDepois.querySelector('input[type="text"]');
        cb.checked = false;
        obs.value = obsAntes;
        obs.readOnly = false;
        return true;
    }

    /* Em cada linha: OK ou observacao. Marcar OK apaga e bloqueia a observacao; digitar uma
       observacao desmarca o OK. O servidor aplica a mesma regra ao gravar. */
    document.querySelectorAll('tr.linha-salao').forEach(function (tr) {
        var cb = tr.querySelector('input[type="checkbox"]');
        var obs = tr.querySelector('input[type="text"]');
        function aplicar() {
            if (cb.checked) {
                obs.value = '';
            }
            obs.readOnly = cb.checked;
        }
        // Alterar a observacao de um item do Antes altera tambem o mesmo item do Depois.
        var doAntes = tr.getAttribute('data-lado') === 'antes';
        cb.addEventListener('change', function () {
            aplicar();
            if (doAntes && ANTES_ENCERRADO) {
                copiarParaDepois(tr);
            }
            atualizarDepois();
        });
        obs.addEventListener('input', function () {
            if (obs.value.trim() !== '') {
                cb.checked = false;
            }
            obs.readOnly = false;
            if (doAntes && ANTES_ENCERRADO) {
                copiarParaDepois(tr);
            }
            atualizarDepois();
        });
        aplicar();
    });

    /* Alteracoes ainda nao salvas: enquanto houver, o PDF (que encerra o bloco) nao e liberado. */
    var SALVO = ${!novo};
    var DEPOIS_SALVO = ${not empty checklist.dataDepois};
    var sujo = false;
    function marcarSujo() {
        sujo = true;
        document.querySelectorAll('.icone-pdf').forEach(function (b) {
            b.classList.add('icone-pdf-pendente');
        });
    }
    var form = document.getElementById('checklistSalaoForm');
    form.addEventListener('input', marcarSujo);
    form.addEventListener('change', marcarSujo);

    function faltando(lado) {
        var nomes = [];
        document.querySelectorAll('tr.linha-salao[data-lado="' + lado + '"]').forEach(function (tr) {
            if (!linhaPreenchida(tr)) {
                nomes.push(tr.cells[0].textContent.trim());
            }
        });
        return nomes;
    }

    /* Icone do PDF: so com o checklist salvo e sem alteracoes pendentes; encerra o bloco e baixa o PDF.
       O servidor confere tudo de novo. */
    function encerrarComPdf(lado) {
        if (!SALVO || sujo) {
            alert('Salve o checklist (💾) antes de gerar o PDF.');
            return;
        }
        if (lado === 'depois' && !ANTES_ENCERRADO) {
            alert('Encerre o Antes (ícone 🖨️ do Antes) antes de encerrar o Depois.');
            return;
        }
        if (lado === 'depois' && !DEPOIS_SALVO) {
            alert('Preencha e salve o Depois (💾) antes de gerar o PDF.');
            return;
        }
        var falta = faltando(lado);
        if (falta.length) {
            alert('Para encerrar o ' + (lado === 'antes' ? 'Antes' : 'Depois')
                + ', todos os itens precisam ter OK ou observação. Faltam:\n- ' + falta.join('\n- '));
            return;
        }
        document.getElementById('encerrarLado').value = lado;
        document.getElementById('checklistSalaoEncerrarForm').submit();
    }

    // Alterado a mao no Depois: deixa de acompanhar o condomino do Antes.
    var campoCondDepois = document.getElementById('condominoDepois');
    if (campoCondDepois) {
        campoCondDepois.addEventListener('input', function () {
            campoCondDepois.setAttribute('data-salvo', 'true');
        });
    }

    espelharCabecalho();
    atualizarDepois();
    <c:if test="${not empty pdfLado}">
    // Veio do icone do PDF: o checklist ja foi gravado, agora baixa o PDF (a pagina continua aberta).
    // Tira o "pdf" do endereco, para recarregar a pagina nao baixar de novo.
    history.replaceState(null, '', '${pageContext.request.contextPath}/checklist-salao/form?id=${checklist.id}');
    window.location.href = '${pageContext.request.contextPath}/checklist-salao/pdf?id=${checklist.id}&lado=${pdfLado}';
    </c:if>
</script>
</body>
</html>
