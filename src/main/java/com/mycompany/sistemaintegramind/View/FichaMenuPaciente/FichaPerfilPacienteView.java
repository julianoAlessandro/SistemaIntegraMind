package com.mycompany.sistemaintegramind.View.FichaMenuPaciente;

import com.mycompany.sistemaintegramind.Model.dao.impl.PacienteJPA;
import java.awt.Color;
import javax.swing.BorderFactory;
import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.util.Utilitarios.AtualizarHeaderFichaPaciente;
import javax.swing.Timer;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.Sexo;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.EstadosBrasileiros;

public class FichaPerfilPacienteView extends javax.swing.JPanel {

    private Paciente paciente;

    //2026-12-22 Juliano: Controle do salvamento automático
    private Timer timerSalvamentoAutomatico;

    //2026-12-22 Juliano: Controle do carregamento do paciente
    private boolean carregandoPaciente = false;

    public FichaPerfilPacienteView(Paciente paciente) {
        this.paciente = paciente;
        initComponents();

        //2026-12-15 Juliano: Definindo paciente selecionado no cabeçalho
        seletorPacienteHeader.setPacienteSelecionado(this.paciente);

        //2026-12-15 Juliano: Carregando pacientes ativos na lista suspensa
        PacienteJPA pacienteJPA = new PacienteJPA();

        //2026-12-15 Juliano: Listando todos os pacientes na lista suspensa
        seletorPacienteHeader.setListaPacientes(pacienteJPA.listarPacientes());

        //2026-10-01 Juliano: Tratando informaçoes de entrada(INICIO)
        String datanascimento = String.valueOf(paciente.getDataNascimento());
        String sexo = String.valueOf(paciente.getSexo());
        String estado = String.valueOf(paciente.getEstado());
        //2026-10-01 Juliano: Tratando informaçoes de entrada(FIM)

        //2026-10-01 Juliano: Informações básicas
        txtNome.setText(paciente.getNome());
        txtDataNascimento.setText(datanascimento);
        txtCPF.setText(paciente.getCpf());
        txtSexo.setText(sexo);
        txtProfissao.setText(paciente.getProfissao());
        //2027-01-02 Guilherme: Configura campo Idade somente leitura e calcula automaticamente a partir da data de nascimento
        configurarCampoIdade();
        atualizarIdadePorData(paciente.getDataNascimento());

        //2026-10-01 Juliano: Contatos
        txtTelefoneCelular.setText(paciente.getTelefoneCelular());
        txtTelefoneFixo.setText(paciente.getTelefoneFixo());
        txtEmail.setText(paciente.getEmail());

        //2026-10-01 Juliano: Contatos de Emergência
        txtTelefoneCelularEmergencia01.setText(paciente.getTelefoneUrgencia());

        //2026-10-01 Juliano: Endereço
        txtCEP.setText(paciente.getCep());
        txtComplemento.setText(paciente.getComplemento());
        txtBairro.setText(paciente.getBairro());
        txtRua.setText(paciente.getRua());
        txtNumero.setText(paciente.getNumero());
        txtCidade.setText(paciente.getCidade());
        txtEstado.setText(estado);

        //2026-12-22 Juliano: Ativando o salvamento automático
        configurarSalvamentoAutomatico();

    }

    //2026-12-22 Juliano: Monitorando alterações no perfil do paciente
    private void monitorarAlteracoesPerfil(JTextField campo) {

        campo.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                agendarSalvamentoAutomatico();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                agendarSalvamentoAutomatico();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                agendarSalvamentoAutomatico();
            }
        });
    }

    //2026-12-22 Juliano: Aguardando o usuário terminar de digitar
    private void agendarSalvamentoAutomatico() {

        if (carregandoPaciente) {
            return;
        }

        if (timerSalvamentoAutomatico != null) {
            timerSalvamentoAutomatico.restart();
        }
    }

    //2026-12-22 Juliano: Configurando o salvamento automático do perfil
    private void configurarSalvamentoAutomatico() {

        timerSalvamentoAutomatico = new Timer(2000, e -> {

            if (!carregandoPaciente && paciente != null) {

                salvarPerfilAutomaticamente();

            }

        });

        timerSalvamentoAutomatico.setRepeats(false);

        //2026-12-22 Juliano: Monitorando os dados pessoais
        monitorarAlteracoesPerfil(txtNome);
        monitorarAlteracoesPerfil(txtDataNascimento);
        //2027-01-02 Guilherme: Recalcula a idade em tempo real quando a data de nascimento é alterada
        txtDataNascimento.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarIdadePorTexto(txtDataNascimento.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarIdadePorTexto(txtDataNascimento.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarIdadePorTexto(txtDataNascimento.getText());
            }
        });
        monitorarAlteracoesPerfil(txtCPF);
        monitorarAlteracoesPerfil(txtSexo);
        monitorarAlteracoesPerfil(txtProfissao);

        //2026-12-22 Juliano: Monitorando os contatos
        monitorarAlteracoesPerfil(txtTelefoneCelular);
        monitorarAlteracoesPerfil(txtTelefoneFixo);
        monitorarAlteracoesPerfil(txtEmail);
        monitorarAlteracoesPerfil(txtTelefoneCelularEmergencia01);
        monitorarAlteracoesPerfil(txtTelefoneCelularEmergencia02);

        //2026-12-22 Juliano: Monitorando o endereço
        monitorarAlteracoesPerfil(txtCEP);
        monitorarAlteracoesPerfil(txtComplemento);
        monitorarAlteracoesPerfil(txtBairro);
        monitorarAlteracoesPerfil(txtRua);
        monitorarAlteracoesPerfil(txtNumero);
        monitorarAlteracoesPerfil(txtCidade);
        monitorarAlteracoesPerfil(txtEstado);

    }

    //2026-12-22 Juliano: Atualizando perfil do paciente selecionado
    public void atualizarPerfilPacientePorPacienteSelecionado(Paciente novoPaciente) {

        //2026-12-22 Juliano: Salvando alterações pendentes do paciente anterior
        if (timerSalvamentoAutomatico != null
                && timerSalvamentoAutomatico.isRunning()) {

            timerSalvamentoAutomatico.stop();

            salvarPerfilAutomaticamente();
        }

        //2026-12-22 Juliano: Impedindo o salvamento durante o carregamento
        carregandoPaciente = true;

        try {

            this.paciente = novoPaciente;

            //2026-12-16 Juliano: Atualizando cabeçalho
            AtualizarHeaderFichaPaciente.atualizarHeaderPaciente(
                    novoPaciente, seletorPacienteHeader);

            preencherDadosPaciente(novoPaciente);

        } finally {

            //2026-12-22 Juliano: Liberando o salvamento automático
            carregandoPaciente = false;

        }

    }

    //2026-12-22 Juliano: Preenchendo informações do paciente na ficha
    private void preencherDadosPaciente(Paciente paciente) {

        String datanascimento = paciente.getDataNascimento() != null
                ? paciente.getDataNascimento().toString() : "";

        String sexo = paciente.getSexo() != null
                ? paciente.getSexo().name() : "";

        String estado = paciente.getEstado() != null
                ? paciente.getEstado().name() : "";

        //2026-12-15 Juliano: Informações básicas
        txtNome.setText(paciente.getNome());
        txtDataNascimento.setText(datanascimento);
        txtCPF.setText(paciente.getCpf());
        txtSexo.setText(sexo);
        txtProfissao.setText(paciente.getProfissao());
        //2027-01-02 Guilherme: Atualiza a idade calculada ao trocar de paciente
        atualizarIdadePorData(paciente.getDataNascimento());

        //2026-12-15 Juliano: Contatos
        txtTelefoneCelular.setText(paciente.getTelefoneCelular());
        txtTelefoneFixo.setText(paciente.getTelefoneFixo());
        txtEmail.setText(paciente.getEmail());

        // Contatos de emergência
        txtTelefoneCelularEmergencia01.setText(
                paciente.getTelefoneUrgencia());

        // Endereço
        txtCEP.setText(paciente.getCep());
        txtComplemento.setText(paciente.getComplemento());
        txtBairro.setText(paciente.getBairro());
        txtRua.setText(paciente.getRua());
        txtNumero.setText(paciente.getNumero());
        txtCidade.setText(paciente.getCidade());
        txtEstado.setText(estado);
    }
    //2027-01-02 Guilherme: Estiliza o campo Idade como somente leitura calculado automaticamente
    private void configurarCampoIdade() {
        txtIdade.setEditable(false);
        txtIdade.setBackground(new Color(241, 245, 249));
        txtIdade.setForeground(new Color(15, 23, 42));
    }

    //2027-01-02 Guilherme: Calcula e formata a idade a partir de LocalDate
    private void atualizarIdadePorData(LocalDate dataNascimento) {
        txtIdade.setText(calcularIdadeFormatada(dataNascimento));
    }

    //2027-01-02 Guilherme: Interpreta a data digitada (yyyy-MM-dd ou dd/MM/yyyy) e atualiza o campo Idade
    private void atualizarIdadePorTexto(String textoData) {
        if (textoData == null) {
            txtIdade.setText("");
            return;
        }
        String limpo = textoData.trim();
        if (limpo.isEmpty() || "null".equalsIgnoreCase(limpo)) {
            txtIdade.setText("");
            return;
        }
        LocalDate parsed = null;
        try {
            parsed = LocalDate.parse(limpo);
        } catch (DateTimeParseException ignored) {
            try {
                parsed = LocalDate.parse(limpo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (DateTimeParseException ignored2) {
            }
        }
        txtIdade.setText(calcularIdadeFormatada(parsed));
    }

    //2027-01-02 Guilherme: Retorna a idade formatada em anos (ou meses/dias para menores de 1 ano)
    private static String calcularIdadeFormatada(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            return "";
        }
        LocalDate hoje = LocalDate.now();
        if (dataNascimento.isAfter(hoje)) {
            return "";
        }
        Period periodo = Period.between(dataNascimento, hoje);
        int anos = periodo.getYears();
        if (anos >= 1) {
            return anos == 1 ? "1 ano" : anos + " anos";
        }
        int meses = periodo.getMonths();
        if (meses >= 1) {
            return meses == 1 ? "1 mês" : meses + " meses";
        }
        int dias = periodo.getDays();
        return dias == 1 ? "1 dia" : dias + " dias";
    }

//2026-12-22 Juliano: Salvando automaticamente o perfil do paciente
private void salvarPerfilAutomaticamente() {

    if (paciente == null || carregandoPaciente) {
        return;
    }

    try {

        //2026-12-22 Juliano: Validando data de nascimento
        LocalDate dataNascimento = null;

        String data = txtDataNascimento.getText().trim();

        if (!data.isEmpty()) {

            try {

                dataNascimento = LocalDate.parse(data);

            } catch (Exception e) {

                System.out.println("Aguardando data de nascimento válida.");
                return;

            }

        }

        //2026-12-22 Juliano: Convertendo sexo
        Sexo sexo = null;

        if (!txtSexo.getText().trim().isEmpty()) {

            sexo = Sexo.valueOf(
                    txtSexo.getText().trim());

        }

        //2026-12-22 Juliano: Convertendo estado
        EstadosBrasileiros estado = null;

        if (!txtEstado.getText().trim().isEmpty()) {

            estado = EstadosBrasileiros.valueOf(
                    txtEstado.getText().trim());

        }

        //2026-12-22 Juliano: Informações básicas
        paciente.setNome(txtNome.getText().trim());
        paciente.setDataNascimento(dataNascimento);
        paciente.setCpf(txtCPF.getText().trim());
        paciente.setSexo(sexo);
        paciente.setProfissao(txtProfissao.getText().trim());

        //2026-12-22 Juliano: Contatos
        paciente.setTelefoneCelular(
                txtTelefoneCelular.getText().trim());

        paciente.setTelefoneFixo(
                txtTelefoneFixo.getText().trim());

        paciente.setEmail(
                txtEmail.getText().trim());

        //2026-12-22 Juliano: Contato de emergência
        paciente.setTelefoneUrgencia(
                txtTelefoneCelularEmergencia01.getText().trim());

        //2026-12-22 Juliano: Endereço
        paciente.setCep(txtCEP.getText().trim());
        paciente.setComplemento(txtComplemento.getText().trim());
        paciente.setBairro(txtBairro.getText().trim());
        paciente.setRua(txtRua.getText().trim());
        paciente.setNumero(txtNumero.getText().trim());
        paciente.setCidade(txtCidade.getText().trim());
        paciente.setEstado(estado);

        //2026-12-22 Juliano: Atualizando paciente no banco
        PacienteJPA pacienteJPA = new PacienteJPA();

        pacienteJPA.atualizarPaciente(paciente);

        System.out.println("Salvamento automático solicitado: "
                + paciente.getNome());

    } catch (Exception e) {

        System.out.println("Erro ao atualizar o perfil do paciente.");
        e.printStackTrace();

    }

}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlCabecalho = new javax.swing.JPanel();
        circularIconHeader = new com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel();
        lblTituloPagina = new javax.swing.JLabel();
        lblSubtituloPagina = new javax.swing.JLabel();
        seletorPacienteHeader = new com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader();
        container1 = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        jLabel5 = new javax.swing.JLabel();
        txtSexo = new javax.swing.JTextField();
        txtNome = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtProfissao = new javax.swing.JTextField();
        txtDataNascimento = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtCPF = new javax.swing.JTextField();
        lblIdade = new javax.swing.JLabel();
        txtIdade = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        container2 = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        jLabel1 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtTelefoneFixo = new javax.swing.JTextField();
        txtTelefoneCelular = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        container3 = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        jLabel18 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtCEP = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtBairro = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtEstado = new javax.swing.JTextField();
        txtRua = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        txtCidade = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtComplemento = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        container4 = new com.mycompany.sistemaintegramind.View.Componentes.Container();
        jLabel21 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        txtTelefoneCelularEmergencia01 = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        txtTelefoneCelularEmergencia02 = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();

        setBackground(new java.awt.Color(221, 223, 237));
        setLayout(new java.awt.GridBagLayout());

        pnlCabecalho.setBackground(new java.awt.Color(249, 252, 251));

        circularIconHeader.setBackground(new java.awt.Color(214, 237, 226));
        circularIconHeader.setCustomCircleSize(64);
        circularIconHeader.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/MenuPacienteIcons/paciente_green.png"))); // NOI18N
        circularIconHeader.setIconHeight(36);
        circularIconHeader.setIconWidth(36);
        circularIconHeader.setShadowBlur(0);

        lblTituloPagina.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTituloPagina.setForeground(new java.awt.Color(13, 82, 65));
        lblTituloPagina.setText("Perfil do Paciente");

        lblSubtituloPagina.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtituloPagina.setForeground(new java.awt.Color(82, 107, 97));
        lblSubtituloPagina.setText("Dados pessoais, contatos e endereço do paciente");

        seletorPacienteHeader.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                seletorPacienteHeaderAncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });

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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 474, Short.MAX_VALUE)
                .addComponent(seletorPacienteHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 315, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29))
        );
        pnlCabecalhoLayout.setVerticalGroup(
            pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(seletorPacienteHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(circularIconHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblTituloPagina)
                        .addGap(2, 2, 2)
                        .addComponent(lblSubtituloPagina)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        add(pnlCabecalho, gridBagConstraints);

        container1.setLayout(new java.awt.GridBagLayout());

        jLabel5.setText("Sexo");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.ipadx = 48;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container1.add(jLabel5, gridBagConstraints);

        txtSexo.addActionListener(this::txtSexoActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container1.add(txtSexo, gridBagConstraints);

        txtNome.addActionListener(this::txtNomeActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container1.add(txtNome, gridBagConstraints);

        jLabel2.setText("Data de Nascimento");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        container1.add(jLabel2, gridBagConstraints);

        jLabel4.setText("Profissão");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.ipadx = 13;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        container1.add(jLabel4, gridBagConstraints);

        txtProfissao.addActionListener(this::txtProfissaoActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 15);
        container1.add(txtProfissao, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 15);
        container1.add(txtDataNascimento, gridBagConstraints);

        jLabel3.setText("CPF");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.ipadx = 55;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        container1.add(jLabel3, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        container1.add(txtCPF, gridBagConstraints);

        lblIdade.setText("Idade");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.ipadx = 55;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        container1.add(lblIdade, gridBagConstraints);

        txtIdade.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        container1.add(txtIdade, gridBagConstraints);

        jLabel6.setText("Nome");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.ipadx = 26;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container1.add(jLabel6, gridBagConstraints);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 153, 51));
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/PerfilPacientesIcons/PerfilPaciente_Paciente.png"))); // NOI18N
        jLabel10.setText("Informações Basicas");
        jLabel10.setIconTextGap(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 20, 5);
        container1.add(jLabel10, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        add(container1, gridBagConstraints);

        container2.setMinimumSize(new java.awt.Dimension(532, 350));
        container2.setPreferredSize(new java.awt.Dimension(532, 350));
        container2.setLayout(new java.awt.GridBagLayout());

        jLabel1.setBackground(new java.awt.Color(0, 153, 51));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 153, 51));
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/PerfilPacientesIcons/PerfilPaciente_Telefone.png"))); // NOI18N
        jLabel1.setText("Contatos");
        jLabel1.setIconTextGap(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipadx = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 20, 5);
        container2.add(jLabel1, gridBagConstraints);

        jLabel7.setText("Telefone Fixo");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.ipadx = 12;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container2.add(jLabel7, gridBagConstraints);

        jLabel8.setText("Email");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.ipadx = 30;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container2.add(jLabel8, gridBagConstraints);

        txtTelefoneFixo.addActionListener(this::txtTelefoneFixoActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container2.add(txtTelefoneFixo, gridBagConstraints);

        txtTelefoneCelular.addActionListener(this::txtTelefoneCelularActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container2.add(txtTelefoneCelular, gridBagConstraints);

        txtEmail.addActionListener(this::txtEmailActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container2.add(txtEmail, gridBagConstraints);

        jLabel9.setText("Telefone Celular");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.ipadx = 12;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container2.add(jLabel9, gridBagConstraints);

        jPanel2.setOpaque(false);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        container2.add(jPanel2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
        add(container2, gridBagConstraints);

        container3.setMinimumSize(new java.awt.Dimension(604, 350));
        container3.setPreferredSize(new java.awt.Dimension(604, 350));
        container3.setLayout(new java.awt.GridBagLayout());

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 153, 51));
        jLabel18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/PerfilPacientesIcons/PerfilPaciente_Gps.png"))); // NOI18N
        jLabel18.setText("Endereço");
        jLabel18.setIconTextGap(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 20, 5);
        container3.add(jLabel18, gridBagConstraints);

        jLabel11.setText("CEP");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container3.add(jLabel11, gridBagConstraints);

        txtCEP.addActionListener(this::txtCEPActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container3.add(txtCEP, gridBagConstraints);

        jLabel12.setText("Rua");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container3.add(jLabel12, gridBagConstraints);

        txtBairro.addActionListener(this::txtBairroActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container3.add(txtBairro, gridBagConstraints);

        jLabel13.setText("Número");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container3.add(jLabel13, gridBagConstraints);

        txtNumero.addActionListener(this::txtNumeroActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container3.add(txtNumero, gridBagConstraints);

        jLabel14.setText("UF");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container3.add(jLabel14, gridBagConstraints);

        txtEstado.addActionListener(this::txtEstadoActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container3.add(txtEstado, gridBagConstraints);

        txtRua.addActionListener(this::txtRuaActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container3.add(txtRua, gridBagConstraints);

        jLabel17.setText("Cidade");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container3.add(jLabel17, gridBagConstraints);

        txtCidade.addActionListener(this::txtCidadeActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container3.add(txtCidade, gridBagConstraints);

        jLabel16.setText("Bairro");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container3.add(jLabel16, gridBagConstraints);

        txtComplemento.addActionListener(this::txtComplementoActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container3.add(txtComplemento, gridBagConstraints);

        jLabel15.setText("Complemento");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container3.add(jLabel15, gridBagConstraints);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.VERTICAL;
        gridBagConstraints.weighty = 1.0;
        container3.add(jPanel4, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 10);
        add(container3, gridBagConstraints);

        container4.setMinimumSize(new java.awt.Dimension(0, 300));
        container4.setPreferredSize(new java.awt.Dimension(586, 300));
        container4.setLayout(new java.awt.GridBagLayout());

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 153, 51));
        jLabel21.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/PerfilPacientesIcons/PerfilPaciente_telefoneEmergencia.png"))); // NOI18N
        jLabel21.setText("Contatos de Emergência");
        jLabel21.setIconTextGap(10);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 20, 5);
        container4.add(jLabel21, gridBagConstraints);

        jLabel19.setText("Telefone Celular");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container4.add(jLabel19, gridBagConstraints);

        txtTelefoneCelularEmergencia01.addActionListener(this::txtTelefoneCelularEmergencia01ActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container4.add(txtTelefoneCelularEmergencia01, gridBagConstraints);

        jLabel20.setText("Telefone Celular");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 5, 5);
        container4.add(jLabel20, gridBagConstraints);

        txtTelefoneCelularEmergencia02.addActionListener(this::txtTelefoneCelularEmergencia02ActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.ipadx = 160;
        gridBagConstraints.ipady = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 15);
        container4.add(txtTelefoneCelularEmergencia02, gridBagConstraints);

        jPanel1.setOpaque(false);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 589, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 116, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        container4.add(jPanel1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 10);
        add(container4, gridBagConstraints);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.VERTICAL;
        gridBagConstraints.weighty = 1.0;
        add(jPanel3, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void txtProfissaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtProfissaoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtProfissaoActionPerformed

    private void txtSexoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSexoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSexoActionPerformed

    private void txtTelefoneFixoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefoneFixoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefoneFixoActionPerformed

    private void txtTelefoneCelularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefoneCelularActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefoneCelularActionPerformed

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEmailActionPerformed

    private void txtCEPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCEPActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCEPActionPerformed

    private void txtBairroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBairroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBairroActionPerformed

    private void txtNumeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNumeroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNumeroActionPerformed

    private void txtEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEstadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEstadoActionPerformed

    private void txtComplementoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtComplementoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtComplementoActionPerformed

    private void txtCidadeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCidadeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCidadeActionPerformed

    private void txtRuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRuaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRuaActionPerformed

    private void txtTelefoneCelularEmergencia01ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefoneCelularEmergencia01ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefoneCelularEmergencia01ActionPerformed

    private void txtTelefoneCelularEmergencia02ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefoneCelularEmergencia02ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefoneCelularEmergencia02ActionPerformed

    private void seletorPacienteHeaderAncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_seletorPacienteHeaderAncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_seletorPacienteHeaderAncestorAdded

    private void txtNomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNomeActionPerformed

    }//GEN-LAST:event_txtNomeActionPerformed

    /**
     * Retorna o componente seletor de paciente do cabeçalho para integração
     * (carregar lista via setListaPacientes e recarregar tela via
     * setOnPacienteSelecionado).
     */
    public com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader getSeletorPacienteHeader() {
        return seletorPacienteHeader;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel circularIconHeader;
    private com.mycompany.sistemaintegramind.View.Componentes.Container container1;
    private com.mycompany.sistemaintegramind.View.Componentes.Container container2;
    private com.mycompany.sistemaintegramind.View.Componentes.Container container3;
    private com.mycompany.sistemaintegramind.View.Componentes.Container container4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lblSubtituloPagina;
    private javax.swing.JLabel lblTituloPagina;
    private javax.swing.JPanel pnlCabecalho;
    private com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader seletorPacienteHeader;
    private javax.swing.JTextField txtBairro;
    private javax.swing.JTextField txtCEP;
    private javax.swing.JLabel lblIdade;
    private javax.swing.JTextField txtCPF;
    private javax.swing.JTextField txtIdade;
    private javax.swing.JTextField txtCidade;
    private javax.swing.JTextField txtComplemento;
    private javax.swing.JTextField txtDataNascimento;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtEstado;
    private javax.swing.JTextField txtNome;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtProfissao;
    private javax.swing.JTextField txtRua;
    private javax.swing.JTextField txtSexo;
    private javax.swing.JTextField txtTelefoneCelular;
    private javax.swing.JTextField txtTelefoneCelularEmergencia01;
    private javax.swing.JTextField txtTelefoneCelularEmergencia02;
    private javax.swing.JTextField txtTelefoneFixo;
    // End of variables declaration//GEN-END:variables
}
