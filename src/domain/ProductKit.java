package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ProductKit extends BakeryProduct {

    private final List<BakeryProduct> products = new ArrayList<>();

    public ProductKit(String name, String description) {
        super(name, description);
    }

    /** Usado para reconstruir um kit salvo em arquivo, preservando o id original. */
    public ProductKit(String id, String name, String description) {
        super(id, name, description);
    }

    public void addProduct(BakeryProduct product) {
        if (product == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (product == this) {
            throw new IllegalArgumentException("Um kit não pode conter a si mesmo.");
        }
        products.add(product);
    }

    /**
     * Troca todos os itens do kit. Recusa itens nulos e itens que sejam este kit
     * ou que contenham este kit (direta ou indiretamente), pois isso criaria um ciclo.
     * Se algum item for recusado, o kit permanece como estava.
     */
    public void replaceProducts(List<BakeryProduct> items) {
        List<BakeryProduct> newItems = new ArrayList<>();
        for (BakeryProduct item : items) {
            if (item == null) {
                throw new IllegalArgumentException("O produto não pode ser nulo.");
            }
            if (reaches(item, this)) {
                throw new IllegalArgumentException("O kit \"" + name + "\" não pode conter \"" + item.getName()
                        + "\", pois isso faria o kit conter a si mesmo.");
            }
            newItems.add(item);
        }
        products.clear();
        products.addAll(newItems);
    }

    /** Verdadeiro se o item é o próprio alvo ou é um kit que contém o alvo, em qualquer nível. */
    private static boolean reaches(BakeryProduct item, ProductKit target) {
        if (item == target || item.getId().equals(target.getId())) {
            return true;
        }
        if (item instanceof ProductKit kit) {
            for (BakeryProduct child : kit.products) {
                if (reaches(child, target)) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<BakeryProduct> getProducts() {
        return Collections.unmodifiableList(products);
    }

    /** O preço do kit é sempre derivado dos itens. */
    @Override
    public double getPrice() {
        return calculateTotalPrice();
    }

    /** Quantidade de kits que dá para montar: o menor estoque entre os itens. */
    @Override
    public int getQuantity() {
        return products.stream().mapToInt(BakeryProduct::getQuantity).min().orElse(0);
    }

    private double calculateTotalPrice() {
        return products.stream().mapToDouble(BakeryProduct::getPrice).sum();
    }

    private String getCompleteDescription() {
        if (products.isEmpty()) {
            return super.toString();
        }
        String items = products.stream().map(BakeryProduct::getName).collect(Collectors.joining(", "));
        return super.toString() + " (itens: " + items + ")";
    }

    @Override
    public String toString() {
        return getCompleteDescription();
    }
}
