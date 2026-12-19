package com.mycompany.sistemaintegramind.util.Utilitarios;

import com.mycompany.sistemaintegramind.Model.entidades.EvolucaoClinica;
import com.mycompany.sistemaintegramind.Model.entidades.Paciente;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

public class GerarPDFNotaClinica {

    //2026-12-18 Juliano: Configurações do documento
    private static final float MARGEM = 50;
    private static final float LARGURA_PAGINA = PDRectangle.A4.getWidth();
    private static final float ALTURA_PAGINA = PDRectangle.A4.getHeight();
    private static final float LIMITE_INFERIOR = 50;

    //2026-12-18 Juliano: Gerando o PDF da nota clínica
    public static String gerarPDF(EvolucaoClinica evolucao) throws Exception {

        if (evolucao == null || evolucao.getPaciente() == null) {
            throw new IllegalArgumentException(
                    "Evolução clínica ou paciente não informado."
            );
        }

        //2026-12-18 Juliano: Localizando a pasta do paciente
        File pastaPaciente = new File(
                "C:\\IntegraMIND\\Documentos\\Pacientes\\"
                + evolucao.getPaciente().getNome()
                + evolucao.getPaciente().getId()
        );

        if (!pastaPaciente.exists() && !pastaPaciente.mkdirs()) {
            throw new IOException(
                    "Não foi possível criar a pasta do paciente."
            );
        }

        //2026-12-18 Juliano: Criando pasta das notas clínicas
        File pastaNotasClinicas = new File(
                pastaPaciente,
                "NotasClinicas"
        );

        if (!pastaNotasClinicas.exists() && !pastaNotasClinicas.mkdirs()) {
            throw new IOException(
                    "Não foi possível criar a pasta das notas clínicas."
            );
        }

        //2026-12-18 Juliano: Definindo o arquivo PDF
        File arquivoPDF = new File(
                pastaNotasClinicas,
                "NotaClinica_" + evolucao.getId() + ".pdf"
        );

        //2026-12-18 Juliano: Carregando fontes Arial do Windows
        File arquivoFonteNormal = new File("C:\\Windows\\Fonts\\arial.ttf");
        File arquivoFonteNegrito = new File("C:\\Windows\\Fonts\\arialbd.ttf");

        if (!arquivoFonteNormal.exists() || !arquivoFonteNegrito.exists()) {
            throw new IOException(
                    "Não foi possível localizar as fontes Arial do Windows."
            );
        }

        //2026-12-18 Juliano: Criando documento PDF
        try (PDDocument documento = new PDDocument()) {

            PDType0Font fonteNormal = PDType0Font.load(
                    documento,
                    arquivoFonteNormal
            );

            PDType0Font fonteNegrito = PDType0Font.load(
                    documento,
                    arquivoFonteNegrito
            );

            //2026-12-18 Juliano: Gerenciador de páginas do PDF
            PaginasPDF paginas = new PaginasPDF(
                    documento,
                    fonteNormal,
                    fonteNegrito
            );

            //2026-12-18 Juliano: Título do documento
            paginas.adicionarTexto(
                    "NOTA CLÍNICA",
                    fonteNegrito,
                    20,
                    25
            );

            paginas.adicionarTexto(
                    "Número da nota: " + evolucao.getId(),
                    fonteNormal,
                    10,
                    25
            );

            paginas.adicionarLinha();

            //2026-12-18 Juliano: Dados do paciente
            paginas.adicionarTitulo(
                    "DADOS DO PACIENTE"
            );

            paginas.adicionarTexto(
                    "Paciente: " + textoSeguro(
                            evolucao.getPaciente().getNome()
                    ),
                    fonteNormal,
                    11,
                    18
            );

            paginas.adicionarTexto(
                    "Data: " + evolucao.getDataEvolucao(),
                    fonteNormal,
                    11,
                    18
            );

            paginas.adicionarTexto(
                    "Horário: " + evolucao.getHorario(),
                    fonteNormal,
                    11,
                    18
            );

            paginas.adicionarTexto(
                    "Tipo da nota: " + textoSeguro(
                            evolucao.getTiponotaclinica()
                    ),
                    fonteNormal,
                    11,
                    18
            );

            paginas.adicionarTexto(
                    "Profissional: " + textoSeguro(
                            evolucao.getNomeProfissional()
                    ),
                    fonteNormal,
                    11,
                    18
            );

            paginas.adicionarTexto(
                    "CRP: " + textoSeguro(
                            evolucao.getCrpProfissional()
                    ),
                    fonteNormal,
                    11,
                    18
            );

            paginas.adicionarEspaco(15);

            //2026-12-18 Juliano: Evolução da sessão
            paginas.adicionarTitulo(
                    "EVOLUÇÃO DA SESSÃO"
            );

            paginas.adicionarParagrafo(
                    evolucao.getEvolucaoSessao(),
                    fonteNormal,
                    11
            );

            paginas.adicionarEspaco(20);

            //2026-12-18 Juliano: Observações
            paginas.adicionarTitulo(
                    "OBSERVAÇÕES"
            );

            paginas.adicionarParagrafo(
                    evolucao.getObservacoes(),
                    fonteNormal,
                    11
            );

            //2026-12-18 Juliano: Finalizando a última página
            paginas.finalizar();

            //2026-12-18 Juliano: Salvando PDF
            documento.save(arquivoPDF);
        }

        return arquivoPDF.getAbsolutePath();
    }

    //2026-12-18 Juliano: Tratando valores nulos
    private static String textoSeguro(Object texto) {

        return texto != null ? texto.toString() : "";
    }

    //2026-12-18 Juliano: Gerenciador de páginas e textos do PDF
    private static class PaginasPDF {

        private final PDDocument documento;
        private final PDType0Font fonteNormal;
        private final PDType0Font fonteNegrito;

        private PDPage pagina;
        private PDPageContentStream conteudo;

        private float y;

        public PaginasPDF(
                PDDocument documento,
                PDType0Font fonteNormal,
                PDType0Font fonteNegrito) throws IOException {

            this.documento = documento;
            this.fonteNormal = fonteNormal;
            this.fonteNegrito = fonteNegrito;

            criarPagina();
        }

        //2026-12-18 Juliano: Criando novas páginas automaticamente
        private void criarPagina() throws IOException {

            if (conteudo != null) {
                conteudo.close();
            }

            pagina = new PDPage(PDRectangle.A4);

            documento.addPage(pagina);

            conteudo = new PDPageContentStream(
                    documento,
                    pagina
            );

            y = ALTURA_PAGINA - 50;
        }

        //2026-12-18 Juliano: Verificando espaço disponível
        private void verificarEspaco(float altura) throws IOException {

            if (y - altura < LIMITE_INFERIOR) {
                criarPagina();
            }
        }

        //2026-12-18 Juliano: Adicionando texto com quebra automática
        public void adicionarTexto(
                String texto,
                PDType0Font fonte,
                float tamanho,
                float espacamento) throws IOException {

            if (texto == null || texto.trim().isEmpty()) {
                return;
            }

            List<String> linhas = quebrarTexto(
                    texto,
                    fonte,
                    tamanho
            );

            for (String linha : linhas) {

                verificarEspaco(espacamento);

                conteudo.beginText();

                conteudo.setFont(fonte, tamanho);

                conteudo.newLineAtOffset(MARGEM, y);

                conteudo.showText(linha);

                conteudo.endText();

                y -= espacamento;
            }
        }

        //2026-12-18 Juliano: Adicionando títulos
        public void adicionarTitulo(String titulo) throws IOException {

            verificarEspaco(40);

            y -= 10;

            adicionarTexto(
                    titulo,
                    fonteNegrito,
                    12,
                    20
            );

            y -= 5;
        }

        //2026-12-18 Juliano: Adicionando parágrafos
        public void adicionarParagrafo(
                String texto,
                PDType0Font fonte,
                float tamanho) throws IOException {

            if (texto == null || texto.trim().isEmpty()) {
                return;
            }

            //2026-12-18 Juliano: Preservando os parágrafos originais
            String[] paragrafos = texto.replace("\r\n", "\n")
                    .replace("\r", "\n")
                    .split("\n", -1);

            for (String paragrafo : paragrafos) {

                if (paragrafo.trim().isEmpty()) {

                    y -= 12;

                    verificarEspaco(12);

                    continue;
                }

                adicionarTexto(
                        paragrafo,
                        fonte,
                        tamanho,
                        16
                );

                y -= 8;
            }
        }

        //2026-12-18 Juliano: Quebrando linhas conforme a largura da página
        private List<String> quebrarTexto(
                String texto,
                PDType0Font fonte,
                float tamanho) throws IOException {

            List<String> linhas = new ArrayList<>();

            String[] palavras = texto.trim().split("\\s+");

            StringBuilder linhaAtual = new StringBuilder();

            float larguraMaxima = LARGURA_PAGINA - (MARGEM * 2);

            for (String palavra : palavras) {

                String tentativa = linhaAtual.length() == 0
                        ? palavra
                        : linhaAtual + " " + palavra;

                float largura = fonte.getStringWidth(tentativa)
                        / 1000 * tamanho;

                if (largura <= larguraMaxima) {

                    linhaAtual.setLength(0);
                    linhaAtual.append(tentativa);

                } else {

                    if (linhaAtual.length() > 0) {

                        linhas.add(linhaAtual.toString());

                        linhaAtual.setLength(0);
                    }

                    //2026-12-18 Juliano: Tratando palavras muito extensas
                    if (fonte.getStringWidth(palavra) / 1000 * tamanho
                            > larguraMaxima) {

                        StringBuilder palavraAtual = new StringBuilder();

                        for (char caractere : palavra.toCharArray()) {

                            palavraAtual.append(caractere);

                            float larguraPalavra = fonte.getStringWidth(
                                    palavraAtual.toString()
                            ) / 1000 * tamanho;

                            if (larguraPalavra > larguraMaxima
                                    && palavraAtual.length() > 1) {

                                char ultimo = palavraAtual.charAt(
                                        palavraAtual.length() - 1
                                );

                                palavraAtual.deleteCharAt(
                                        palavraAtual.length() - 1
                                );

                                linhas.add(palavraAtual.toString());

                                palavraAtual.setLength(0);
                                palavraAtual.append(ultimo);
                            }
                        }

                        linhaAtual.append(palavraAtual);

                    } else {

                        linhaAtual.append(palavra);
                    }
                }
            }

            if (linhaAtual.length() > 0) {
                linhas.add(linhaAtual.toString());
            }

            return linhas;
        }

        //2026-12-18 Juliano: Adicionando separador visual
        public void adicionarLinha() throws IOException {

            y -= 15;

            verificarEspaco(10);

            conteudo.moveTo(MARGEM, y);

            conteudo.lineTo(
                    LARGURA_PAGINA - MARGEM,
                    y
            );

            conteudo.stroke();

            y -= 20;
        }

        //2026-12-18 Juliano: Adicionando espaçamento
        public void adicionarEspaco(float espaco) {

            y -= espaco;
        }

        //2026-12-18 Juliano: Finalizando o documento
        public void finalizar() throws IOException {

            if (conteudo != null) {
                conteudo.close();
                conteudo = null;
            }
        }
    }

    //2026-12-18 Juliano: Gerando PDF com todo o histórico clínico do paciente
    public static File gerarPDFHistorico(
             Paciente paciente,
            List<EvolucaoClinica> notas) throws IOException {

        File pastaPaciente = new File(
                "C:\\IntegraMIND\\Documentos\\Pacientes\\"
                + paciente.getNome() + paciente.getId()
                + "\\NotasClinicas\\");

        if (!pastaPaciente.exists()) {
            pastaPaciente.mkdirs();
        }

        File arquivoPDF = new File(
                pastaPaciente,
                "HistoricoClinico_" + paciente.getId() + ".pdf");

        try (PDDocument documento = new PDDocument()) {

            PDType0Font fonteNormal = PDType0Font.load(
                    documento,
                    new File("C:\\Windows\\Fonts\\arial.ttf"));

            PDType0Font fonteNegrito = PDType0Font.load(
                    documento,
                    new File("C:\\Windows\\Fonts\\arialbd.ttf"));

            PaginasPDF paginas = new PaginasPDF(
                    documento, fonteNormal, fonteNegrito);

            //2026-12-18 Juliano: Cabeçalho do histórico clínico
            paginas.adicionarTitulo("HISTÓRICO CLÍNICO DO PACIENTE");

            paginas.adicionarEspaco(10);

            paginas.adicionarTexto(
                    "Paciente: " + paciente.getNome(),
                    fonteNegrito, 12, 18);

            paginas.adicionarTexto(
                    "Código do paciente: " + paciente.getId(),
                    fonteNormal, 11, 16);

            paginas.adicionarTexto(
                    "Total de notas clínicas: " + notas.size(),
                    fonteNormal, 11, 16);

            paginas.adicionarEspaco(10);
            paginas.adicionarLinha();

            //2026-12-18 Juliano: Percorrendo todas as notas clínicas
            for (EvolucaoClinica nota : notas) {

                paginas.adicionarEspaco(15);

                paginas.adicionarTexto(
                        "NOTA CLÍNICA Nº " + nota.getId(),
                        fonteNegrito, 13, 20);

                paginas.adicionarTexto(
                        "Data: " + textoSeguro(nota.getDataEvolucao()),
                        fonteNormal, 11, 16);

                paginas.adicionarTexto(
                        "Horário: " + textoSeguro(nota.getHorario()),
                        fonteNormal, 11, 16);

                paginas.adicionarTexto(
                        "Tipo: " + textoSeguro(nota.getTiponotaclinica()),
                        fonteNormal, 11, 16);

                paginas.adicionarTexto(
                        "Status: " + textoSeguro(nota.getStatusnotaclinica()),
                        fonteNormal, 11, 16);

                paginas.adicionarTexto(
                        "Profissional: " + textoSeguro(nota.getNomeProfissional()),
                        fonteNormal, 11, 16);

                paginas.adicionarTexto(
                        "CRP: " + textoSeguro(nota.getCrpProfissional()),
                        fonteNormal, 11, 16);

                paginas.adicionarEspaco(8);

                paginas.adicionarTexto(
                        "Evolução da sessão:",
                        fonteNegrito, 11, 16);

                paginas.adicionarParagrafo(
                        textoSeguro(nota.getEvolucaoSessao()),
                        fonteNormal, 11);

                paginas.adicionarEspaco(8);

                paginas.adicionarTexto(
                        "Observações:",
                        fonteNegrito, 11, 16);

                paginas.adicionarParagrafo(
                        textoSeguro(nota.getObservacoes()),
                        fonteNormal, 11);

                paginas.adicionarEspaco(10);
                paginas.adicionarLinha();
            }

            //2026-12-18 Juliano: Finalizando e salvando o documento
            paginas.finalizar();

            documento.save(arquivoPDF);
        }

        return arquivoPDF;
    }
}
