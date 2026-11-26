package application;

import domain.BakeryProduct;
import domain.Product;
import domain.ProductKit;

import java.util.ArrayList;
import java.util.List;

public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public void registerProduct(String name, String description, double price, int quantity) {
        repository.save(new Product(name, description, price, quantity));
    }

    public void createKit(String name, String description, List<BakeryProduct> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Um kit precisa ter pelo menos um produto.");
        }
        ProductKit kit = new ProductKit(name, description);
        items.forEach(kit::addProduct);
        repository.save(kit);
    }

    /**
     * Altera um produto individual. Se algum dado for inválido ou o salvamento falhar,
     * os valores anteriores são restaurados e o erro é repassado.
     */
    public void editProduct(String id, String name, String description, double price, int quantity) {
        BakeryProduct found = findById(id);
        if (!(found instanceof Product product)) {
            throw new IllegalArgumentException("O item selecionado é um kit. Use a edição de kit.");
        }
        String oldName = product.getName();
        String oldDescription = product.getDescription();
        double oldPrice = product.getPrice();
        int oldQuantity = product.getQuantity();
        try {
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setQuantity(quantity);
            repository.save(product);
        } catch (RuntimeException e) {
            product.setName(oldName);
            product.setDescription(oldDescription);
            product.setPrice(oldPrice);
            product.setQuantity(oldQuantity);
            throw e;
        }
    }

    /**
     * Altera nome, descrição e itens de um kit. Se algum dado for inválido ou o salvamento falhar,
     * os valores anteriores são restaurados e o erro é repassado.
     */
    public void editKit(String id, String name, String description, List<BakeryProduct> items) {
        BakeryProduct found = findById(id);
        if (!(found instanceof ProductKit kit)) {
            throw new IllegalArgumentException("O item selecionado é um produto individual. Use a edição de produto.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Um kit precisa ter pelo menos um produto.");
        }
        String oldName = kit.getName();
        String oldDescription = kit.getDescription();
        List<BakeryProduct> oldItems = new ArrayList<>(kit.getProducts());
        try {
            kit.setName(name);
            kit.setDescription(description);
            kit.replaceProducts(items);
            repository.save(kit);
        } catch (RuntimeException e) {
            kit.setName(oldName);
            kit.setDescription(oldDescription);
            kit.replaceProducts(oldItems);
            throw e;
        }
    }

    public void removeProduct(String id) {
        List<BakeryProduct> all = repository.findAll();
        if (all.stream().noneMatch(p -> p.getId().equals(id))) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        for (BakeryProduct p : all) {
            if (p instanceof ProductKit kit
                    && kit.getProducts().stream().anyMatch(item -> item.getId().equals(id))) {
                throw new IllegalStateException(
                        "Não é possível excluir: o produto faz parte do kit \"" + kit.getName() + "\".");
            }
        }
        repository.delete(id);
    }

    public List<BakeryProduct> listProducts() {
        return repository.findAll();
    }

    private BakeryProduct findById(String id) {
        return repository.findAll().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
    }
}
