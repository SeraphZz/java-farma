package com.farmacia.util;

import com.farmacia.config.DatabaseConfig;
import com.farmacia.security.PasswordUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Popula o banco com dados ficticios para testes/demonstracao.
 * NAO faz parte do fluxo da aplicacao. Executar manualmente.
 */
public class SeedDados {

    public static void main(String[] args) {
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                limpar(c);
                inserirCategorias(c);
                inserirTurnos(c);
                inserirFuncionarios(c);
                inserirGerentes(c);
                inserirFornecedores(c);
                inserirProdutos(c);
                inserirPedidos(c);
                inserirPedidosFornecedor(c);
                c.commit();
                System.out.println("Dados ficticios inseridos com sucesso!");
                System.out.println("Usuarios criados (senha padrao: 123456):");
                System.out.println("  Funcionario: joao@farmacia.com / 123456");
                System.out.println("  Gerente:     maria@farmacia.com / 123456");
                System.out.println("  Dono:        dono@farmacia.com / dono123 (ja existente)");
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        } catch (Exception e) {
            System.err.println("Erro ao popular dados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void limpar(Connection c) throws SQLException {
        String[] tabelas = {
            "itens_pedido_fornecedor", "pedidos_fornecedores",
            "itens_pedido", "pedidos",
            "funcionarios_turnos", "funcionarios", "gerentes",
            "produtos", "categorias", "fornecedores", "turnos",
            "auditoria"
        };
        try (Statement st = c.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String t : tabelas) {
                st.execute("TRUNCATE TABLE " + t);
            }
            // mantem o usuario DONO existente; remove outros usuarios
            st.execute("DELETE FROM usuarios WHERE perfil <> 'DONO'");
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private static void inserirCategorias(Connection c) throws SQLException {
        String[][] cats = {
            {"Analgesicos", "Medicamentos para dor e febre"},
            {"Antibioticos", "Medicamentos para infeccoes bacterianas"},
            {"Vitaminas", "Suplementos vitaminicos"},
            {"Higiene", "Produtos de higiene pessoal"},
            {"Cosmeticos", "Produtos cosmeticos e dermocosmeticos"}
        };
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO categorias (nome, descricao) VALUES (?, ?)")) {
            for (String[] cat : cats) {
                ps.setString(1, cat[0]);
                ps.setString(2, cat[1]);
                ps.executeUpdate();
            }
        }
    }

    private static void inserirTurnos(Connection c) throws SQLException {
        Object[][] turnos = {
            {"Manha", LocalTime.of(6, 0), LocalTime.of(14, 0), "SEG,TER,QUA,QUI,SEX"},
            {"Tarde", LocalTime.of(14, 0), LocalTime.of(22, 0), "SEG,TER,QUA,QUI,SEX"},
            {"Noite", LocalTime.of(22, 0), LocalTime.of(23, 59), "SEG,TER,QUA,QUI,SEX,SAB,DOM"}
        };
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO turnos (nome, hora_inicio, hora_fim, dias_semana, ativo) VALUES (?,?,?,?,1)")) {
            for (Object[] t : turnos) {
                ps.setString(1, (String) t[0]);
                ps.setTime(2, Time.valueOf((LocalTime) t[1]));
                ps.setTime(3, Time.valueOf((LocalTime) t[2]));
                ps.setString(4, (String) t[3]);
                ps.executeUpdate();
            }
        }
    }

    private static void inserirFuncionarios(Connection c) throws SQLException {
        Object[][] funcs = {
            {"Joao Silva", "joao@farmacia.com", "52998224725", "(11) 99999-1111", LocalDate.of(2022, 3, 15), "Atendente", 1},
            {"Ana Souza", "ana@farmacia.com", "11144477735", "(11) 99999-2222", LocalDate.of(2023, 1, 10), "Atendente", 2},
            {"Pedro Santos", "pedro@farmacia.com", "12345678909", "(11) 99999-3333", LocalDate.of(2021, 8, 5), "Farmaceutico", 1}
        };
        for (Object[] f : funcs) {
            int usuarioId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO usuarios (nome, email, senha_hash, perfil, ativo) VALUES (?,?,?,?,1)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, (String) f[0]);
                ps.setString(2, (String) f[1]);
                ps.setString(3, PasswordUtil.hash("123456"));
                ps.setString(4, "FUNCIONARIO");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); usuarioId = rs.getInt(1); }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO funcionarios (usuario_id, nome_completo, cpf, telefone, email, data_admissao, cargo, turno_id, status) VALUES (?,?,?,?,?,?,?,?,?)")) {
                ps.setInt(1, usuarioId);
                ps.setString(2, (String) f[0]);
                ps.setString(3, (String) f[2]);
                ps.setString(4, (String) f[3]);
                ps.setString(5, (String) f[1]);
                ps.setDate(6, Date.valueOf((LocalDate) f[4]));
                ps.setString(7, (String) f[5]);
                ps.setInt(8, (Integer) f[6]);
                ps.setString(9, "ATIVO");
                ps.executeUpdate();
            }
        }
    }

    private static void inserirGerentes(Connection c) throws SQLException {
        Object[][] gers = {
            {"Maria Oliveira", "maria@farmacia.com", "98765432100", "(11) 99999-4444", LocalDate.of(2020, 5, 20)},
            {"Carlos Pereira", "carlos@farmacia.com", "45678912300", "(11) 99999-5555", LocalDate.of(2019, 2, 1)}
        };
        for (Object[] g : gers) {
            int usuarioId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO usuarios (nome, email, senha_hash, perfil, ativo) VALUES (?,?,?,?,1)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, (String) g[0]);
                ps.setString(2, (String) g[1]);
                ps.setString(3, PasswordUtil.hash("123456"));
                ps.setString(4, "GERENTE");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); usuarioId = rs.getInt(1); }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO gerentes (usuario_id, nome_completo, cpf, telefone, email, data_admissao, status) VALUES (?,?,?,?,?,?,?)")) {
                ps.setInt(1, usuarioId);
                ps.setString(2, (String) g[0]);
                ps.setString(3, (String) g[2]);
                ps.setString(4, (String) g[3]);
                ps.setString(5, (String) g[1]);
                ps.setDate(6, Date.valueOf((LocalDate) g[4]));
                ps.setString(7, "ATIVO");
                ps.executeUpdate();
            }
        }
    }

    private static void inserirFornecedores(Connection c) throws SQLException {
        Object[][] forns = {
            {"Distribuidora Farma Ltda", "FarmaDist", "12345678000190", "(11) 3333-1000", "contato@farmadist.com", "Rua A, 100 - Sao Paulo/SP"},
            {"Medicamentos Brasil SA", "MedBrasil", "98765432000155", "(11) 3333-2000", "vendas@medbrasil.com", "Av. B, 200 - Sao Paulo/SP"},
            {"Dermocosmeticos XYZ", "DermoXYZ", "45612378000144", "(11) 3333-3000", "sac@dermoxyz.com", "Rua C, 300 - Sao Paulo/SP"}
        };
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO fornecedores (razao_social, nome_fantasia, cnpj, telefone, email, endereco, ativo) VALUES (?,?,?,?,?,?,1)")) {
            for (Object[] f : forns) {
                ps.setString(1, (String) f[0]);
                ps.setString(2, (String) f[1]);
                ps.setString(3, (String) f[2]);
                ps.setString(4, (String) f[3]);
                ps.setString(5, (String) f[4]);
                ps.setString(6, (String) f[5]);
                ps.executeUpdate();
            }
        }
    }

    private static void inserirProdutos(Connection c) throws SQLException {
        Object[][] prods = {
            {"P001", "Paracetamol 500mg", "Analgesico e antitemico", 1, "7891234567890", "5.00", "12.90", 100, 20, LocalDate.of(2027, 6, 30)},
            {"P002", "Dipirona 1g", "Analgesico potente", 1, "7891234567891", "4.50", "10.50", 15, 25, LocalDate.of(2027, 3, 15)},
            {"P003", "Amoxicilina 500mg", "Antibiotico", 2, "7891234567892", "12.00", "28.90", 50, 10, LocalDate.of(2026, 12, 31)},
            {"P004", "Vitamina C 1000mg", "Suplemento", 3, "7891234567893", "8.00", "19.90", 80, 15, LocalDate.of(2027, 1, 20)},
            {"P005", "Vitamina D", "Suplemento", 3, "7891234567894", "15.00", "35.00", 8, 10, LocalDate.of(2026, 9, 10)},
            {"P006", "Alcool em Gel 500ml", "Higiene", 4, "7891234567895", "6.00", "14.90", 200, 30, null},
            {"P007", "Protetor Solar FPS 50", "Cosmetico", 5, "7891234567896", "25.00", "59.90", 40, 10, LocalDate.of(2026, 10, 25)},
            {"P008", "Ibuprofeno 400mg", "Anti-inflamatorio", 1, "7891234567897", "7.00", "16.90", 60, 15, LocalDate.of(2027, 8, 12)},
            {"P009", "Sabonete Antisseptico", "Higiene", 4, "7891234567898", "2.50", "6.90", 5, 20, LocalDate.of(2028, 1, 1)},
            {"P010", "Xarope Expectorante", "Analgesico", 1, "7891234567899", "9.00", "22.90", 35, 10, LocalDate.of(2026, 6, 5)}
        };
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO produtos (codigo, nome, descricao, categoria_id, codigo_barras, preco_custo, preco_venda, quantidade_estoque, estoque_minimo, data_validade, status) VALUES (?,?,?,?,?,?,?,?,?,?,?)")) {
            for (Object[] p : prods) {
                ps.setString(1, (String) p[0]);
                ps.setString(2, (String) p[1]);
                ps.setString(3, (String) p[2]);
                ps.setInt(4, (Integer) p[3]);
                ps.setString(5, (String) p[4]);
                ps.setBigDecimal(6, new BigDecimal((String) p[5]));
                ps.setBigDecimal(7, new BigDecimal((String) p[6]));
                ps.setInt(8, (Integer) p[7]);
                ps.setInt(9, (Integer) p[8]);
                if (p[9] == null) ps.setNull(10, Types.DATE); else ps.setDate(10, Date.valueOf((LocalDate) p[9]));
                ps.setString(11, "ATIVO");
                ps.executeUpdate();
            }
        }
    }

    private static void inserirPedidos(Connection c) throws SQLException {
        Object[][] pedidos = {
            {"Cliente A", "(11) 98888-0001", 1, "CONCLUIDO", 1, 2},
            {"Cliente B", "(11) 98888-0002", 2, "PENDENTE", 3, 1},
            {"Cliente C", "(11) 98888-0003", 1, "PROCESSANDO", 4, 3}
        };
        int[] produtos = {1, 3, 4, 7};
        for (Object[] p : pedidos) {
            int pedidoId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pedidos (cliente_nome, cliente_contato, funcionario_id, status, valor_total) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, (String) p[0]);
                ps.setString(2, (String) p[1]);
                ps.setInt(3, (Integer) p[2]);
                ps.setString(4, (String) p[3]);
                ps.setBigDecimal(5, BigDecimal.ZERO);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); pedidoId = rs.getInt(1); }
            }
            int prodId = produtos[(Integer) p[4] - 1];
            BigDecimal valor = obterPrecoVenda(c, prodId);
            int qtd = (Integer) p[5];
            BigDecimal subtotal = valor.multiply(BigDecimal.valueOf(qtd));
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, valor_unitario, subtotal) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, pedidoId);
                ps.setInt(2, prodId);
                ps.setInt(3, qtd);
                ps.setBigDecimal(4, valor);
                ps.setBigDecimal(5, subtotal);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE pedidos SET valor_total = ? WHERE id = ?")) {
                ps.setBigDecimal(1, subtotal);
                ps.setInt(2, pedidoId);
                ps.executeUpdate();
            }
        }
    }

    private static BigDecimal obterPrecoVenda(Connection c, int produtoId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT preco_venda FROM produtos WHERE id = ?")) {
            ps.setInt(1, produtoId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }

    private static void inserirPedidosFornecedor(Connection c) throws SQLException {
        Object[][] pedidos = {
            {1, "RECEBIDO"}, {2, "ENVIADO"}, {3, "PENDENTE"}
        };
        for (Object[] p : pedidos) {
            int pedidoId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pedidos_fornecedores (fornecedor_id, status, valor_total) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, (Integer) p[0]);
                ps.setString(2, (String) p[1]);
                ps.setBigDecimal(3, BigDecimal.ZERO);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); pedidoId = rs.getInt(1); }
            }
            int prodId = (Integer) p[0];
            int qtd = 50;
            BigDecimal valor = new BigDecimal("10.00");
            BigDecimal subtotal = valor.multiply(BigDecimal.valueOf(qtd));
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO itens_pedido_fornecedor (pedido_fornecedor_id, produto_id, quantidade, valor_unitario, subtotal) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, pedidoId);
                ps.setInt(2, prodId);
                ps.setInt(3, qtd);
                ps.setBigDecimal(4, valor);
                ps.setBigDecimal(5, subtotal);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE pedidos_fornecedores SET valor_total = ? WHERE id = ?")) {
                ps.setBigDecimal(1, subtotal);
                ps.setInt(2, pedidoId);
                ps.executeUpdate();
            }
        }
    }
}
