
package com.mycompany.sistemaintegramind.SegurancaLicenca;

import com.mycompany.sistemaintegramind.SegurancaLicenca.ValidadorTokenRSA.DadosLicenca;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.prefs.Preferences;

public class LicencaService {

    private static final String CHAVE_ULTIMA_DATA = "ultima_data_confiavel";
    private static final String CHAVE_BLOQUEIO = "bloqueio_retrocesso";

    private final ValidadorTokenRSA validadorTokenRSA;
    private final Preferences preferencias;

    public LicencaService() {
        this.validadorTokenRSA = new ValidadorTokenRSA();
        this.preferencias = Preferences.userNodeForPackage(LicencaService.class);
    }

    /**
     * Verifica se o relógio do computador sofreu retrocesso.
     * A última data válida fica registrada no Java Preferences.
     */
    private boolean verificarRelogio() {

        try {
            LocalDate hoje = LocalDate.now();

            long ultimaData = preferencias.getLong(CHAVE_ULTIMA_DATA, -1);
            boolean bloqueado = preferencias.getBoolean(CHAVE_BLOQUEIO, false);

            // Se já existe bloqueio, não libera o acesso normal.
            // A revalidação deverá acontecer pelo método ativarLicenca().
            if (bloqueado) {
                return false;
            }

            // Primeira execução: ainda não existe data registrada.
            if (ultimaData == -1) {
                preferencias.putLong(
                    CHAVE_ULTIMA_DATA,
                    hoje.toEpochDay()
                );

                preferencias.flush();
                return true;
            }

            LocalDate dataRegistrada = LocalDate.ofEpochDay(ultimaData);

            // Detectou retrocesso da data.
            if (hoje.isBefore(dataRegistrada)) {

                preferencias.putBoolean(CHAVE_BLOQUEIO, true);
                preferencias.flush();

                return false;
            }

            // Atualiza a última data quando o relógio avançar.
            if (hoje.isAfter(dataRegistrada)) {

                preferencias.putLong(
                    CHAVE_ULTIMA_DATA,
                    hoje.toEpochDay()
                );

                preferencias.flush();
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Verifica se a licença está válida e se o relógio não sofreu retrocesso.
     */
    public boolean verificarLicenca(Licenca licenca) {

        if (licenca == null) {
            return false;
        }

        try {

            if (!verificarRelogio()) {
                return false;
            }

            if (!validadorTokenRSA.validarToken(licenca.getToken())) {
                return false;
            }

            DadosLicenca dados =
                validadorTokenRSA.extrairDadosToken(licenca.getToken());

            // Confere os dados do token com os dados salvos localmente.
            if (!dados.clinicaId().equals(licenca.getClinicaId())) {
                return false;
            }

            if (!dados.pagamentoId().equals(licenca.getPagamentoId())) {
                return false;
            }

            if (!dados.dataInicio().equals(licenca.getDataInicio())) {
                return false;
            }

            if (!dados.dataVencimento().equals(licenca.getDataVencimento())) {
                return false;
            }

            LocalDate hoje = LocalDate.now();

            if (hoje.isBefore(dados.dataInicio())) {
                return false;
            }

            if (hoje.isAfter(dados.dataVencimento())) {
                return false;
            }

            return "ATIVA".equals(licenca.getStatus());

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Ativa ou revalida a licença.
     *
     * Se houver bloqueio por retrocesso, exige:
     * - relógio restaurado para a última data registrada ou posterior;
     * - o mesmo token que já está cadastrado localmente;
     * - assinatura RSA válida;
     * - licença dentro do período de validade.
     */
    public boolean ativarLicenca(String token) {

        try {

            if (token == null || token.trim().isEmpty()) {
                return false;
            }

            token = token.trim();

            // Primeiro verifica a assinatura do token.
            if (!validadorTokenRSA.validarToken(token)) {
                return false;
            }

            DadosLicenca dados =
                validadorTokenRSA.extrairDadosToken(token);

            LocalDate hoje = LocalDate.now();

            // Confere o período de validade da licença.
            if (hoje.isBefore(dados.dataInicio())
                    || hoje.isAfter(dados.dataVencimento())) {
                return false;
            }

            long ultimaData =
                preferencias.getLong(CHAVE_ULTIMA_DATA, -1);

            boolean bloqueado =
                preferencias.getBoolean(CHAVE_BLOQUEIO, false);

            // Se existe uma data registrada, não permite retrocesso.
            if (ultimaData != -1) {

                LocalDate dataRegistrada =
                    LocalDate.ofEpochDay(ultimaData);

                if (hoje.isBefore(dataRegistrada)) {

                    preferencias.putBoolean(CHAVE_BLOQUEIO, true);
                    preferencias.flush();

                    return false;
                }
            }

            // Se houve bloqueio, exige revalidação com o mesmo token.
            if (bloqueado) {

                if (ultimaData == -1) {
                    return false;
                }

                Licenca licencaAtual =
                    new LicencaRepository().buscarLicenca();

                if (licencaAtual == null) {
                    return false;
                }

                if (!Objects.equals(
                        licencaAtual.getToken(),
                        token)) {
                    return false;
                }
            }

            // Prepara os dados da licença.
            Licenca licenca = new Licenca();

            licenca.setToken(token);
            licenca.setClinicaId(dados.clinicaId());
            licenca.setPagamentoId(dados.pagamentoId());
            licenca.setDataInicio(dados.dataInicio());
            licenca.setDataVencimento(dados.dataVencimento());
            licenca.setDataAtivacao(hoje);
            licenca.setStatus("ATIVA");

            // Salva ou atualiza a licença no banco local.
            new LicencaRepository().salvarOuAtualizar(licenca);

            // Registra a data atual como última data confiável.
            preferencias.putLong(
                CHAVE_ULTIMA_DATA,
                hoje.toEpochDay()
            );

            // Libera o bloqueio após a revalidação válida.
            preferencias.putBoolean(CHAVE_BLOQUEIO, false);

            preferencias.flush();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Informa se existe bloqueio por retrocesso da data.
     */
    public boolean isBloqueioPorRetrocesso() {

        return preferencias.getBoolean(CHAVE_BLOQUEIO, false);
    }

    /**
     * Calcula quantos dias faltam para o vencimento.
     */
    public long calcularDiasRestantes(Licenca licenca) {

        if (licenca == null || licenca.getDataVencimento() == null) {
            return -1;
        }

        if (!verificarRelogio()) {
            return -1;
        }

        return ChronoUnit.DAYS.between(
            LocalDate.now(),
            licenca.getDataVencimento()
        );
    }
}
