package infrastructure;

import domain.BakeryProduct;
import domain.Product;
import domain.ProductKit;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Lê e grava os produtos em um arquivo de texto, uma linha por produto:
 *   PRODUCT|id|nome|descricao|preco|quantidade
 *   KIT|id|nome|descricao|idItem1,idItem2,...
 * Os campos de texto escapam "\", "|" e quebras de linha.
 * Na gravação, os kits sempre vêm depois dos itens que contêm, mesmo que um kit
 * tenha sido editado para incluir um produto cadastrado depois dele.
 */
public class FileManager {

    private final Path path;

    public FileManager(String filePath) {
        this.path = Paths.get(filePath);
    }

    public void saveToFile(List<BakeryProduct> products) {
        List<String> lines = new ArrayList<>();
        for (BakeryProduct p : dependencyOrder(products)) {
            if (p instanceof ProductKit kit) {
                String itemIds = kit.getProducts().stream()
                        .map(BakeryProduct::getId)
                        .collect(Collectors.joining(","));
                lines.add(String.join("|", "KIT",
                        escape(kit.getId()), escape(kit.getName()), escape(kit.getDescription()), itemIds));
            } else {
                lines.add(String.join("|", "PRODUCT",
                        escape(p.getId()), escape(p.getName()), escape(p.getDescription()),
                        Double.toString(p.getPrice()), Integer.toString(p.getQuantity())));
            }
        }
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar o arquivo " + path, e);
        }
    }

    public List<BakeryProduct> loadFromFile() {
        List<BakeryProduct> result = new ArrayList<>();
        if (!Files.exists(path)) {
            return result;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler o arquivo " + path, e);
        }
        Map<String, BakeryProduct> byId = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                BakeryProduct product = parseLine(line, byId);
                result.add(product);
                byId.put(product.getId(), product);
            } catch (RuntimeException e) {
                throw new IllegalStateException(
                        "Arquivo " + path + " corrompido na linha " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return result;
    }

    /** Ordena os itens para que cada kit venha depois de todos os itens que ele contém. */
    private static List<BakeryProduct> dependencyOrder(List<BakeryProduct> products) {
        List<BakeryProduct> ordered = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        for (BakeryProduct p : products) {
            visit(p, ordered, visited);
        }
        return ordered;
    }

    private static void visit(BakeryProduct product, List<BakeryProduct> ordered, Set<String> visited) {
        if (!visited.add(product.getId())) {
            return;
        }
        if (product instanceof ProductKit kit) {
            for (BakeryProduct item : kit.getProducts()) {
                visit(item, ordered, visited);
            }
        }
        ordered.add(product);
    }

    private BakeryProduct parseLine(String line, Map<String, BakeryProduct> byId) {
        List<String> fields = split(line);
        return switch (fields.get(0)) {
            case "PRODUCT" -> parseProduct(fields);
            case "KIT" -> parseKit(fields, byId);
            default -> throw new IllegalArgumentException("tipo desconhecido: " + fields.get(0));
        };
    }

    private BakeryProduct parseProduct(List<String> f) {
        if (f.size() != 6) {
            throw new IllegalArgumentException("número de campos inválido para PRODUCT");
        }
        return new Product(f.get(1), f.get(2), f.get(3), Double.parseDouble(f.get(4)), Integer.parseInt(f.get(5)));
    }

    private BakeryProduct parseKit(List<String> f, Map<String, BakeryProduct> byId) {
        if (f.size() != 5) {
            throw new IllegalArgumentException("número de campos inválido para KIT");
        }
        ProductKit kit = new ProductKit(f.get(1), f.get(2), f.get(3));
        if (!f.get(4).isEmpty()) {
            for (String itemId : f.get(4).split(",")) {
                BakeryProduct item = byId.get(itemId);
                if (item == null) {
                    throw new IllegalArgumentException("item do kit não encontrado: " + itemId);
                }
                kit.addProduct(item);
            }
        }
        return kit;
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                char next = line.charAt(++i);
                current.append(next == 'n' ? '\n' : next);
            } else if (c == '|') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
