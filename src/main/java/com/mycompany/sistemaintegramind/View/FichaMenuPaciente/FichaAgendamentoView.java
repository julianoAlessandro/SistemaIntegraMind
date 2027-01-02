/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.sistemaintegramind.View.FichaMenuPaciente;

import com.mycompany.sistemaintegramind.Model.dao.impl.AgendamentoJPA;
import com.mycompany.sistemaintegramind.Model.dao.impl.PacienteJPA;
import com.mycompany.sistemaintegramind.Model.entidades.Agendamento;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPacienteAgendamentoDocumento;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPagamento;
import com.mycompany.sistemaintegramind.Model.entidades.GerenciadorDeCarregamentoEFormatacaoDaTabelaDeAgendamentos;
import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.View.Componentes.TabelaEstilo;
import com.mycompany.sistemaintegramind.View.EditarExcluirAgendamento.EditarAgendamentoView;
import com.mycompany.sistemaintegramind.util.Utilitarios.AtualizarHeaderFichaPaciente;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.SwingWorker;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import static javax.swing.JOptionPane.YES_NO_OPTION;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author guilh
 */
public class FichaAgendamentoView extends javax.swing.JPanel {

    private DefaultTableModel modeloTabelaListarTodosAgendamentos;
    private AgendamentoJPA agendamentojpa = new AgendamentoJPA();
    private Paciente paciente;

    //2026-12-30 Guilherme: Controle de recarregamento assíncrono para evitar travar a interface ao trocar para a aba Agendamento
    private static final long INTERVALO_RECARGA_SILENCIOSA_MS = 5_000L;
    private Long ultimoPacienteCarregadoId = null;
    private long ultimoCarregamentoMs = 0L;
    private boolean recarregandoAssincrono = false;

    public FichaAgendamentoView(Paciente paciente) {
        this.paciente = paciente;
        initComponents();
        //2026-12-15 Juliano: Definindo paciente selecionado no cabeçalho
        seletorPacienteHeader.setPacienteSelecionado(this.paciente);

        //2026-12-15 Juliano: Carregando pacientes ativos na lista suspensa
        PacienteJPA pacienteJPA = new PacienteJPA();

        //2026-12-15 Juliano: Listando todos os pacientes na lista suspensa
        seletorPacienteHeader.setListaPacientes(pacienteJPA.listarPacientes());
        TabelaEstilo.aplicar(tblListarAgendamentosDeUmPaciente);

        tblListarAgendamentosDeUmPaciente.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("ENTROU NO MOUSE CLICKED");

                AgendamentoJPA agendamentojpa = new AgendamentoJPA();

                int linha = tblListarAgendamentosDeUmPaciente.rowAtPoint(e.getPoint());
                int coluna = tblListarAgendamentosDeUmPaciente.columnAtPoint(e.getPoint());
                System.out.println("Linha: " + linha);
                System.out.println("Coluna: " + coluna);

                if (linha >= 0 && coluna == 6) {
                    System.out.println("Clicou no relogio");
                    Long codigoAgendamentoPaciente = (Long) tblListarAgendamentosDeUmPaciente.getValueAt(linha, 0);
                    System.out.println("Código detectado ----> " + codigoAgendamentoPaciente);
                    Agendamento agendamentoatualizar = agendamentojpa.buscarPorId(codigoAgendamentoPaciente);
                    if (agendamentoatualizar.getStatuspagamento() == StatusPagamento.PENDENTE) {
                        agendamentoatualizar.setStatuspagamento(StatusPagamento.PAGO);
                        agendamentojpa.atualizarAgendamento(agendamentoatualizar);
                        System.out.println("Status alterado para PAGO com sucesso!!!");
                        //2026-09-14 Juliano: Alterando visualmente o icone e o texto
                        ImageIcon check = new ImageIcon(
                                getClass().getResource("/imagens/certoAgendamento.png")
                        );

                        modeloTabelaListarTodosAgendamentos.setValueAt(
                                "<html><font color='green'><b>PAGO</b></font></html>",
                                linha,
                                5
                        );
                        modeloTabelaListarTodosAgendamentos.setValueAt(check, linha, 6);

                        tblListarAgendamentosDeUmPaciente.repaint();
                    }

                }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        tblListarAgendamentosDeUmPaciente = new javax.swing.JTable();

        pnlCabecalho.setBackground(new java.awt.Color(249, 252, 251));

        circularIconHeader.setBackground(new java.awt.Color(214, 237, 226));
        circularIconHeader.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/MenuPacienteIcons/calendar_green.png"))); // NOI18N
        circularIconHeader.setCustomCircleSize(64);
        circularIconHeader.setIconHeight(36);
        circularIconHeader.setIconWidth(36);
        circularIconHeader.setShadowBlur(0);

        lblTituloPagina.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTituloPagina.setForeground(new java.awt.Color(13, 82, 65));
        lblTituloPagina.setText("Agendamentos");

        lblSubtituloPagina.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtituloPagina.setForeground(new java.awt.Color(82, 107, 97));
        lblSubtituloPagina.setText("Consultas, datas e histórico de atendimentos do paciente");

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

        tblListarAgendamentosDeUmPaciente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblListarAgendamentosDeUmPaciente.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tblListarAgendamentosDeUmPacienteAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        tblListarAgendamentosDeUmPaciente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblListarAgendamentosDeUmPacienteMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblListarAgendamentosDeUmPaciente);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCabecalho, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 811, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlCabecalho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );
    }// </editor-fold>//GEN-END:initComponents


    private void tblListarAgendamentosDeUmPacienteAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tblListarAgendamentosDeUmPacienteAncestorAdded
        //2026-12-30 Guilherme: Evita consulta síncrona repetida na EDT toda vez que o usuário volta para esta aba
        if (paciente == null) {
            return;
        }
        Long idAtual = paciente.getId();
        boolean mesmoPaciente = Objects.equals(ultimoPacienteCarregadoId, idAtual);
        long decorrido = System.currentTimeMillis() - ultimoCarregamentoMs;
        if (mesmoPaciente && ultimoCarregamentoMs > 0L && decorrido < INTERVALO_RECARGA_SILENCIOSA_MS) {
            return;
        }
        recarregarAgendamentoAssincrono(paciente);
    }//GEN-LAST:event_tblListarAgendamentosDeUmPacienteAncestorAdded

    private void tblListarAgendamentosDeUmPacienteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblListarAgendamentosDeUmPacienteMouseClicked
        int linha = tblListarAgendamentosDeUmPaciente.rowAtPoint(evt.getPoint());
        int coluna = tblListarAgendamentosDeUmPaciente.columnAtPoint(evt.getPoint());
        Long CodigoId = (Long) tblListarAgendamentosDeUmPaciente.getValueAt(linha, 0);

        Agendamento agendamento = new Agendamento();
        AgendamentoJPA agendamentojpa = new AgendamentoJPA();

        //2026-09-18 Juliano: Editar um registro já agendado
        if (linha >= 0 && coluna == 9) {
            System.out.println("Clicou para editar um registro já agendado");

            Agendamento objetoAgendamentoLinhaSelecionado = agendamentojpa.buscarPorId(CodigoId);

            //2026-09-14 Juliano: Abrindo o modal com a referência do objeto selecionado
            EditarAgendamentoView telaeditar = new EditarAgendamentoView(objetoAgendamentoLinhaSelecionado);

            JDialog dialog = new JDialog();
            dialog.setTitle("Editar Agendamento do Paciente - " + objetoAgendamentoLinhaSelecionado.getPaciente().getNome());
            dialog.setModal(true);
            dialog.setContentPane(telaeditar);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
            GerenciadorDeCarregamentoEFormatacaoDaTabelaDeAgendamentos.atualizartabelaAgendamento(new ArrayList<>(), modeloTabelaListarTodosAgendamentos, tblListarAgendamentosDeUmPaciente, paciente);

        } //2026-09-18 Juliano: Excluindo um registro já cadastrado
        else if (linha >= 0 && coluna == 10) {
            System.out.println("Clicou para poder excluir um agendamento!!!");
            int confirmacao = JOptionPane.showConfirmDialog(
                    this,
                    "Você realmente deseja excluir este Agendamento?",
                    "Confirmar Exclusão",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirmacao == YES_NO_OPTION) {
                Agendamento agendamentoexclusao = agendamentojpa.buscarPorId(CodigoId);
                agendamentoexclusao.setStatusPacienteAgendamento(StatusPacienteAgendamentoDocumento.INATIVO);
                agendamentojpa.atualizarAgendamento(agendamentoexclusao);
                GerenciadorDeCarregamentoEFormatacaoDaTabelaDeAgendamentos.atualizartabelaAgendamento(new ArrayList<>(), modeloTabelaListarTodosAgendamentos, tblListarAgendamentosDeUmPaciente, paciente);
                JOptionPane.showMessageDialog(
                        this,
                        "Agendamento excluído com sucesso!",
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE
                );

            }

        }
    }//GEN-LAST:event_tblListarAgendamentosDeUmPacienteMouseClicked

    //2026-12-16 Juliano: Atualizando documentos pacientes
    public void atualizarAgendamentoPorPacienteSelecionado(Paciente novoPaciente) {

        this.paciente = novoPaciente;
          //2026-12-16 Juliano: Atualizando cabeçalho
        AtualizarHeaderFichaPaciente.atualizarHeaderPaciente(novoPaciente, seletorPacienteHeader);

        recarregarAgendamentoPorPaciente(novoPaciente);

    }

    //2026-12-30 Guilherme: Executa a busca de agendamentos fora da EDT para troca de aba instantânea
    private void recarregarAgendamentoAssincrono(Paciente pacienteAlvo) {
        if (pacienteAlvo == null || recarregandoAssincrono) {
            return;
        }
        recarregandoAssincrono = true;
        final Long idAlvo = pacienteAlvo.getId();
        new SwingWorker<List<Agendamento>, Void>() {
            @Override
            protected List<Agendamento> doInBackground() {
                return agendamentojpa.listarAgendamentosPorPacientes(pacienteAlvo);
            }

            @Override
            protected void done() {
                recarregandoAssincrono = false;
                try {
                    if (paciente == null || !Objects.equals(paciente.getId(), idAlvo)) {
                        return;
                    }
                    List<Agendamento> agendamentos = get();
                    aplicarAgendamentosNaTabela(agendamentos, idAlvo);
                } catch (Exception e) {
                    System.err.println("Erro ao recarregar agendamentos do paciente: " + e.getMessage());
                }
            }
        }.execute();
    }

    //2026-12-30 Guilherme: Aplica a lista já consultada na JTable mantendo formatação e ícones originais
    private void aplicarAgendamentosNaTabela(List<Agendamento> agendamentos, Long pacienteId) {
        //2026-10-03 Juliano: definindo os campos que estarão na minha tabela
        modeloTabelaListarTodosAgendamentos = GerenciadorDeCarregamentoEFormatacaoDaTabelaDeAgendamentos.formatarTabelaAgendamento(modeloTabelaListarTodosAgendamentos);

        //2026-10-03 Juliano: Utilizando a definição criada anteriormente
        tblListarAgendamentosDeUmPaciente.setModel(modeloTabelaListarTodosAgendamentos);

        // 2026-10-03 Juliano: Limpando as linhas existentes
        modeloTabelaListarTodosAgendamentos.setRowCount(0);

        //2026-10-03 Juliano: Definindo os icones presentes na minha tabela
        GerenciadorDeCarregamentoEFormatacaoDaTabelaDeAgendamentos.configurarIconesDasColunasDaTabelaAgendamento(tblListarAgendamentosDeUmPaciente);

        //2026-10-03 Juliano: Carregando os agendamentos na tabela
        GerenciadorDeCarregamentoEFormatacaoDaTabelaDeAgendamentos.carregarAgendamento(modeloTabelaListarTodosAgendamentos, agendamentos);

        this.ultimoPacienteCarregadoId = pacienteId;
        this.ultimoCarregamentoMs = System.currentTimeMillis();
    }

    private void recarregarAgendamentoPorPaciente(Paciente novoPaciente) {
        //2026-10-03 Juliano: Buscando os agendamentos
        List<Agendamento> agendamentos = agendamentojpa.listarAgendamentosPorPacientes(novoPaciente);
        aplicarAgendamentosNaTabela(agendamentos, novoPaciente != null ? novoPaciente.getId() : null);
    }

    public com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader getSeletorPacienteHeader() {
        return seletorPacienteHeader;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblListarAgendamentosDeUmPaciente;
        private com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel circularIconHeader;
    private javax.swing.JLabel lblSubtituloPagina;
    private javax.swing.JLabel lblTituloPagina;
    private javax.swing.JPanel pnlCabecalho;
    private com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader seletorPacienteHeader;
    // End of variables declaration//GEN-END:variables
}
