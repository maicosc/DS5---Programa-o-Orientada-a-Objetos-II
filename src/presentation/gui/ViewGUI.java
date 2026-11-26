package presentation.gui;

import application.ProductService;
import domain.BakeryProduct;
import domain.ProductKit;
import presentation.ViewSoftware;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class ViewGUI implements ViewSoftware {

    /** Tamanho de todas as janelas da aplicação. */
    private static final Dimension WINDOW_SIZE = new Dimension(700, 500);

    /** Tamanho dos botões das janelas de diálogo (Cancelar, Cadastrar, Excluir, Fechar). */
    private static final Dimension BUTTON_SIZE = new Dimension(130, 38);

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    // Paleta
    private static final Color COFFEE = new Color(111, 78, 55);
    private static final Color COFFEE_DARK = new Color(78, 52, 36);
    private static final Color CREAM = new Color(250, 246, 240);
    private static final Color CREAM_ALT = new Color(244, 236, 224);
    private static final Color BORDER = new Color(205, 190, 172);
    private static final Color GRID = new Color(232, 222, 208);
    private static final Color SELECTION = new Color(226, 200, 164);
    private static final Color TEXT = new Color(51, 38, 30);
    private static final Color DANGER = new Color(178, 58, 52);
    private static final Color ERROR_BG = new Color(253, 236, 234);
    private static final Color ERROR_TEXT = new Color(140, 30, 25);

    private static final Font BASE = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    private static final Font BOLD = BASE.deriveFont(Font.BOLD);

    private final ProductService service;
    private JFrame frame;

    public ViewGUI(ProductService service) {
        this.service = service;
    }

    // ------------------------------------------------------------------
    // Telas
    // ------------------------------------------------------------------

    @Override
    public void showHome() {
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("Creme Café");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(CREAM);
            root.add(header("Creme Café", "Gestão de produtos e kits da padaria"), BorderLayout.NORTH);

            JPanel grid = new JPanel(new GridBagLayout());
            grid.setOpaque(false);
            grid.setBorder(pad(22, 32, 22, 32));
            place(grid, homeButton("Listar produtos", COFFEE,
                    () -> run("abrir a lista de produtos", () -> showProducts(service.listProducts()))), 0, 0, 1);
            place(grid, homeButton("Cadastrar produto", COFFEE,
                    () -> run("abrir o cadastro de produto", this::showProductRegistration)), 1, 0, 1);
            place(grid, homeButton("Cadastrar kit", COFFEE,
                    () -> run("abrir o cadastro de kit", this::showKitRegistration)), 0, 1, 1);
            place(grid, homeButton("Editar produto", COFFEE,
                    () -> run("abrir a edição de produto", this::showProductEdition)), 1, 1, 1);
            place(grid, homeButton("Excluir produto", DANGER,
                    () -> run("abrir a exclusão de produto", this::showProductExclusion)), 0, 2, 2);
            root.add(grid, BorderLayout.CENTER);

            frame.setContentPane(root);
            frame.setSize(WINDOW_SIZE);
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    @Override
    public void showProducts(List<BakeryProduct> products) {
        if (products.isEmpty()) {
            info("Nenhum produto cadastrado.");
            return;
        }
        JTable table = productTable(products, false);
        String subtitle = products.size() + (products.size() == 1 ? " item cadastrado" : " itens cadastrados");
        showViewer("Produtos cadastrados", subtitle, tableScroll(table));
    }

    @Override
    public void showProductRegistration() {
        JTextField name = textField();
        JTextField description = textField();
        JTextField price = textField();
        JTextField quantity = textField();

        JComponent content = productFormContent(name, description, price, quantity);

        showForm("Cadastrar produto", "Preencha os dados do novo produto. Campos com * são obrigatórios.",
                content, "Cadastrar", COFFEE, "cadastrar o produto", () -> {
                    List<String> problems = new ArrayList<>();
                    String parsedName = name.getText().trim();
                    if (parsedName.isEmpty()) {
                        problems.add("Nome: este campo é obrigatório.");
                    }
                    Double parsedPrice = parsePrice(price.getText(), problems);
                    Integer parsedQuantity = parseQuantity(quantity.getText(), problems);
                    throwIfAny(problems);

                    service.registerProduct(parsedName, description.getText(), parsedPrice, parsedQuantity);
                    return "Produto \"" + parsedName + "\" cadastrado com sucesso!";
                });
    }

    @Override
    public void showKitRegistration() {
        List<BakeryProduct> available = service.listProducts();
        if (available.isEmpty()) {
            info("Cadastre pelo menos um produto antes de montar um kit.");
            return;
        }
        JTextField name = textField();
        JTextField description = textField();
        JTable table = productTable(available, true);

        JComponent content = kitFormContent(name, description, table);

        showForm("Cadastrar kit", "Dê um nome ao kit e marque os produtos que fazem parte dele.",
                content, "Cadastrar", COFFEE, "cadastrar o kit", () -> {
                    List<String> problems = new ArrayList<>();
                    String parsedName = name.getText().trim();
                    if (parsedName.isEmpty()) {
                        problems.add("Nome do kit: este campo é obrigatório.");
                    }
                    List<BakeryProduct> items = selectedProducts(table, available);
                    if (items.isEmpty()) {
                        problems.add("Itens: marque pelo menos um produto na tabela para montar o kit.");
                    }
                    throwIfAny(problems);

                    service.createKit(parsedName, description.getText(), items);
                    return "Kit \"" + parsedName + "\" cadastrado com sucesso com " + items.size()
                            + (items.size() == 1 ? " item!" : " itens!");
                });
    }

    @Override
    public void showProductEdition() {
        List<BakeryProduct> available = service.listProducts();
        if (available.isEmpty()) {
            info("Nenhum produto cadastrado.");
            return;
        }
        JTable table = productTable(available, false);
        JComponent content = labeled("Selecione na tabela o item que deseja editar", tableScroll(table));

        BakeryProduct[] chosen = new BakeryProduct[1];
        showForm("Editar produto", "Escolha o produto ou kit que será alterado.",
                content, "Editar", COFFEE, "selecionar o item", () -> {
                    List<BakeryProduct> selected = selectedProducts(table, available);
                    if (selected.isEmpty()) {
                        throw new FormException("Nenhum item selecionado.\n"
                                + "Clique em uma linha da tabela para escolher o que deseja editar.");
                    }
                    chosen[0] = selected.get(0);
                    return null; // fecha a janela sem mensagem
                });

        if (chosen[0] instanceof ProductKit kit) {
            editKit(kit, available);
        } else if (chosen[0] != null) {
            editProduct(chosen[0]);
        }
    }

    private void editProduct(BakeryProduct product) {
        JTextField name = textField();
        JTextField description = textField();
        JTextField price = textField();
        JTextField quantity = textField();
        name.setText(product.getName());
        description.setText(product.getDescription());
        price.setText(String.format(PT_BR, "%.2f", product.getPrice()));
        quantity.setText(String.valueOf(product.getQuantity()));

        JComponent content = productFormContent(name, description, price, quantity);

        showForm("Editar produto", "Altere os dados do produto. Campos com * são obrigatórios.",
                content, "Salvar", COFFEE, "editar o produto", () -> {
                    List<String> problems = new ArrayList<>();
                    String parsedName = name.getText().trim();
                    if (parsedName.isEmpty()) {
                        problems.add("Nome: este campo é obrigatório.");
                    }
                    Double parsedPrice = parsePrice(price.getText(), problems);
                    Integer parsedQuantity = parseQuantity(quantity.getText(), problems);
                    throwIfAny(problems);

                    service.editProduct(product.getId(), parsedName, description.getText(),
                            parsedPrice, parsedQuantity);
                    return "Produto \"" + parsedName + "\" atualizado com sucesso!";
                });
    }

    private void editKit(ProductKit kit, List<BakeryProduct> available) {
        // o próprio kit não aparece como opção de item
        List<BakeryProduct> candidates = available.stream()
                .filter(p -> !p.getId().equals(kit.getId()))
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            info("Não há outros produtos para compor o kit.");
            return;
        }
        JTextField name = textField();
        JTextField description = textField();
        name.setText(kit.getName());
        description.setText(kit.getDescription());

        JTable table = productTable(candidates, true);
        Set<String> currentIds = kit.getProducts().stream()
                .map(BakeryProduct::getId)
                .collect(Collectors.toSet());
        for (int i = 0; i < candidates.size(); i++) {
            if (currentIds.contains(candidates.get(i).getId())) {
                table.addRowSelectionInterval(i, i);
            }
        }

        JComponent content = kitFormContent(name, description, table);

        showForm("Editar kit", "Altere o nome, a descrição e os itens do kit.",
                content, "Salvar", COFFEE, "editar o kit", () -> {
                    List<String> problems = new ArrayList<>();
                    String parsedName = name.getText().trim();
                    if (parsedName.isEmpty()) {
                        problems.add("Nome do kit: este campo é obrigatório.");
                    }
                    List<BakeryProduct> items = selectedProducts(table, candidates);
                    if (items.isEmpty()) {
                        problems.add("Itens: marque pelo menos um produto na tabela para montar o kit.");
                    }
                    throwIfAny(problems);

                    service.editKit(kit.getId(), parsedName, description.getText(), items);
                    return "Kit \"" + parsedName + "\" atualizado com sucesso!";
                });
    }

    @Override
    public void showProductExclusion() {
        List<BakeryProduct> available = service.listProducts();
        if (available.isEmpty()) {
            info("Nenhum produto cadastrado.");
            return;
        }
        JTable table = productTable(available, false);
        JComponent content = labeled("Selecione na tabela o produto que deseja excluir", tableScroll(table));

        showForm("Excluir produto", "Atenção: a exclusão não pode ser desfeita.",
                content, "Excluir", DANGER, "excluir o produto", () -> {
                    List<BakeryProduct> selected = selectedProducts(table, available);
                    if (selected.isEmpty()) {
                        throw new FormException("Nenhum produto selecionado.\n"
                                + "Clique em uma linha da tabela para escolher o produto que será excluído.");
                    }
                    BakeryProduct product = selected.get(0);
                    service.removeProduct(product.getId());
                    return "Produto \"" + product.getName() + "\" excluído com sucesso.";
                });
    }

    // ------------------------------------------------------------------
    // Janelas de diálogo
    // ------------------------------------------------------------------

    /**
     * Ação executada pelo botão de confirmação. Devolve a mensagem de sucesso
     * (ou null para fechar a janela sem mensagem) ou lança o erro.
     */
    private interface FormAction {
        String run() throws Exception;
    }

    /** Erro de validação de formulário: a mensagem já está pronta para o usuário. */
    private static class FormException extends RuntimeException {
        FormException(String message) {
            super(message);
        }
    }

    /**
     * Janela modal de formulário com botões "Cancelar" e o botão de confirmação (Cadastrar/Excluir).
     * Se a ação falhar, a janela PERMANECE aberta e o erro aparece dentro dela.
     */
    private void showForm(String title, String subtitle, JComponent content, String confirmText,
                          Color confirmColor, String context, FormAction action) {
        JDialog dialog = newDialog(title, subtitle);
        dialog.add(body(content), BorderLayout.CENTER);

        JLabel errorLabel = new JLabel();
        errorLabel.setFont(BASE.deriveFont(13f));
        errorLabel.setForeground(ERROR_TEXT);
        JPanel errorBox = new JPanel(new BorderLayout());
        errorBox.setBackground(ERROR_BG);
        errorBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER, 1), pad(8, 12, 8, 12)));
        errorBox.add(errorLabel, BorderLayout.CENTER);
        errorBox.setVisible(false);
        JPanel errorWrap = new JPanel(new BorderLayout());
        errorWrap.setOpaque(false);
        errorWrap.setBorder(pad(0, 24, 0, 24));
        errorWrap.add(errorBox, BorderLayout.CENTER);

        JButton cancel = dialogButton("Cancelar", Color.WHITE, COFFEE_DARK, BORDER);
        cancel.addActionListener(e -> dialog.dispose());
        JButton confirm = dialogButton(confirmText, confirmColor, Color.WHITE, null);
        confirm.addActionListener(e -> {
            errorBox.setVisible(false);
            boolean succeeded = false;
            String successMessage = null;
            try {
                successMessage = action.run();
                succeeded = true;
            } catch (Exception ex) {
                errorLabel.setText(html(errorText(context, ex), 540));
                errorBox.setVisible(true);
                dialog.getContentPane().revalidate();
                dialog.getContentPane().repaint();
            }
            if (succeeded) {
                dialog.dispose();
                if (successMessage != null && !successMessage.isEmpty()) {
                    info(successMessage);
                }
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        buttons.setOpaque(false);
        buttons.setBorder(pad(0, 12, 4, 12));
        buttons.add(cancel);
        buttons.add(confirm);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(errorWrap, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);
        dialog.add(south, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(confirm);
        dialog.setVisible(true); // bloqueia até a janela fechar (modal)
    }

    /** Janela modal somente de leitura, com o botão "Fechar". */
    private void showViewer(String title, String subtitle, JComponent content) {
        JDialog dialog = newDialog(title, subtitle);
        dialog.add(body(content), BorderLayout.CENTER);

        JButton close = dialogButton("Fechar", COFFEE, Color.WHITE, null);
        close.addActionListener(e -> dialog.dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        buttons.setOpaque(false);
        buttons.setBorder(pad(0, 12, 4, 12));
        buttons.add(close);
        dialog.add(buttons, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(close);
        dialog.setVisible(true);
    }

    private JDialog newDialog(String title, String subtitle) {
        JDialog dialog = new JDialog(frame, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CREAM);
        root.add(header(title, subtitle), BorderLayout.NORTH);
        dialog.setContentPane(root);

        dialog.setSize(WINDOW_SIZE);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(frame);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return dialog;
    }

    private JPanel body(JComponent content) {
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(pad(16, 24, 8, 24));
        body.add(content, BorderLayout.CENTER);
        return body;
    }

    // ------------------------------------------------------------------
    // Componentes visuais
    // ------------------------------------------------------------------

    private JPanel header(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COFFEE);
        panel.setBorder(pad(14, 24, 14, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(BASE.deriveFont(Font.BOLD, 22f));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titleLabel);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(BASE.deriveFont(13f));
            subtitleLabel.setForeground(new Color(235, 220, 200));
            subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(subtitleLabel);
        }
        return panel;
    }

    /** Rótulo em cima, componente embaixo. */
    private JPanel labeled(String text, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        JLabel label = new JLabel(text);
        label.setFont(BOLD.deriveFont(13f));
        label.setForeground(COFFEE_DARK);
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private JTextField textField() {
        JTextField field = new JTextField();
        field.setFont(BASE);
        field.setForeground(TEXT);
        field.setPreferredSize(new Dimension(100, 36));
        field.setBorder(fieldBorder(BORDER));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(COFFEE));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(BORDER));
            }
        });
        return field;
    }

    private Border fieldBorder(Color color) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color, 1), pad(6, 10, 6, 10));
    }

    private JButton dialogButton(String text, Color background, Color foreground, Color border) {
        StyledButton button = new StyledButton(text, background, foreground, border);
        button.setPreferredSize(BUTTON_SIZE);
        return button;
    }

    private JButton homeButton(String text, Color background, Runnable action) {
        StyledButton button = new StyledButton(text, background, Color.WHITE, null);
        button.setFont(BASE.deriveFont(Font.BOLD, 17f));
        button.setPreferredSize(new Dimension(220, 100));
        button.addActionListener(e -> action.run());
        return button;
    }

    /** Posiciona um botão na grade da tela inicial, ocupando 'width' colunas. */
    private void place(JPanel grid, JButton button, int x, int y, int width) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = width;
        c.weightx = 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(8, 8, 8, 8);
        grid.add(button, c);
    }

    /** Campos do formulário de produto (cadastro e edição). */
    private JComponent productFormContent(JTextField name, JTextField description,
                                          JTextField price, JTextField quantity) {
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 14));
        form.setOpaque(false);
        form.add(labeled("Nome *", name));
        form.add(labeled("Descrição", description));
        JPanel numbers = new JPanel(new GridLayout(1, 2, 16, 0));
        numbers.setOpaque(false);
        numbers.add(labeled("Preço (R$) *", price));
        numbers.add(labeled("Quantidade *", quantity));
        form.add(numbers);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(form, BorderLayout.NORTH);
        return content;
    }

    /** Campos do formulário de kit (cadastro e edição): nome, descrição e tabela de itens. */
    private JComponent kitFormContent(JTextField name, JTextField description, JTable table) {
        JPanel fields = new JPanel(new GridLayout(1, 2, 16, 0));
        fields.setOpaque(false);
        fields.add(labeled("Nome do kit *", name));
        fields.add(labeled("Descrição", description));

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(fields, BorderLayout.NORTH);
        content.add(labeled("Itens do kit * (clique nas linhas para marcar ou desmarcar)", tableScroll(table)),
                BorderLayout.CENTER);
        return content;
    }

    private JScrollPane tableScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** Tabela de produtos (Tipo, Nome, Descrição, Preço, Qtd.) com linhas zebradas. */
    private JTable productTable(List<BakeryProduct> products, boolean multiSelection) {
        String[] columns = {"Tipo", "Nome", "Descrição", "Preço", "Qtd."};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (BakeryProduct p : products) {
            model.addRow(new Object[]{
                    p instanceof ProductKit ? "Kit" : "Produto",
                    p.getName(),
                    details(p),
                    String.format(PT_BR, "R$ %.2f", p.getPrice()),
                    p.getQuantity()});
        }

        JTable table = new JTable(model);
        table.setFont(BASE);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(GRID);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        if (multiSelection) {
            table.setSelectionModel(new ToggleSelectionModel());
            table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        } else {
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        }

        int[] widths = {70, 170, 270, 90, 50};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, value, selected, false, row, column);
                label.setBorder(pad(0, 10, 0, 10));
                label.setHorizontalAlignment(alignment(column));
                label.setForeground(TEXT);
                label.setBackground(selected ? SELECTION : (row % 2 == 0 ? Color.WHITE : CREAM_ALT));
                label.setToolTipText(value == null ? null : String.valueOf(value));
                return label;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, column);
                label.setOpaque(true);
                label.setBackground(COFFEE_DARK);
                label.setForeground(Color.WHITE);
                label.setFont(BOLD.deriveFont(13f));
                label.setBorder(pad(0, 10, 0, 10));
                label.setHorizontalAlignment(alignment(column));
                return label;
            }
        });
        return table;
    }

    private static int alignment(int column) {
        return switch (column) {
            case 3 -> SwingConstants.RIGHT;
            case 0, 4 -> SwingConstants.CENTER;
            default -> SwingConstants.LEFT;
        };
    }

    private static String details(BakeryProduct p) {
        String description = p.getDescription();
        if (p instanceof ProductKit kit && !kit.getProducts().isEmpty()) {
            String items = kit.getProducts().stream().map(BakeryProduct::getName).collect(Collectors.joining(", "));
            return (description.isEmpty() ? "" : description + " ") + "(itens: " + items + ")";
        }
        return description;
    }

    private static List<BakeryProduct> selectedProducts(JTable table, List<BakeryProduct> products) {
        List<BakeryProduct> result = new ArrayList<>();
        for (int row : table.getSelectedRows()) {
            result.add(products.get(row));
        }
        return result;
    }

    /** Cada clique marca ou desmarca a linha (sem precisar de Ctrl). */
    private static class ToggleSelectionModel extends DefaultListSelectionModel {
        @Override
        public void setSelectionInterval(int index0, int index1) {
            if (index0 == index1 && isSelectedIndex(index0)) {
                removeSelectionInterval(index0, index1);
            } else {
                addSelectionInterval(index0, index1);
            }
        }
    }

    /** Botão arredondado com cor própria e efeito de hover, igual em qualquer Look and Feel. */
    private static class StyledButton extends JButton {
        private final Color background;
        private final Color borderColor;

        StyledButton(String text, Color background, Color foreground, Color borderColor) {
            super(text);
            this.background = background;
            this.borderColor = borderColor;
            setUI(new BasicButtonUI());
            setFont(BOLD);
            setForeground(foreground);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = background;
            if (getModel().isPressed()) {
                fill = background.darker().darker();
            } else if (getModel().isRollover()) {
                fill = background.equals(Color.WHITE) ? CREAM_ALT : background.darker();
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Validação e mensagens
    // ------------------------------------------------------------------

    private static Double parsePrice(String raw, List<String> problems) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            problems.add("Preço: este campo é obrigatório. Informe um valor como 12,50.");
            return null;
        }
        double value;
        try {
            value = Double.parseDouble(text.replace(',', '.'));
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            problems.add("Preço: \"" + text + "\" não é um valor válido. "
                    + "Use apenas números, com vírgula ou ponto nos centavos (ex.: 12,50).");
            return null;
        }
        if (value < 0) {
            problems.add("Preço: o valor não pode ser negativo (informado: " + text + ").");
            return null;
        }
        return value;
    }

    private static Integer parseQuantity(String raw, List<String> problems) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            problems.add("Quantidade: este campo é obrigatório. Informe um número inteiro, como 10.");
            return null;
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            problems.add("Quantidade: \"" + text + "\" não é um número inteiro válido (ex.: 10). "
                    + "Não use vírgula, ponto ou letras.");
            return null;
        }
        if (value < 0) {
            problems.add("Quantidade: não pode ser negativa (informado: " + text + ").");
            return null;
        }
        return value;
    }

    private static void throwIfAny(List<String> problems) {
        if (!problems.isEmpty()) {
            throw new FormException("Corrija os campos abaixo:\n• " + String.join("\n• ", problems));
        }
    }

    /** Transforma qualquer exceção em uma mensagem descritiva para o usuário. */
    private static String errorText(String context, Exception e) {
        if (e instanceof FormException) {
            return e.getMessage();
        }
        if (e instanceof UncheckedIOException io) {
            Throwable cause = io.getCause();
            String detail = io.getMessage()
                    + (cause != null && cause.getMessage() != null ? " (" + cause.getMessage() + ")" : "");
            return "Não foi possível " + context + " porque houve uma falha ao acessar o arquivo de dados.\n"
                    + "Detalhe: " + detail + "\n"
                    + "Verifique se a pasta existe e se você tem permissão para ler e gravar o arquivo.";
        }
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            return "Não foi possível " + context + ".\nMotivo: " + e.getMessage();
        }
        String detail = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        return "Erro inesperado ao tentar " + context + ".\nDetalhe: " + detail;
    }

    /** Executa uma ação da tela inicial mostrando o erro (sem fechar o programa) se algo falhar. */
    private void run(String context, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            error(errorText(context, e));
        }
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(frame, html(message, 360), "Creme Café", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(frame, html(message, 420), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private static Border pad(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** Escapa o texto e o quebra em linhas dentro da largura indicada. */
    private static String html(String text, int width) {
        String escaped = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>");
        return "<html><body style='width: " + width + "px'>" + escaped + "</body></html>";
    }
}
