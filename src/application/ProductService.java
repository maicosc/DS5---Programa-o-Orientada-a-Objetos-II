package application;

import domain.BakeryProduct;
import domain.Product;
import domain.ProductKit;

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
}
