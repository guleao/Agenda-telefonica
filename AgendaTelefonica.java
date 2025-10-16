package Telefone;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class AgendaTelefonica extends JFrame {
    private JTextField campoNome, campoTelefone;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private ArrayList<Contato> contatos;
    private static final String ARQUIVO = "contatos.txt";

    public AgendaTelefonica() {
        setTitle("Agenda Telefônica");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        contatos = new ArrayList<>();
        carregarContatos();

        JPanel painelEntrada = new JPanel(new GridLayout(3, 2, 5, 5));
        painelEntrada.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painelEntrada.add(new JLabel("Nome:"));
        campoNome = new JTextField();
        painelEntrada.add(campoNome);

        painelEntrada.add(new JLabel("Telefone:"));
        campoTelefone = new JTextField();
        painelEntrada.add(campoTelefone);

        JButton btnAdicionar = new JButton("Adicionar Contato");
        btnAdicionar.addActionListener(e -> adicionarContato());
        painelEntrada.add(new JLabel()); 
        painelEntrada.add(btnAdicionar);

        add(painelEntrada, BorderLayout.NORTH);

        String[] colunas = {"Nome", "Telefone"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        
        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        
        javax.swing.table.DefaultTableCellRenderer centralizado = new javax.swing.table.DefaultTableCellRenderer();
        centralizado.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(0).setCellRenderer(centralizado);
        tabela.getColumnModel().getColumn(1).setCellRenderer(centralizado); 
        
        JScrollPane scrollPane = new JScrollPane(tabela);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Lista de Contatos"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout());
        
        JButton btnRemover = new JButton("Remover Contato");
        btnRemover.addActionListener(e -> removerContato());
        
        JButton btnLimpar = new JButton("Limpar Lista");
        btnLimpar.addActionListener(e -> limparLista());
        
        JButton btnAtualizar = new JButton("Atualizar Selecionado");
        btnAtualizar.addActionListener(e -> atualizarContato());

        painelBotoes.add(btnAtualizar);
        painelBotoes.add(btnRemover);
        painelBotoes.add(btnLimpar);
        
        add(painelBotoes, BorderLayout.SOUTH);

        atualizarTabela();

        setLocationRelativeTo(null);
    }

    private void adicionarContato() {
        String nome = campoNome.getText().trim();
        String telefone = campoTelefone.getText().trim();

        if (nome.isEmpty() || telefone.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, preencha todos os campos!", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Contato novoContato = new Contato(nome, telefone);
        contatos.add(novoContato);
        salvarContatos();
        atualizarTabela();

        campoNome.setText("");
        campoTelefone.setText("");
        campoNome.requestFocus();

        JOptionPane.showMessageDialog(this, 
            "Contato adicionado com sucesso!", 
            "Sucesso", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void removerContato() {
        int linhaSelecionada = tabela.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, selecione um contato para remover!", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
            "Deseja realmente remover este contato?",
            "Confirmar Remoção",
            JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            contatos.remove(linhaSelecionada);
            salvarContatos();
            atualizarTabela();
            
            JOptionPane.showMessageDialog(this, 
                "Contato removido com sucesso!", 
                "Sucesso", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void atualizarContato() {
        int linhaSelecionada = tabela.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, selecione um contato para atualizar!", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nome = campoNome.getText().trim();
        String telefone = campoTelefone.getText().trim();

        if (nome.isEmpty() || telefone.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, preencha todos os campos!", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Contato contato = contatos.get(linhaSelecionada);
        contato.setNome(nome);
        contato.setTelefone(telefone);
        
        salvarContatos();
        atualizarTabela();
        
        campoNome.setText("");
        campoTelefone.setText("");

        JOptionPane.showMessageDialog(this, 
            "Contato atualizado com sucesso!", 
            "Sucesso", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void limparLista() {
        if (contatos.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "A lista já está vazia!", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
            "Deseja realmente limpar toda a lista de contatos?",
            "Confirmar Limpeza",
            JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            contatos.clear();
            salvarContatos();
            atualizarTabela();
            
            JOptionPane.showMessageDialog(this, 
                "Lista limpa com sucesso!", 
                "Sucesso", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        
        for (Contato contato : contatos) {
            Object[] linha = {contato.getNome(), contato.getTelefone()};
            modeloTabela.addRow(linha);
        }
    }

    private void salvarContatos() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO))) {
            for (Contato contato : contatos) {
                writer.write(contato.getNome() + ";" + contato.getTelefone());
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao salvar contatos: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarContatos() {
        File arquivo = new File(ARQUIVO);
        
        if (!arquivo.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(ARQUIVO))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] partes = linha.split(";");
                if (partes.length == 2) {
                    contatos.add(new Contato(partes[0], partes[1]));
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao carregar contatos: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AgendaTelefonica agenda = new AgendaTelefonica();
            agenda.setVisible(true);
        });
    }
}

class Contato {
    private String nome;
    private String telefone;

    public Contato(String nome, String telefone) {
        this.nome = nome;
        this.telefone = telefone;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
}
