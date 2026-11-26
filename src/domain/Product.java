package domain;

public class Product extends BakeryProduct {

    private double price;
    private int quantity;

    public Product(String name, String description, double price, int quantity) {
        super(name, description);
        validate(price, quantity);
        this.price = price;
        this.quantity = quantity;
    }

    /** Usado para reconstruir um produto salvo em arquivo, preservando o id original. */
    public Product(String id, String name, String description, double price, int quantity) {
        super(id, name, description);
        validate(price, quantity);
        this.price = price;
        this.quantity = quantity;
    }

    private static void validate(double price, int quantity) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            throw new IllegalArgumentException("O preço deve ser um valor maior ou igual a zero.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
    }

    @Override
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        validate(price, this.quantity);
        this.price = price;
    }

    @Override
    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        validate(this.price, quantity);
        this.quantity = quantity;
    }
}
