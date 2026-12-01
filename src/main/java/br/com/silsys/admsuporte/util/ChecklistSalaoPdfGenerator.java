package br.com.silsys.admsuporte.util;

import br.com.silsys.admsuporte.model.ChecklistSalao;
import br.com.silsys.admsuporte.model.ChecklistSalaoItem;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.OutputStream;
import java.util.Objects;

/**
 * PDF do checklist do salao de festas, no desenho da tela (checklistSalaoForm.jsp): so o Antes
 * (retrato) ou o Antes e o Depois lado a lado (paisagem). Cada bloco tem o titulo, o cabecalho
 * (data, hora, usuario, condomino, unidade, com o titulo acima de cada campo) e os itens (OK ou
 * observacao). Titulo e cabecalhos sao linhas de cabecalho da tabela: repetem em cada pagina.
 */
public final class ChecklistSalaoPdfGenerator {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, "Cp1252", true, 14);
    private static final Font BLOCO_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, "Cp1252", true, 13);
    private static final Font LABEL_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, "Cp1252", true, 9);
    private static final Font HEAD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, "Cp1252", true, 10);
    private static final Font TEXT_FONT = FontFactory.getFont(FontFactory.HELVETICA, "Cp1252", true, 10);
    private static final Font AVISO_FONT = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, "Cp1252", true, 9);
    /** Observacao do Depois diferente do Antes (item divergente). */
    private static final Font DIVERGENTE_FONT = FontFactory.getFont(FontFactory.HELVETICA, "Cp1252", true, 10, Font.NORMAL, new Color(200, 0, 0));
    private static final Color CINZA = new Color(235, 235, 235);

    private static final String AVISO_DANOS =
            "Os itens que tiverem observação em vermelho serão consertados e o custo do conserto irá no próximo condomínio.";
    private static final String AVISO_ENTREGA =
            "Esta tabela exibe as condições de entrega do salão para seu evento. Se discordar de algo, por favor, "
            + "retorne com a divergência. Se nada for retornado, esta será a base para a comparação após seu evento.";

    private static final float MARGEM = 24;
    private static final float PADDING = 4;
    /** Larguras relativas de um bloco: item, OK, observacao. */
    private static final float[] BLOCO = {44, 8, 48};
    private static final float ESPACO = 4;

    private ChecklistSalaoPdfGenerator() {
    }

    /** comDepois = false: so o Antes; true: Antes e Depois lado a lado. */
    public static void generate(String nomeCondominio, ChecklistSalao c, boolean comDepois, OutputStream out)
            throws DocumentException {
        Document document = new Document(comDepois ? PageSize.A4.rotate() : PageSize.A4, MARGEM, MARGEM, 20, 20);
        PdfWriter.getInstance(document, out);
        document.open();

        int lados = comDepois ? 2 : 1;
        float[] larguras = comDepois
                ? new float[] {BLOCO[0], BLOCO[1], BLOCO[2], ESPACO, BLOCO[0], BLOCO[1], BLOCO[2]}
                : BLOCO.clone();
        PdfPTable t = new PdfPTable(larguras);
        t.setWidthPercentage(100);

        // Titulo geral e o aviso (so no inicio, fonte menor em italico).
        String titulo = "Checklist salão de festas";
        if (nomeCondominio != null && !nomeCondominio.trim().isEmpty()) {
            titulo += " - " + nomeCondominio.trim();
        }
        Paragraph pTitulo = new Paragraph(titulo, TITLE_FONT);
        pTitulo.setSpacingAfter(2);
        document.add(pTitulo);
        // Aviso abaixo do titulo (fonte menor em italico): no Antes, as condicoes de entrega; no Depois, os danos.
        Paragraph aviso = new Paragraph(comDepois ? AVISO_DANOS : AVISO_ENTREGA, AVISO_FONT);
        aviso.setSpacingAfter(8);
        document.add(aviso);

        // Nome do bloco (Antes / Depois).
        for (int lado = 0; lado < lados; lado++) {
            if (lado == 1) {
                t.addCell(semBorda(new Phrase("")));
            }
            PdfPCell cel = semBorda(new Phrase(lado == 0 ? "Antes" : "Depois", BLOCO_FONT));
            cel.setColspan(3);
            cel.setPaddingBottom(4);
            t.addCell(cel);
        }

        // Cabecalho de cada bloco: data, usuario, condomino, unidade (titulo acima do campo).
        for (int lado = 0; lado < lados; lado++) {
            if (lado == 1) {
                t.addCell(semBorda(new Phrase("")));
            }
            boolean antes = lado == 0;
            PdfPCell cel = new PdfPCell(cabecalho(
                    antes ? c.getDataFormatada() : c.getDataDepoisFormatada(),
                    antes ? c.getHoraFormatada() : c.getHoraDepoisFormatada(),
                    antes ? c.getUsuario() : c.getUsuarioDepois(),
                    antes || c.getCondominoDepois() == null ? c.getCondomino() : c.getCondominoDepois(),
                    c.getUnidadeCodigo()));
            cel.setColspan(3);
            cel.setBorder(Rectangle.NO_BORDER);
            cel.setPaddingBottom(6);
            t.addCell(cel);
        }

        // Titulos das colunas.
        for (int lado = 0; lado < lados; lado++) {
            if (lado == 1) {
                t.addCell(semBorda(new Phrase("")));
            }
            t.addCell(cabecalhoColuna("Item", Element.ALIGN_LEFT));
            t.addCell(cabecalhoColuna("OK", Element.ALIGN_CENTER));
            t.addCell(cabecalhoColuna("Observação", Element.ALIGN_LEFT));
        }
        t.setHeaderRows(3);

        for (ChecklistSalaoItem i : c.getItens()) {
            for (int lado = 0; lado < lados; lado++) {
                if (lado == 1) {
                    t.addCell(semBorda(new Phrase("")));
                }
                boolean antes = lado == 0;
                boolean ok = antes ? i.isAntes() : i.isDepois();
                String obs = antes ? i.getAntesObs() : i.getDepoisObs();
                t.addCell(celula(i.getDescricao(), TEXT_FONT, Element.ALIGN_LEFT));
                t.addCell(celula(ok ? "OK" : "", HEAD_FONT, Element.ALIGN_CENTER));
                // No Depois, observacao de item divergente (diferente do Antes) sai em vermelho.
                boolean divergente = !antes && (i.isAntes() != i.isDepois() || !Objects.equals(i.getAntesObs(), i.getDepoisObs()));
                t.addCell(celula(obs, divergente ? DIVERGENTE_FONT : TEXT_FONT, Element.ALIGN_LEFT));
            }
        }

        document.add(t);
        document.close();
    }

    /** Tabela de 5 campos com o titulo acima de cada valor. */
    private static PdfPTable cabecalho(String data, String hora, String usuario, String condomino, String unidade)
            throws DocumentException {
        PdfPTable cab = new PdfPTable(new float[] {17, 11, 22, 36, 14});
        cab.setWidthPercentage(100);
        String[] titulos = {"Data", "Hora", "Usuário", "Condômino", "Unidade"};
        String[] valores = {data, hora, usuario, condomino, unidade};
        for (String titulo : titulos) {
            PdfPCell cel = semBorda(new Phrase(titulo, LABEL_FONT));
            cel.setPaddingBottom(1);
            cab.addCell(cel);
        }
        for (String valor : valores) {
            cab.addCell(celula(valor, TEXT_FONT, Element.ALIGN_LEFT));
        }
        return cab;
    }

    private static PdfPCell cabecalhoColuna(String texto, int alinhamento) {
        PdfPCell cel = celula(texto, HEAD_FONT, alinhamento);
        cel.setBackgroundColor(CINZA);
        return cel;
    }

    private static PdfPCell celula(String texto, Font fonte, int alinhamento) {
        PdfPCell cel = new PdfPCell(new Phrase(texto == null ? "" : texto, fonte));
        cel.setHorizontalAlignment(alinhamento);
        cel.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cel.setPadding(PADDING);
        cel.setMinimumHeight(18);
        return cel;
    }

    private static PdfPCell semBorda(Phrase frase) {
        PdfPCell cel = new PdfPCell(frase);
        cel.setBorder(Rectangle.NO_BORDER);
        cel.setPadding(0);
        return cel;
    }
}
