/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemaintegramind.util.Utilitarios;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class FormatarTabelas {

    public static DefaultTableModel formatarTabelaProdutosModal() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Id",
                    "Nome",
                    "Código",
                    "Quantidade",
                    "Preço"
                },
                0
        );

        return modelo;
    }

    public static DefaultTableModel formatarTabelaClientesModal() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Id",
                    "Nome",
                    "Nome_Fantasia"

                },
                0
        );

        return modelo;
    }

    public static DefaultTableModel formatarTabelaVendas() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Código",
                    "Nome",
                    "Quantidade",
                    "Preço",
                    "SubTotal"

                },
                0
        );

        return modelo;
    }

    public static DefaultTableModel formatarTabelaControleEstoque() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Produto",
                    "Data_Criação",
                    "Data_Atualização",
                    "Quantidade",
                    "Movimentação"

                },
                0
        );

        return modelo;
    }

    public static DefaultTableModel formatarTabelaListarDocumentosSaida() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Venda",
                    "Cliente",
                    "Venda_Realizada"

                },
                0
        );

        return modelo;
    }

    public static DefaultTableModel formatarTabelaLançamentoVenda(JTable tblListarPagamentos) {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Cliente",
                    "Meio_Pagamento",
                    "Valor"

                },
                0
        );
        tblListarPagamentos.setModel(modelo);

        return modelo;
    }

    public static DefaultTableModel formatarTabelaListarMovimentacaoFinanceiraPaciente() {

        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        modelo.setColumnIdentifiers(new Object[]{
            "Código Agendamento",
            "Nome",
            "Data do Pagamento",
            "Valor"
        });

        return modelo;
    }
    
    public static DefaultTableModel formatarTabelaListarPacientes(){
           //2025-11-22 Juliano definindo o nome das colunas da tabela
        //2026-12-28 Guilherme: Impede edição das células da tabela de listagem (evita selecionar/editar a célula ao clicar no botão Ficha)
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{
                    "Nome",
                    "id",
                    "CPF",
                    "E-mail",
                    "Celular",
                    "Telefone Urgência",
                    "Telefone Fixo",
                    "Rua",
                    "Bairro",
                    "Complemento",
                    "Número",
                    "Ficha",
                    "Contato"
                  
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return modelo;
    }
}
