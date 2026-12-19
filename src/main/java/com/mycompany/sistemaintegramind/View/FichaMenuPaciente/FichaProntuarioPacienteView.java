/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.sistemaintegramind.View.FichaMenuPaciente;

import com.mycompany.sistemaintegramind.Model.dao.FichaProntuarioPacienteFiltro;
import com.mycompany.sistemaintegramind.Model.dao.impl.AgendamentoJPA;
import com.mycompany.sistemaintegramind.Model.dao.impl.AudioEvolucaoClinicaJPA;
import com.mycompany.sistemaintegramind.Model.dao.impl.EvolucaoClinicaJPA;
import com.mycompany.sistemaintegramind.Model.dao.impl.InativarNotaClinicaJPA;
import com.mycompany.sistemaintegramind.Model.dao.impl.PacienteJPA;
import com.mycompany.sistemaintegramind.Model.dao.impl.RetificarNotaClinicaJPA;
import com.mycompany.sistemaintegramind.Model.entidades.Agendamento;
import com.mycompany.sistemaintegramind.Model.entidades.AudioEvolucaoClinica;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusNotaClinica;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.TipoNotaClinica;
import com.mycompany.sistemaintegramind.Model.entidades.EvolucaoClinica;
import com.mycompany.sistemaintegramind.Model.entidades.InativarNotaClinica;
import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.Model.entidades.RetificarNotaClinica;
import com.mycompany.sistemaintegramind.util.Utilitarios.AtualizarHeaderFichaPaciente;
import com.mycompany.sistemaintegramind.util.Utilitarios.GerarPDFNotaClinica;
import com.mycompany.sistemaintegramind.util.Utilitarios.GravadorAudio;
import com.mycompany.sistemaintegramind.util.Utilitarios.TelasUtil.FichaProntuarioDesignUtil;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class FichaProntuarioPacienteView extends javax.swing.JPanel {

    private AgendamentoJPA agendamentojpa = new AgendamentoJPA();
    private Paciente paciente;
    private Agendamento agendamentoDoDiaDoPaciente;
    private EvolucaoClinica notaOriginal;
    private java.awt.Window janelaPai = javax.swing.SwingUtilities.getWindowAncestor(this);
    private RetificarNotaClinica retificacaoPendente;
    private boolean retificacaoEmAndamento = false;
    private InativarNotaClinicaJPA inativacaoJPA = new InativarNotaClinicaJPA();
    private GravadorAudio gravadorAudio = new GravadorAudio();

    public FichaProntuarioPacienteView() {
        initComponents();
        aplicarDesignTela();
    }

    public FichaProntuarioPacienteView(Paciente paciente) {
        this.paciente = paciente;
        initComponents();
        //2026-12-15 Juliano: Definindo paciente selecionado no cabeçalho
        seletorPacienteHeader.setPacienteSelecionado(this.paciente);

        //2026-12-15 Juliano: Carregando pacientes ativos na lista suspensa
        PacienteJPA pacienteJPA = new PacienteJPA();

        //2026-12-15 Juliano: Listando todos os pacientes na lista suspensa
        seletorPacienteHeader.setListaPacientes(pacienteJPA.listarPacientes());

        //seletorPacienteHeader.setPacienteSelecionado(this.paciente);
        aplicarDesignTela();
        txtPesquisarNotaClinicaPelaEvolucao.putClientProperty("JTextField.placeholderText", "Pesquisar...");

        //2026-10-29 Juliano: Campos apenas para  visualização
        txtDataAgendamento.setEditable(false);
        txtDataAgendamento.setOpaque(false);
        txtDataAgendamento.setForeground(new java.awt.Color(30, 41, 59));
        txtHorario.setEditable(false);
        txtHorario.setOpaque(false);
        txtHorario.setForeground(new java.awt.Color(30, 41, 59));

        cmbListarNotaClinica.setModel(new DefaultComboBoxModel<>(TipoNotaClinica.values()));

        //2026-10-02 Juliano: Organização dos futuros cards que serão adicionados
        pnlListaEvolucoes.setLayout(new BoxLayout(pnlListaEvolucoes, BoxLayout.Y_AXIS));

        carregarProntuarioPaciente(paciente);

        pnlListaEvolucoes.revalidate();
        pnlListaEvolucoes.repaint();
        String dataFormatada = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        txtDataAgendamento.setText(dataFormatada);
        LocalTime horarioAtual = LocalTime.now();

        String horarioFormatado = horarioAtual.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        txtHorario.setText(horarioFormatado);

    }

    private void aplicarDesignTela() {
        FichaProntuarioDesignUtil.aplicarDesignTela(
                containerNovaEvolucao,
                containerHistoricoNotas,
                containerDataAgendamento,
                txtDataAgendamento,
                iconeCalendarioData,
                containerHorario,
                txtHorario,
                iconeRelogioHorario,
                containerBarraPesquisa,
                txtPesquisarNotaClinicaPelaEvolucao,
                iconeHeaderHistorico,
                scrListaEvolucoes,
                pnlListaEvolucoes,
                jScrollPane1,
                txtEvolucaoSessao,
                jScrollPane2,
                txtObservacao,
                cmbListarNotaClinica,
                btnBuscarNotaClinica,
                btnLimparPesquisa,
                btnGravarAudioEvolucaoClinicaPaciente,
                btnLimparEvolucao,
                btnSalvarEvolucao,
                txtNomeProfissional,
                txtCrpProfissional,
                btnImprimirHistoricoNotas
        );

        //2026-12-08 Guilherme: Gancho centralizado para o botão de impressão geral do histórico de notas
        configurarAcaoImprimirHistorico(btnImprimirHistoricoNotas, paciente);
    }

    /**
     * Retorna a referência do botão de impressora ao lado da barra de pesquisa
     * para implementação futura da funcionalidade de impressão.
     */
    public javax.swing.JButton getBtnImprimirHistoricoNotas() {
        return btnImprimirHistoricoNotas;
    }

    //2026-12-08 Guilherme: Ponto de extensão para implementar a impressão geral de todas as notas clínicas do paciente
    //2026-12-19 Juliano: Gerando e abrindo o PDF de todas as notas clínicas do paciente
    protected void configurarAcaoImprimirHistorico(
            javax.swing.JButton btnImprimir, Paciente pacienteAtual) {

        btnImprimir.addActionListener(e -> {

            try {

                //2026-12-19 Juliano: Verificando o paciente selecionado
                if (paciente == null || paciente.getId() == null) {
                    return;
                }

                EvolucaoClinicaJPA evolucaoJPA = new EvolucaoClinicaJPA();

                //2026-12-19 Juliano: Buscando todas as notas do paciente atual
                List<EvolucaoClinica> notas  = evolucaoJPA.listarEvolucoesPorPaciente(paciente.getId());

                //2026-12-19 Juliano: Filtrando somente as notas clínicas ativas para impressão
                notas = notas.stream().filter(nota -> nota.getStatusnotaclinica() == StatusNotaClinica.ATIVA).collect(Collectors.toList());

                if (notas.isEmpty()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Este paciente não possui notas clínicas.",
                            "Histórico clínico",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    return;
                }

                //2026-12-19 Juliano: Gerando o PDF do histórico clínico
                File arquivoPDF = GerarPDFNotaClinica.gerarPDFHistorico(
                        paciente,
                        notas
                );

                //2026-12-19 Juliano: Abrindo o PDF automaticamente
                Desktop.getDesktop().open(arquivoPDF);

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível gerar ou abrir o PDF do histórico clínico.\n"
                        + ex.getMessage(),
                        "Erro ao gerar PDF",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        });
    }

    //2026-12-08 Guilherme: Ponto de extensão para implementar a ação "Duplicar nota" no menu de três pontinhos
    //2026-12-18 Juliano: Configurando a ação de duplicar nota
    protected void configurarAcaoDuplicarNota(JMenuItem itemDuplicar, EvolucaoClinica evolucao) {

        itemDuplicar.addActionListener(e -> {

            //2026-12-18 Juliano: Copiando os dados da nota selecionada
            txtEvolucaoSessao.setText(evolucao.getEvolucaoSessao());

            txtObservacao.setText(evolucao.getObservacoes());

            txtNomeProfissional.setText(
                    evolucao.getNomeProfissional() != null
                    ? evolucao.getNomeProfissional() : ""
            );

            txtCrpProfissional.setText(
                    evolucao.getCrpProfissional() != null
                    ? evolucao.getCrpProfissional() : ""
            );

            cmbListarNotaClinica.setSelectedItem(evolucao.getTiponotaclinica());

            JOptionPane.showMessageDialog(
                    this,
                    "Dados copiados com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });
    }

//2026-12-18 Juliano: Configurando a geração do PDF da nota clínica
    protected void configurarAcaoImprimirNota(JMenuItem itemImprimirNota, EvolucaoClinica evolucao) {

        itemImprimirNota.addActionListener(e -> {

            try {

                //2026-12-18 Juliano: Gerando PDF da nota selecionada
                String caminhoPDF = GerarPDFNotaClinica.gerarPDF(evolucao);

                //2026-12-18 Juliano: Abrindo o PDF gerado automaticamente
                File arquivoPDF = new File(caminhoPDF);

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(arquivoPDF);
                }

                JOptionPane.showMessageDialog(
                        this,
                        "PDF da nota clínica gerado com sucesso!\n\n"
                        + "Local do arquivo:\n" + caminhoPDF,
                        "PDF gerado",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível gerar o PDF da nota clínica.\n"
                        + ex.getMessage(),
                        "Erro ao gerar PDF",
                        JOptionPane.ERROR_MESSAGE
                );

                ex.printStackTrace();
            }
        });
    }

    //2026-12-08 Guilherme: Ponto centralizado para alterar o comportamento da retificação no menu de três pontinhos
    protected void configurarAcaoRetificarNota(JButton btnRetificar, java.awt.Window janelaPai, EvolucaoClinica desabilitarNotaClinica) {
        btnRetificar.addActionListener(e -> {
            RetificarNotaClinicaView tela = new RetificarNotaClinicaView(janelaPai, desabilitarNotaClinica);

            tela.setLocationRelativeTo(janelaPai);
            tela.setVisible(true);

            // Verifica se o usuário confirmou a retificação
            if (tela.isRetificarNota()) {

                // Guarda o objeto da retificação
                retificacaoPendente = tela.getRetificarnota();

                // Recupera a nota clínica original
                notaOriginal = retificacaoPendente.getNotaOriginal();

                //2026-10-28 Juliano: Salvando a retificação indica que uma retificação está em andamento.
                retificacaoEmAndamento = true;

                //2026-10-28 Juliano: Copia o conteúdo da nota original para a nova evolução
                txtEvolucaoSessao.setText(notaOriginal.getEvolucaoSessao());

                txtObservacao.setText(notaOriginal.getObservacoes());

                txtNomeProfissional.setText(notaOriginal.getNomeProfissional() != null ? notaOriginal.getNomeProfissional() : "");

                txtCrpProfissional.setText(notaOriginal.getCrpProfissional() != null ? notaOriginal.getCrpProfissional() : "");

                //2026-10-28 Juliano: Copia o tipo da nota original
                cmbListarNotaClinica.setSelectedItem(notaOriginal.getTiponotaclinica());

                JOptionPane.showMessageDialog(
                        this,
                        "Os dados da nota clínica original foram carregados "
                        + "para edição. Revise as informações e salve a nova nota.",
                        "Retificação de Nota Clínica",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlCabecalho = new javax.swing.JPanel();
        circularIconHeader = new com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel();
        lblTituloPagina = new javax.swing.JLabel();
        lblSubtituloPagina = new javax.swing.JLabel();
        seletorPacienteHeader = new com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader();
        containerNovaEvolucao = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        jLabel5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        containerDataAgendamento = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        txtDataAgendamento = new javax.swing.JTextField();
        iconeCalendarioData = new com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel();
        containerHorario = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        txtHorario = new javax.swing.JTextField();
        iconeRelogioHorario = new com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel();
        cmbListarNotaClinica = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        btnGravarAudioEvolucaoClinicaPaciente = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtEvolucaoSessao = new javax.swing.JTextArea();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtObservacao = new javax.swing.JTextArea();
        lblNomeProfissional = new javax.swing.JLabel();
        txtNomeProfissional = new javax.swing.JTextField();
        lblCrpProfissional = new javax.swing.JLabel();
        txtCrpProfissional = new javax.swing.JTextField();
        btnLimparEvolucao = new javax.swing.JButton();
        btnSalvarEvolucao = new javax.swing.JButton();
        containerHistoricoNotas = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        iconeHeaderHistorico = new com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel();
        jLabel1 = new javax.swing.JLabel();
        containerBarraPesquisa = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        txtPesquisarNotaClinicaPelaEvolucao = new javax.swing.JTextField();
        pnlBotoesPesquisa = new javax.swing.JPanel();
        btnBuscarNotaClinica = new javax.swing.JButton();
        btnLimparPesquisa = new javax.swing.JButton();
        btnImprimirHistoricoNotas = new javax.swing.JButton();
        scrListaEvolucoes = new javax.swing.JScrollPane();
        pnlListaEvolucoes = new javax.swing.JPanel();

        setBackground(new java.awt.Color(242, 246, 244));

        pnlCabecalho.setBackground(new java.awt.Color(249, 252, 251));

        circularIconHeader.setBackground(new java.awt.Color(214, 237, 226));
        circularIconHeader.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/MenuPacienteIcons/medical-report_green.png"))); // NOI18N
        circularIconHeader.setCustomCircleSize(64);
        circularIconHeader.setIconHeight(36);
        circularIconHeader.setIconWidth(36);
        circularIconHeader.setShadowBlur(0);

        lblTituloPagina.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTituloPagina.setForeground(new java.awt.Color(13, 82, 65));
        lblTituloPagina.setText("Prontuário");

        lblSubtituloPagina.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtituloPagina.setForeground(new java.awt.Color(82, 107, 97));
        lblSubtituloPagina.setText("Registro de evoluções e histórico de notas clínicas");

        javax.swing.GroupLayout pnlCabecalhoLayout = new javax.swing.GroupLayout(pnlCabecalho);
        pnlCabecalho.setLayout(pnlCabecalhoLayout);
        pnlCabecalhoLayout.setHorizontalGroup(
            pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(circularIconHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloPagina)
                    .addComponent(lblSubtituloPagina))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(seletorPacienteHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 315, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );
        pnlCabecalhoLayout.setVerticalGroup(
            pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(circularIconHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblTituloPagina)
                        .addGap(2, 2, 2)
                        .addComponent(lblSubtituloPagina))
                    .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(seletorPacienteHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        containerNovaEvolucao.setBackground(new java.awt.Color(255, 255, 255));
        containerNovaEvolucao.setBorderRadius(18);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(30, 41, 59));
        jLabel5.setText("Nova Evolução Clínica");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(100, 116, 139));
        jLabel3.setText("Registre o que foi trabalhado durante a consulta.");

        containerDataAgendamento.setBackground(new java.awt.Color(255, 255, 255));
        containerDataAgendamento.setBorderRadius(10);
        containerDataAgendamento.setMinimumSize(new java.awt.Dimension(126, 36));
        containerDataAgendamento.setPreferredSize(new java.awt.Dimension(126, 36));
        containerDataAgendamento.setLayout(new java.awt.BorderLayout());

        txtDataAgendamento.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        txtDataAgendamento.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 2));
        txtDataAgendamento.addActionListener(this::txtDataAgendamentoActionPerformed);
        containerDataAgendamento.add(txtDataAgendamento, java.awt.BorderLayout.CENTER);

        iconeCalendarioData.setBackground(new java.awt.Color(255, 255, 255));
        iconeCalendarioData.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/MenuPacienteIcons/calendar_green.png"))); // NOI18N
        iconeCalendarioData.setIconColor(new java.awt.Color(71, 85, 105));
        iconeCalendarioData.setIconHeight(15);
        iconeCalendarioData.setIconWidth(15);
        iconeCalendarioData.setShadowBlur(0);
        containerDataAgendamento.add(iconeCalendarioData, java.awt.BorderLayout.EAST);

        containerHorario.setBackground(new java.awt.Color(255, 255, 255));
        containerHorario.setBorderRadius(10);
        containerHorario.setMinimumSize(new java.awt.Dimension(108, 36));
        containerHorario.setPreferredSize(new java.awt.Dimension(108, 36));
        containerHorario.setLayout(new java.awt.BorderLayout());

        txtHorario.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        txtHorario.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 2));
        containerHorario.add(txtHorario, java.awt.BorderLayout.CENTER);

        iconeRelogioHorario.setBackground(new java.awt.Color(255, 255, 255));
        iconeRelogioHorario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/alarm (1).png"))); // NOI18N
        iconeRelogioHorario.setIconColor(new java.awt.Color(71, 85, 105));
        iconeRelogioHorario.setIconHeight(15);
        iconeRelogioHorario.setIconWidth(15);
        iconeRelogioHorario.setShadowBlur(0);
        containerHorario.add(iconeRelogioHorario, java.awt.BorderLayout.EAST);

        cmbListarNotaClinica.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 65, 85));
        jLabel2.setText("Evolução da Sessão");

        btnGravarAudioEvolucaoClinicaPaciente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGravarAudioEvolucaoClinicaPaciente.setForeground(new java.awt.Color(13, 82, 65));
        btnGravarAudioEvolucaoClinicaPaciente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/ferramenta-de-audio-com-alto-falante.png"))); // NOI18N
        btnGravarAudioEvolucaoClinicaPaciente.setText("Gravar áudio");
        btnGravarAudioEvolucaoClinicaPaciente.addActionListener(this::btnGravarAudioEvolucaoClinicaPacienteActionPerformed);

        txtEvolucaoSessao.setColumns(20);
        txtEvolucaoSessao.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtEvolucaoSessao.setLineWrap(true);
        txtEvolucaoSessao.setRows(5);
        txtEvolucaoSessao.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtEvolucaoSessao);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 65, 85));
        jLabel4.setText("Observações");

        txtObservacao.setColumns(20);
        txtObservacao.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtObservacao.setLineWrap(true);
        txtObservacao.setRows(5);
        txtObservacao.setWrapStyleWord(true);
        jScrollPane2.setViewportView(txtObservacao);

        lblNomeProfissional.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNomeProfissional.setForeground(new java.awt.Color(51, 65, 85));
        lblNomeProfissional.setText("Nome");

        txtNomeProfissional.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblCrpProfissional.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCrpProfissional.setForeground(new java.awt.Color(51, 65, 85));
        lblCrpProfissional.setText("CRP");

        txtCrpProfissional.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnLimparEvolucao.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimparEvolucao.setForeground(new java.awt.Color(71, 85, 105));
        btnLimparEvolucao.setText("Limpar");
        btnLimparEvolucao.addActionListener(this::btnLimparEvolucaoActionPerformed);

        btnSalvarEvolucao.setBackground(new java.awt.Color(21, 128, 61));
        btnSalvarEvolucao.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSalvarEvolucao.setForeground(new java.awt.Color(255, 255, 255));
        btnSalvarEvolucao.setText("Salvar evolução");
        btnSalvarEvolucao.addActionListener(this::btnSalvarEvolucaoActionPerformed);

        javax.swing.GroupLayout containerNovaEvolucaoLayout = new javax.swing.GroupLayout(containerNovaEvolucao);
        containerNovaEvolucao.setLayout(containerNovaEvolucaoLayout);
        containerNovaEvolucaoLayout.setHorizontalGroup(
            containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(containerNovaEvolucaoLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addComponent(jScrollPane2)
                    .addGroup(containerNovaEvolucaoLayout.createSequentialGroup()
                        .addComponent(containerDataAgendamento, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(containerHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(cmbListarNotaClinica, 0, 234, Short.MAX_VALUE))
                    .addGroup(containerNovaEvolucaoLayout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnGravarAudioEvolucaoClinicaPaciente))
                    .addGroup(containerNovaEvolucaoLayout.createSequentialGroup()
                        .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNomeProfissional)
                            .addComponent(txtNomeProfissional, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblCrpProfissional)
                            .addComponent(txtCrpProfissional, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(containerNovaEvolucaoLayout.createSequentialGroup()
                        .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addGroup(containerNovaEvolucaoLayout.createSequentialGroup()
                                .addComponent(btnLimparEvolucao, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(btnSalvarEvolucao, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18))
        );
        containerNovaEvolucaoLayout.setVerticalGroup(
            containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(containerNovaEvolucaoLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel5)
                .addGap(2, 2, 2)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(containerDataAgendamento, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(containerHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbListarNotaClinica, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(btnGravarAudioEvolucaoClinicaPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(jLabel4)
                .addGap(8, 8, 8)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNomeProfissional)
                    .addComponent(lblCrpProfissional))
                .addGap(6, 6, 6)
                .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNomeProfissional, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCrpProfissional, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(containerNovaEvolucaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLimparEvolucao, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSalvarEvolucao, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        containerHistoricoNotas.setBackground(new java.awt.Color(255, 255, 255));
        containerHistoricoNotas.setBorderRadius(18);

        iconeHeaderHistorico.setBackground(new java.awt.Color(255, 255, 255));
        iconeHeaderHistorico.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/MenuPacienteIcons/docs_green.png"))); // NOI18N
        iconeHeaderHistorico.setIconColor(new java.awt.Color(51, 65, 85));
        iconeHeaderHistorico.setIconHeight(18);
        iconeHeaderHistorico.setIconWidth(18);
        iconeHeaderHistorico.setShadowBlur(0);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(30, 41, 59));
        jLabel1.setText("Histórico das notas Clínicas");

        containerBarraPesquisa.setBackground(new java.awt.Color(255, 255, 255));
        containerBarraPesquisa.setBorderRadius(10);
        containerBarraPesquisa.setMinimumSize(new java.awt.Dimension(232, 34));
        containerBarraPesquisa.setPreferredSize(new java.awt.Dimension(232, 34));
        containerBarraPesquisa.setLayout(new java.awt.BorderLayout());

        txtPesquisarNotaClinicaPelaEvolucao.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        txtPesquisarNotaClinicaPelaEvolucao.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 4));
        containerBarraPesquisa.add(txtPesquisarNotaClinicaPelaEvolucao, java.awt.BorderLayout.CENTER);

        pnlBotoesPesquisa.setOpaque(false);
        pnlBotoesPesquisa.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 2, 2));

        btnBuscarNotaClinica.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/lupa.png"))); // NOI18N
        btnBuscarNotaClinica.setPreferredSize(new java.awt.Dimension(26, 26));
        btnBuscarNotaClinica.addActionListener(this::btnBuscarNotaClinicaActionPerformed);
        pnlBotoesPesquisa.add(btnBuscarNotaClinica);

        btnLimparPesquisa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/limpar.png"))); // NOI18N
        btnLimparPesquisa.setPreferredSize(new java.awt.Dimension(26, 26));
        btnLimparPesquisa.addActionListener(this::btnLimparPesquisaActionPerformed);
        pnlBotoesPesquisa.add(btnLimparPesquisa);

        containerBarraPesquisa.add(pnlBotoesPesquisa, java.awt.BorderLayout.EAST);

        btnImprimirHistoricoNotas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/print.png"))); // NOI18N
        btnImprimirHistoricoNotas.setToolTipText("Imprimir notas clínicas");
        btnImprimirHistoricoNotas.setMinimumSize(new java.awt.Dimension(34, 34));
        btnImprimirHistoricoNotas.setPreferredSize(new java.awt.Dimension(34, 34));
        btnImprimirHistoricoNotas.addActionListener(this::btnImprimirHistoricoNotasActionPerformed);

        scrListaEvolucoes.setBorder(null);

        pnlListaEvolucoes.setBackground(new java.awt.Color(255, 255, 255));
        pnlListaEvolucoes.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                pnlListaEvolucoesAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });

        javax.swing.GroupLayout pnlListaEvolucoesLayout = new javax.swing.GroupLayout(pnlListaEvolucoes);
        pnlListaEvolucoes.setLayout(pnlListaEvolucoesLayout);
        pnlListaEvolucoesLayout.setHorizontalGroup(
            pnlListaEvolucoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 545, Short.MAX_VALUE)
        );
        pnlListaEvolucoesLayout.setVerticalGroup(
            pnlListaEvolucoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 680, Short.MAX_VALUE)
        );

        scrListaEvolucoes.setViewportView(pnlListaEvolucoes);

        javax.swing.GroupLayout containerHistoricoNotasLayout = new javax.swing.GroupLayout(containerHistoricoNotas);
        containerHistoricoNotas.setLayout(containerHistoricoNotasLayout);
        containerHistoricoNotasLayout.setHorizontalGroup(
            containerHistoricoNotasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(containerHistoricoNotasLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(containerHistoricoNotasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrListaEvolucoes, javax.swing.GroupLayout.DEFAULT_SIZE, 611, Short.MAX_VALUE)
                    .addGroup(containerHistoricoNotasLayout.createSequentialGroup()
                        .addComponent(iconeHeaderHistorico, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                        .addComponent(containerBarraPesquisa, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnImprimirHistoricoNotas, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        containerHistoricoNotasLayout.setVerticalGroup(
            containerHistoricoNotasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(containerHistoricoNotasLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(containerHistoricoNotasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnImprimirHistoricoNotas, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(containerBarraPesquisa, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(iconeHeaderHistorico, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(scrListaEvolucoes)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCabecalho, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(containerNovaEvolucao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(containerHistoricoNotas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlCabecalho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(containerNovaEvolucao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(containerHistoricoNotas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSalvarEvolucaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalvarEvolucaoActionPerformed
        // Verifica se existe uma retificação pendente
        if (retificacaoEmAndamento && retificacaoPendente == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível recuperar os dados da retificação.",
                    "Erro na retificação",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        //2026-11-07 Juliano: Cria uma nova instância da nota clínica
        EvolucaoClinica evolucaoclinica = new EvolucaoClinica();

        EvolucaoClinicaJPA evolucaoclinicajpa = new EvolucaoClinicaJPA();

        RetificarNotaClinicaJPA retificarjpa = new RetificarNotaClinicaJPA();

        //2026-11-07 Juliano: Preenche os dados da nova nota clínica
        evolucaoclinica.setPaciente(paciente);

        evolucaoclinica.setEvolucaoSessao(txtEvolucaoSessao.getText());

        evolucaoclinica.setObservacoes(txtObservacao.getText());

        evolucaoclinica.setNomeProfissional(txtNomeProfissional.getText().trim());

        evolucaoclinica.setCrpProfissional(txtCrpProfissional.getText().trim());

        evolucaoclinica.setDataEvolucao(LocalDate.now());

        evolucaoclinica.setHorario(LocalTime.now());

        evolucaoclinica.setStatusnotaclinica(StatusNotaClinica.ATIVA);

        evolucaoclinica.setTiponotaclinica((TipoNotaClinica) cmbListarNotaClinica.getSelectedItem());

        //2026-11-07 Juliano: Primeiro, salva a nova nota clínica no banco de dados
        evolucaoclinicajpa.cadastrarEvolucaoClinica(evolucaoclinica);

        System.out.println(
                "Nova nota clínica criada. ID: "
                + evolucaoclinica.getId()
        );

        //2026-11-07 Juliano: Salvando o áudio do prontuario
        File arquivoTemporario = gravadorAudio.getArquivoAudioTemporario();

        if (arquivoTemporario != null && arquivoTemporario.exists()) {

            if (gravadorAudio.isGravando()) {
                throw new IllegalStateException(
                        "Finalize a gravação antes de salvar a evolução."
                );
            }

            Long idPaciente = evolucaoclinica.getPaciente().getId();
            Long idEvolucao = evolucaoclinica.getId();

            //2026-11-07 Juliano: Diretório definitivo do áudio
            File diretorioAudio = new File("C:\\IntegraMIND\\Audios\\Pacientes\\" + idPaciente);

            if (!diretorioAudio.exists() && !diretorioAudio.mkdirs()) {
                try {
                    throw new IOException("Não foi possível criar a pasta dos áudios.");
                } catch (IOException ex) {
                    System.getLogger(FichaProntuarioPacienteView.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
            }

            //2026-11-07 Juliano: Nome do arquivo
            String nomeArquivo = "evolucao_" + idEvolucao + ".wav";

            //2026-11-07 Juliano: Caminho definitivo
            File arquivoDefinitivo = new File(diretorioAudio, nomeArquivo);

            try {
                //2026-11-07 Juliano: Transfere o arquivo temporário para a pasta definitiva
                Files.move(arquivoTemporario.toPath(), arquivoDefinitivo.toPath());
            } catch (IOException ex) {
                System.getLogger(FichaProntuarioPacienteView.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }

            //2026-11-07 Juliano:Instância para gravar um áudio do prontuário
            AudioEvolucaoClinica audioevolucao = new AudioEvolucaoClinica();
            AudioEvolucaoClinicaJPA audioevolucaojpa = new AudioEvolucaoClinicaJPA();

            audioevolucao.setNomeArquivo(nomeArquivo);
            audioevolucao.setCaminhoArquivo(arquivoDefinitivo.getAbsolutePath());
            audioevolucao.setFormato("WAV");
            audioevolucao.setDataGravacao(LocalDateTime.now());
            audioevolucao.setEvolucaoclinica(evolucaoclinica);
            audioevolucaojpa.cadastrarAudioEvolucaoClinica(audioevolucao);

            //2026-11-07 Juliano: Libera a referência do arquivo temporário
            gravadorAudio.liberarAudioSalvo();

        }

        //2026-11-07 Juliano: Se houver uma retificação em andamento, salva o vínculo
        if (retificacaoEmAndamento && retificacaoPendente != null) {

            //2026-11-07 Juliano:  Associa a nova nota à retificação
            retificacaoPendente.setNotaRetificadora(evolucaoclinica);

            // Persiste a retificação após salvar a nova nota
            retificarjpa.cadastrarRetificacaoNota(retificacaoPendente);
            System.out.println("Retificação vinculada à nova nota clínica.");

            //2026-12-17 Juliano: Atualiza o status da nota antiga para INATIVA, mesmo que a mesma esteja sendo retificada controle solicitado por RAQUEL
            notaOriginal.setStatusnotaclinica(StatusNotaClinica.INATIVA);
            evolucaoclinicajpa.AtualizarStatusNotaClinica(notaOriginal);
            System.out.println("===================Status da nota alterada para retificada===============");

            // Finaliza o processo de retificação
            retificacaoPendente = null;

            retificacaoEmAndamento = false;

            notaOriginal = null;
        }

        // Atualiza o histórico de notas clínicas
        Limpar();

        atualizarHistoricoEvolucaoClinica();

        JOptionPane.showMessageDialog(
                this,
                "Prontuário do paciente cadastrado com sucesso!"
        );
    }//GEN-LAST:event_btnSalvarEvolucaoActionPerformed

    private void btnLimparEvolucaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparEvolucaoActionPerformed
        Limpar();
    }//GEN-LAST:event_btnLimparEvolucaoActionPerformed

    private void pnlListaEvolucoesAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_pnlListaEvolucoesAncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_pnlListaEvolucoesAncestorAdded

    private void txtDataAgendamentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDataAgendamentoActionPerformed

    }//GEN-LAST:event_txtDataAgendamentoActionPerformed

    private void btnBuscarNotaClinicaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarNotaClinicaActionPerformed
        FichaProntuarioPacienteFiltro filtro = new FichaProntuarioPacienteFiltro();
        EvolucaoClinicaJPA evolucaoclinicajpa = new EvolucaoClinicaJPA();
        if (!txtPesquisarNotaClinicaPelaEvolucao.getText().trim().isEmpty()) {
            filtro.setEvolucaoSessao(txtPesquisarNotaClinicaPelaEvolucao.getText());

        }
        filtro.setPacienteId(paciente.getId());

        List<EvolucaoClinica> listarNotasClinicasFiltradas = evolucaoclinicajpa.filtrarEvolucaoClinicaPacientes(filtro);
        atualizarCardsEvolucaoClinica(listarNotasClinicasFiltradas);


    }//GEN-LAST:event_btnBuscarNotaClinicaActionPerformed

    private void btnLimparPesquisaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparPesquisaActionPerformed
        txtPesquisarNotaClinicaPelaEvolucao.setText("");
        atualizarHistoricoEvolucaoClinica();
    }//GEN-LAST:event_btnLimparPesquisaActionPerformed

    private void btnGravarAudioEvolucaoClinicaPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGravarAudioEvolucaoClinicaPacienteActionPerformed
        try {
            gravadorAudio.listarDispositivosAudio();

            // Verifica se já existe uma gravação em andamento
            if (gravadorAudio.isGravando()) {

                // Interrompe e finaliza a gravação
                File arquivoAudio = gravadorAudio.pararGravacao();

                btnGravarAudioEvolucaoClinicaPaciente.setText("Gravar áudio");

                JOptionPane.showMessageDialog(
                        this,
                        "Gravação finalizada com sucesso!\n"
                        + "O áudio está aguardando o salvamento da evolução clínica.",
                        "Gravação de áudio",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                // Verifica se existe uma gravação anterior aguardando salvamento
                File audioAnterior = gravadorAudio.getArquivoAudioTemporario();

                if (audioAnterior != null && audioAnterior.exists()) {

                    int resposta = JOptionPane.showConfirmDialog(
                            this,
                            "Já existe uma gravação aguardando salvamento.\n"
                            + "Deseja descartá-la e iniciar uma nova gravação?",
                            "Substituir gravação",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );

                    if (resposta != JOptionPane.YES_OPTION) {
                        return;
                    }

                    // Descarta o áudio anterior
                    gravadorAudio.cancelarAudio();
                }

                // Inicia uma nova gravação
                gravadorAudio.iniciarGravacao();

                btnGravarAudioEvolucaoClinicaPaciente.setText("Parar gravação");

            }

        } catch (Exception e) {

            btnGravarAudioEvolucaoClinicaPaciente.setText("Gravar áudio");

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao realizar a gravação:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }//GEN-LAST:event_btnGravarAudioEvolucaoClinicaPacienteActionPerformed

    private void btnImprimirHistoricoNotasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImprimirHistoricoNotasActionPerformed

    }//GEN-LAST:event_btnImprimirHistoricoNotasActionPerformed

    private JPanel listarHistoricoEvolucaoClinicaPaciente(EvolucaoClinica evolucao) {

        //2026-10-30 Juliano: Verifica se a nota está inativa
        boolean notaInativa = evolucao.getStatusnotaclinica() == StatusNotaClinica.INATIVA;
        //2026-10-30 Juliano: Verifica se a nota está retificada
        boolean notaRetificada = evolucao.getStatusnotaclinica() == StatusNotaClinica.RETIFICADA;

        JButton btnReproduzirAudio = FichaProntuarioDesignUtil.criarBotaoReproduzirAudio();
        JButton btnVisualizar = FichaProntuarioDesignUtil.criarBotaoVisualizar();
        JButton btnRetificar = FichaProntuarioDesignUtil.criarBotaoRetificar(notaRetificada);
        JButton btnInativar = FichaProntuarioDesignUtil.criarBotaoInativar(notaInativa);
        JMenuItem itemDuplicar = FichaProntuarioDesignUtil.criarItemMenuDuplicar();
        configurarAcaoDuplicarNota(itemDuplicar, evolucao);
        JMenuItem itemImprimirNota = FichaProntuarioDesignUtil.criarItemMenuImprimirNota();
        configurarAcaoImprimirNota(itemImprimirNota, evolucao);

        //2026-11-07 Juliano: Verifica se a evolução possui áudio
        AudioEvolucaoClinicaJPA audioJPA = new AudioEvolucaoClinicaJPA();

        AudioEvolucaoClinica audioEvolucao
                = audioJPA.buscarAudioPorEvolucao(evolucao.getId());

        if (audioEvolucao != null) {

            String caminhoAudio = audioEvolucao.getCaminhoArquivo();

            File arquivoAudio = caminhoAudio != null
                    ? new File(caminhoAudio) : null;

            if (arquivoAudio != null && arquivoAudio.isFile()) {

                btnReproduzirAudio.addActionListener(e -> {

                    try {

                        if (Desktop.isDesktopSupported()
                                && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {

                            Desktop.getDesktop().open(arquivoAudio);

                        } else {

                            JOptionPane.showMessageDialog(
                                    this,
                                    "Não foi possível abrir o reprodutor de áudio.",
                                    "Reprodução de áudio",
                                    JOptionPane.WARNING_MESSAGE
                            );
                        }

                    } catch (IOException ex) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Erro ao abrir o áudio: " + ex.getMessage(),
                                "Erro",
                                JOptionPane.ERROR_MESSAGE
                        );

                        ex.printStackTrace();
                    }
                });

            } else {

                btnReproduzirAudio.setEnabled(false);
                btnReproduzirAudio.setToolTipText("Arquivo de áudio não encontrado.");
            }
        }

        //2026-12-18 Juliano: Desabilita os botões de retificação e inativação quando a nota estiver inativa
        btnInativar.setEnabled(!notaInativa);
        btnRetificar.setEnabled(!notaInativa);
        itemDuplicar.setEnabled(!notaInativa);
        itemImprimirNota.setEnabled(!notaInativa);

        InativarNotaClinica inativacao = null;
        if (notaInativa) {
            InativarNotaClinicaJPA inativacaoJPA = new InativarNotaClinicaJPA();
            inativacao = inativacaoJPA.buscarInativacaoPorNotaClinica(evolucao.getId());
        }

        RetificarNotaClinica retificacao = null;
        //2026-12-17 Juliano: garante a recuperação da nota retificada, mesmo esse status não sendo mais usado
        if (notaRetificada || notaInativa) {
            RetificarNotaClinicaJPA retificacaoJPA = new RetificarNotaClinicaJPA();
            retificacao = retificacaoJPA.buscarRetificacaoPorNotaOriginal(evolucao.getId());
        }

        //2026-10-27 Juliano: Pegando a nota especifica que será inativa e passando o objeto da mesma para poder se comunicar com a tela de justificativa da inativação
        EvolucaoClinicaJPA evolucaoclinicajpa = new EvolucaoClinicaJPA();
        Long idEvolucao = evolucao.getId();
        EvolucaoClinica desabilitarNotaClinica = evolucaoclinicajpa.buscarNotaClinicaPorId(idEvolucao);

        btnVisualizar.addActionListener(e -> {
            VisualizarNotaClinicaView tela = new VisualizarNotaClinicaView(janelaPai, desabilitarNotaClinica);
            tela.setLocationRelativeTo(janelaPai);
            tela.setVisible(true);
        });

        //2026-12-08 Guilherme: Ação de retificação isolada em configurarAcaoRetificarNota para facilitar futuras alterações
        configurarAcaoRetificarNota(btnRetificar, janelaPai, desabilitarNotaClinica);

        //2026-12-18 Juliano: Configurar ação de DUPLICAR uma nota
        btnInativar.addActionListener(e -> {
            //2026-10-27 Juliano: caso tiver  INATIVO ele não pergunta mais para abrir a outra tela
            if (evolucao.getStatusnotaclinica() == StatusNotaClinica.INATIVA) {
                return;
            }

            int resposta = JOptionPane.showConfirmDialog(
                    this,
                    "Você realmente deseja inativar esta nota clínica?",
                    "Confirmar inativação",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }

            InativarNotaClinicaView tela = new InativarNotaClinicaView(janelaPai, desabilitarNotaClinica);
            tela.setVisible(true);
            // Verifica se a inativação foi confirmada
            if (!tela.isInativacaoConfirmada()) {
                return;
            }

            desabilitarNotaClinica.setStatusnotaclinica(StatusNotaClinica.INATIVA);

            //desabilitarNotaClinica.setInativacao(desabilitarNotaClinica.getInativacao());
            evolucaoclinicajpa.AtualizarStatusNotaClinica(desabilitarNotaClinica);

            atualizarHistoricoEvolucaoClinica();

            btnInativar.setEnabled(false);

            System.out.println("Nota clinica desabilitada com sucesso!! ");
        });

        return FichaProntuarioDesignUtil.montarCardNotaClinica(
                evolucao,
                scrListaEvolucoes,
                notaInativa,
                notaRetificada,
                inativacao,
                retificacao,
                audioEvolucao != null,
                btnReproduzirAudio,
                btnVisualizar,
                btnRetificar,
                btnInativar,
                itemDuplicar,
                itemImprimirNota
        );
    }

    private void Limpar() {
        txtEvolucaoSessao.setText("");
        txtObservacao.setText("");
        txtNomeProfissional.setText("");
        txtCrpProfissional.setText("");
    }

    private void atualizarHistoricoEvolucaoClinica() {

        EvolucaoClinicaJPA evolucaoJPA = new EvolucaoClinicaJPA();

        List<EvolucaoClinica> evolucoes = evolucaoJPA.listarEvolucoesPorPaciente(paciente.getId());

        atualizarCardsEvolucaoClinica(evolucoes);
    }

    //2026-10-31 Juliano: Atualiza os cards utilizando a lista recebida
    private void atualizarCardsEvolucaoClinica(List<EvolucaoClinica> evolucoes) {

        pnlListaEvolucoes.removeAll();

        // Percorre somente as evoluções recebidas
        for (EvolucaoClinica evolucao : evolucoes) {
            pnlListaEvolucoes.add(
                    listarHistoricoEvolucaoClinicaPaciente(evolucao)
            );
        }

        pnlListaEvolucoes.revalidate();
        pnlListaEvolucoes.repaint();
    }

    private void carregarProntuarioPaciente(Paciente paciente) {

        //2026-12-16 Juliano: Limpando o histórico do paciente anterior
        pnlListaEvolucoes.removeAll();

        if (paciente != null && paciente.getId() != null) {

            EvolucaoClinicaJPA evolucaoJPA = new EvolucaoClinicaJPA();

            List<EvolucaoClinica> evolucoes
                    = evolucaoJPA.listarEvolucoesPorPaciente(paciente.getId());

            for (EvolucaoClinica evolucao : evolucoes) {

                pnlListaEvolucoes.add(
                        listarHistoricoEvolucaoClinicaPaciente(evolucao)
                );
            }
        }

        //2026-12-16 Juliano: Atualizando visualmente o painel
        pnlListaEvolucoes.revalidate();
        pnlListaEvolucoes.repaint();
    }

    //2026-12-16 Juliano: Atualizando prontuario Paciente
    public void atualizarProntuarioPorPaciente(Paciente novoPaciente) {

        this.paciente = novoPaciente;
        //2026-12-16 Juliano: Atualizando cabeçalho
        AtualizarHeaderFichaPaciente.atualizarHeaderPaciente(novoPaciente, seletorPacienteHeader);

        carregarProntuarioPaciente(novoPaciente);

    }

    public com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader getSeletorPacienteHeader() {
        return seletorPacienteHeader;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscarNotaClinica;
    private javax.swing.JButton btnGravarAudioEvolucaoClinicaPaciente;
    private javax.swing.JButton btnImprimirHistoricoNotas;
    private javax.swing.JButton btnLimparEvolucao;
    private javax.swing.JButton btnLimparPesquisa;
    private javax.swing.JButton btnSalvarEvolucao;
    private com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel circularIconHeader;
    private javax.swing.JComboBox<TipoNotaClinica> cmbListarNotaClinica;
    private com.mycompany.sistemaintegramind.View.Componentes.Container containerBarraPesquisa;
    private com.mycompany.sistemaintegramind.View.Componentes.Container containerDataAgendamento;
    private com.mycompany.sistemaintegramind.View.Componentes.Container containerHistoricoNotas;
    private com.mycompany.sistemaintegramind.View.Componentes.Container containerHorario;
    private com.mycompany.sistemaintegramind.View.Componentes.Container containerNovaEvolucao;
    private com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel iconeCalendarioData;
    private com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel iconeHeaderHistorico;
    private com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel iconeRelogioHorario;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblCrpProfissional;
    private javax.swing.JLabel lblNomeProfissional;
    private javax.swing.JLabel lblSubtituloPagina;
    private javax.swing.JLabel lblTituloPagina;
    private javax.swing.JPanel pnlBotoesPesquisa;
    private javax.swing.JPanel pnlCabecalho;
    private javax.swing.JPanel pnlListaEvolucoes;
    private javax.swing.JScrollPane scrListaEvolucoes;
    private com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader seletorPacienteHeader;
    private javax.swing.JTextField txtCrpProfissional;
    private javax.swing.JTextField txtDataAgendamento;
    private javax.swing.JTextArea txtEvolucaoSessao;
    private javax.swing.JTextField txtHorario;
    private javax.swing.JTextField txtNomeProfissional;
    private javax.swing.JTextArea txtObservacao;
    private javax.swing.JTextField txtPesquisarNotaClinicaPelaEvolucao;
    // End of variables declaration//GEN-END:variables
}
