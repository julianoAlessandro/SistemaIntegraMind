package com.mycompany.sistemaintegramind.View.FichaMenuPaciente;

import com.mycompany.sistemaintegramind.Model.entidades.Agendamento;
import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.util.Utilitarios.AlternarEntreJanelasMenu;
import com.mycompany.sistemaintegramind.util.Utilitarios.MenuButtonUtils;
import com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader;
import java.awt.CardLayout;
import javax.swing.JButton;

public class FichaMenuPrincipalPacienteView extends javax.swing.JPanel {

    private Paciente paciente;
    private CardLayout cardlayout;
    private JButton botaoSelecionado;
    private Paciente pacienteSelecionado;

    //2026-12-08 Guilherme: Referências centralizadas das 5 telas da ficha e controle da aba ativa
    private FichaPerfilPacienteView fichaPerfilView;
    private FichaAnaminaseView fichaAnamneseView;
    private FichaProntuarioPacienteView fichaProntuarioView;
    private FichaAgendamentoView fichaAgendamentoView;
    private FichaDocumentosView fichaDocumentosView;
    private String abaAtual = "PerfilPaciente";

    public FichaMenuPrincipalPacienteView(Paciente paciente) {
        this.paciente = paciente;
        initComponents();
        paciente.getId();

        //2025-11-08 Juliano: Cria um layout para poder adicionar várias paginas juntas como se fosse um baralho
        cardlayout = new CardLayout();
        MenuPrincipal.setLayout(cardlayout);

        //2026-12-08 Guilherme: Instancia as 5 telas e conecta os seletores de paciente do cabeçalho
        inicializarTelasFicha(paciente);

        //2025-11-08 Juliano: Mostra a tela inicial de vendas antes de Clicar
        cardlayout.show(MenuPrincipal, abaAtual);
        atualizarSelecao(tblPerfilPaciente);

    }

    //2026-12-28 Guilherme: Carregamento sob demanda (lazy) das abas da ficha para abertura rápida mantendo 100% do header
    protected void inicializarTelasFicha(Paciente pacienteAtual) {
        this.paciente = pacienteAtual;
        MenuPrincipal.removeAll();
        fichaPerfilView = null;
        fichaAnamneseView = null;
        fichaProntuarioView = null;
        fichaAgendamentoView = null;
        fichaDocumentosView = null;

        garantirAbaCarregada(abaAtual);
    }

    //2026-12-28 Guilherme: Instancia sob demanda a aba selecionada e conecta seu SeletorPacienteHeader ao recarregarFicha
    private void garantirAbaCarregada(String nomeAba) {
        if ("PerfilPaciente".equals(nomeAba)) {
            if (fichaPerfilView == null) {
                fichaPerfilView = new FichaPerfilPacienteView(paciente);
                MenuPrincipal.add(fichaPerfilView, "PerfilPaciente");
                configurarSeletorPaciente(fichaPerfilView.getSeletorPacienteHeader());
            }
        } else if ("Anaminase".equals(nomeAba)) {
            if (fichaAnamneseView == null) {
                fichaAnamneseView = new FichaAnaminaseView(paciente);
                MenuPrincipal.add(fichaAnamneseView, "Anaminase");
                configurarSeletorPaciente(fichaAnamneseView.getSeletorPacienteHeader());
            }
        } else if ("Prontuario".equals(nomeAba)) {
            if (fichaProntuarioView == null) {
                fichaProntuarioView = new FichaProntuarioPacienteView(paciente);
                MenuPrincipal.add(fichaProntuarioView, "Prontuario");
                configurarSeletorPaciente(fichaProntuarioView.getSeletorPacienteHeader());
            }
        } else if ("Agendamento".equals(nomeAba)) {
            if (fichaAgendamentoView == null) {
                fichaAgendamentoView = new FichaAgendamentoView(paciente);
                MenuPrincipal.add(fichaAgendamentoView, "Agendamento");
                configurarSeletorPaciente(fichaAgendamentoView.getSeletorPacienteHeader());
            }
        } else if ("Documentos".equals(nomeAba)) {
            if (fichaDocumentosView == null) {
                fichaDocumentosView = new FichaDocumentosView(paciente);
                MenuPrincipal.add(fichaDocumentosView, "Documentos");
                configurarSeletorPaciente(fichaDocumentosView.getSeletorPacienteHeader());
            }
        }
    }

    //2026-12-28 Guilherme: Conecta um SeletorPacienteHeader individual aos ganchos centralizados
    private void configurarSeletorPaciente(SeletorPacienteHeader seletor) {
        if (seletor != null) {
            seletor.setOnAbrirLista(() -> aoAbrirListaPacientes(seletor));
            seletor.setOnPacienteSelecionado(this::recarregarFicha);
        }
    }

    //2026-12-08 Guilherme: Gancho pronto para carregar a lista de pacientes do banco quando o dropdown do header abrir
    protected void aoAbrirListaPacientes(SeletorPacienteHeader seletor) {
    }

    //2026-12-08 Guilherme: Gancho pronto para recarregar a Ficha do Paciente ao selecionar outro paciente no header
    public void recarregarFicha(Paciente novoPaciente) {
        if (novoPaciente == null) {
            return;
        }

        System.out.println("==================================");
        System.out.println("FICHA PRINCIPAL RECEBEU NOVO PACIENTE!");
        System.out.println("Paciente: " + novoPaciente.getNome());
        System.out.println("ID: " + novoPaciente.getId());

        //2026-12-16 Juliano: Atualizando paciente atual da ficha principal
        this.paciente = novoPaciente;

        //2026-12-17 Juliano: Atualizando o título da janela conforme o paciente selecionado
        java.awt.Window janela = javax.swing.SwingUtilities.getWindowAncestor(this);

        System.out.println("================================");
        System.out.println("ATUALIZANDO TITULO DA FICHA");
        System.out.println("Paciente: " + novoPaciente.getNome());
        System.out.println("Janela encontrada: " + janela);

        //2026-12-17 Juliano: Verificando se a janela é um JFrame
        if (janela instanceof javax.swing.JFrame) {

            ((javax.swing.JFrame) janela).setTitle(
                    "Ficha do Paciente - " + novoPaciente.getNome()
            );

        //2026-12-17 Juliano: Verificando se a janela é um JDialog
        } else if (janela instanceof javax.swing.JDialog) {

            ((javax.swing.JDialog) janela).setTitle(
                    "Ficha do Paciente - " + novoPaciente.getNome()
            );

        } else {
            System.out.println("ERRO: Não foi possível identificar a janela da ficha!");
        }
        //2026-12-16 Juliano:  Atualizando informações das abas da ficha (perfil, documentos, agendamento, prontuário e anaminase) conforme a escolha do paciente
        //2026-12-28 Guilherme: Atualiza todas as abas já carregadas (incluindo Anamnese) mantendo compatibilidade com lazy loading
        if (fichaPerfilView != null) {
            fichaPerfilView.atualizarPerfilPacientePorPacienteSelecionado(novoPaciente);
        }
        if (fichaAnamneseView != null) {
            fichaAnamneseView.atualizarAnamnesePorPacienteSelecionado(novoPaciente);
        }
        if (fichaDocumentosView != null) {
            fichaDocumentosView.atualizarDocumentoPorPacienteSelecionado(novoPaciente);
        }
        if (fichaAgendamentoView != null) {
            fichaAgendamentoView.atualizarAgendamentoPorPacienteSelecionado(novoPaciente);
        }
        if (fichaProntuarioView != null) {
            fichaProntuarioView.atualizarProntuarioPorPaciente(novoPaciente);
        }

        System.out.println("PERFIL DO PACIENTE ATUALIZADO!");
        System.out.println("==================================");
    }

    private void atualizarSelecao(javax.swing.JButton botaoClicado) {
        javax.swing.JButton[] botoes = {tblPerfilPaciente, tblAnaminase, tblProntuario, tblAgendamento, tblDocumentos};

        String[] iconesBrancos = {
            "/imagens/MenuPacienteIcons/paciente_white.png",
            "/imagens/MenuPacienteIcons/stethoscope_white.png",
            "/imagens/MenuPacienteIcons/medical-report_white.png",
            "/imagens/MenuPacienteIcons/calendar_white.png",
            "/imagens/MenuPacienteIcons/docs_white.png",};

        String[] iconesVerdes = {
            "/imagens/MenuPacienteIcons/paciente_green.png",
            "/imagens/MenuPacienteIcons/stethoscope_green.png",
            "/imagens/MenuPacienteIcons/medical-report_green.png",
            "/imagens/MenuPacienteIcons/calendar_green.png",
            "/imagens/MenuPacienteIcons/docs_green.png",};

        MenuButtonUtils.selecionarMenu(botaoClicado, botoes, iconesBrancos, iconesVerdes);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        container1 = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        jPanel1 = new javax.swing.JPanel();
        tblPerfilPaciente = new javax.swing.JButton();
        tblAnaminase = new javax.swing.JButton();
        tblProntuario = new javax.swing.JButton();
        tblAgendamento = new javax.swing.JButton();
        tblDocumentos = new javax.swing.JButton();
        MenuPrincipal = new javax.swing.JPanel();

        setLayout(new java.awt.GridBagLayout());

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.GridBagLayout());

        tblPerfilPaciente.setText("PERFIL PACIENTE");
        tblPerfilPaciente.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        tblPerfilPaciente.setIconTextGap(15);
        tblPerfilPaciente.setMaximumSize(null);
        tblPerfilPaciente.setMinimumSize(new java.awt.Dimension(122, 35));
        tblPerfilPaciente.addActionListener(this::tblPerfilPacienteActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 80;
        gridBagConstraints.ipady = 20;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel1.add(tblPerfilPaciente, gridBagConstraints);

        tblAnaminase.setText("ANAMINASE");
        tblAnaminase.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        tblAnaminase.setIconTextGap(15);
        tblAnaminase.setMaximumSize(null);
        tblAnaminase.setMinimumSize(new java.awt.Dimension(122, 35));
        tblAnaminase.addActionListener(this::tblAnaminaseActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 80;
        gridBagConstraints.ipady = 20;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel1.add(tblAnaminase, gridBagConstraints);

        tblProntuario.setText("PRONTUÁRIO");
        tblProntuario.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        tblProntuario.setIconTextGap(15);
        tblProntuario.setMaximumSize(null);
        tblProntuario.setMinimumSize(new java.awt.Dimension(122, 35));
        tblProntuario.addActionListener(this::tblProntuarioActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 80;
        gridBagConstraints.ipady = 20;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel1.add(tblProntuario, gridBagConstraints);

        tblAgendamento.setText("AGENDAMENTO");
        tblAgendamento.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        tblAgendamento.setIconTextGap(15);
        tblAgendamento.setMaximumSize(null);
        tblAgendamento.setMinimumSize(new java.awt.Dimension(122, 35));
        tblAgendamento.addActionListener(this::tblAgendamentoActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 80;
        gridBagConstraints.ipady = 20;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel1.add(tblAgendamento, gridBagConstraints);

        tblDocumentos.setText("DOCUMENTOS");
        tblDocumentos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        tblDocumentos.setIconTextGap(15);
        tblDocumentos.setMaximumSize(null);
        tblDocumentos.setMinimumSize(new java.awt.Dimension(122, 35));
        tblDocumentos.addActionListener(this::tblDocumentosActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 80;
        gridBagConstraints.ipady = 20;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel1.add(tblDocumentos, gridBagConstraints);

        javax.swing.GroupLayout container1Layout = new javax.swing.GroupLayout(container1);
        container1.setLayout(container1Layout);
        container1Layout.setHorizontalGroup(
            container1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        container1Layout.setVerticalGroup(
            container1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(container1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(745, Short.MAX_VALUE))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.VERTICAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        add(container1, gridBagConstraints);

        MenuPrincipal.setForeground(new java.awt.Color(255, 102, 102));

        javax.swing.GroupLayout MenuPrincipalLayout = new javax.swing.GroupLayout(MenuPrincipal);
        MenuPrincipal.setLayout(MenuPrincipalLayout);
        MenuPrincipalLayout.setHorizontalGroup(
            MenuPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        MenuPrincipalLayout.setVerticalGroup(
            MenuPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        add(MenuPrincipal, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void tblAnaminaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tblAnaminaseActionPerformed
        System.out.println("Clicou na aba Anaminase");
        abaAtual = "Anaminase";
        garantirAbaCarregada(abaAtual);
        cardlayout.show(MenuPrincipal, abaAtual);
        atualizarSelecao(tblAnaminase);

    }//GEN-LAST:event_tblAnaminaseActionPerformed

    private void tblPerfilPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tblPerfilPacienteActionPerformed
        System.out.println("Clicou na aba Perfil Paciente");
        abaAtual = "PerfilPaciente";
        garantirAbaCarregada(abaAtual);
        cardlayout.show(MenuPrincipal, abaAtual);
        atualizarSelecao(tblPerfilPaciente);

    }//GEN-LAST:event_tblPerfilPacienteActionPerformed

    private void tblProntuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tblProntuarioActionPerformed
        System.out.println("Clicou na aba Prontuario");
        abaAtual = "Prontuario";
        garantirAbaCarregada(abaAtual);
        cardlayout.show(MenuPrincipal, abaAtual);
        atualizarSelecao(tblProntuario);

    }//GEN-LAST:event_tblProntuarioActionPerformed

    private void tblAgendamentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tblAgendamentoActionPerformed
        System.out.println("Clicou na aba Agendamento");
        abaAtual = "Agendamento";
        garantirAbaCarregada(abaAtual);
        cardlayout.show(MenuPrincipal, abaAtual);
        atualizarSelecao(tblAgendamento);

    }//GEN-LAST:event_tblAgendamentoActionPerformed

    private void tblDocumentosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tblDocumentosActionPerformed
        System.out.println("Clicou na aba Documentos");
        abaAtual = "Documentos";
        garantirAbaCarregada(abaAtual);
        cardlayout.show(MenuPrincipal, abaAtual);
        atualizarSelecao(tblDocumentos);

    }//GEN-LAST:event_tblDocumentosActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel MenuPrincipal;
    private com.mycompany.sistemaintegramind.View.Componentes.Container container1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton tblAgendamento;
    private javax.swing.JButton tblAnaminase;
    private javax.swing.JButton tblDocumentos;
    private javax.swing.JButton tblPerfilPaciente;
    private javax.swing.JButton tblProntuario;
    // End of variables declaration//GEN-END:variables
}
