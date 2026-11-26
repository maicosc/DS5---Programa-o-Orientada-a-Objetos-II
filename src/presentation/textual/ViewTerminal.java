package presentation.textual;

import application.ProductService;
import domain.BakeryProduct;
import presentation.ViewSoftware;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ViewTerminal implements ViewSoftware {

    private final ProductService service;
    private final Scanner scanner = new Scanner(System.in);

    public ViewTerminal(ProductService service) {
        this.service = service;
    }

    @Override
    public void showHome() {
        try {
            boolean running = true;
            while (running) {
                System.out.println();
                System.out.println("=== Creme Café ===");
                System.out.println("1 - Listar produtos");
                System.out.println("2 - Cadastrar produto");
                System.out.println("3 - Cadastrar kit");
                System.out.println("4 - Excluir produto");
                System.out.println("0 - Sair");
                switch (readLine("Escolha uma opção: ").trim()) {
                    case "1" -> showProducts(service.listProducts());
                    case "2" -> showProductRegistration();
                    case "3" -> showKitRegistration();
                    case "4" -> showProductExclusion();
                    case "0" -> running = false;
                    default -> System.out.println("Opção inválida.");
                }
            }
            System.out.println("Até logo!");
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Entrada encerrada.");
        }
    }

    @Override
    public void showProducts(List<BakeryProduct> products) {
        if (products.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        System.out.println();
        System.out.println("--- Produtos cadastrados ---");
        for (int i = 0; i < products.size(); i++) {
            BakeryProduct p = products.get(i);
            System.out.printf("%d) %s | R$ %.2f | qtd: %d%n", i + 1, p, p.getPrice(), p.getQuantity());
        }
    }

    @Override
    public void showProductRegistration() {
        System.out.println();
        System.out.println("--- Cadastro de produto ---");
        String name = readLine("Nome: ");
        String description = readLine("Descrição: ");
        double price = readDouble("Preço (R$): ");
        int quantity = readInt("Quantidade: ");
        try {
            service.registerProduct(name, description, price, quantity);
            System.out.println("Produto cadastrado com sucesso!");
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    @Override
    public void showKitRegistration() {
        List<BakeryProduct> available = service.listProducts();
        if (available.isEmpty()) {
            System.out.println("Cadastre produtos antes de montar um kit.");
            return;
        }
        System.out.println();
        System.out.println("--- Cadastro de kit ---");
        showProducts(available);
        String name = readLine("Nome do kit: ");
        String description = readLine("Descrição do kit: ");
        String indexes = readLine("Números dos itens (separados por vírgula): ");
        try {
            List<BakeryProduct> items = new ArrayList<>();
            for (String part : indexes.split(",")) {
                int index;
                try {
                    index = Integer.parseInt(part.trim()) - 1;
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Número inválido: \"" + part.trim() + "\"");
                }
                if (index < 0 || index >= available.size()) {
                    throw new IllegalArgumentException("Número inválido: " + (index + 1));
                }
                items.add(available.get(index));
            }
            service.createKit(name, description, items);
            System.out.println("Kit cadastrado com sucesso!");
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    @Override
    public void showProductExclusion() {
        List<BakeryProduct> available = service.listProducts();
        if (available.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        System.out.println();
        System.out.println("--- Exclusão de produto ---");
        showProducts(available);
        int number = readInt("Número do produto a excluir (0 para cancelar): ");
        if (number == 0) {
            return;
        }
        if (number < 1 || number > available.size()) {
            System.out.println("Número inválido.");
            return;
        }
        BakeryProduct selected = available.get(number - 1);
        String confirm = readLine("Excluir \"" + selected.getName() + "\"? (s/n): ");
        if (!confirm.trim().equalsIgnoreCase("s")) {
            System.out.println("Exclusão cancelada.");
            return;
        }
        try {
            service.removeProduct(selected.getId());
            System.out.println("Produto excluído.");
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    /** Lança NoSuchElementException quando a entrada termina; tratada em showHome(). */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private double readDouble(String prompt) {
        while (true) {
            String text = readLine(prompt).trim().replace(',', '.');
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número, por exemplo 12.50.");
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }
}
