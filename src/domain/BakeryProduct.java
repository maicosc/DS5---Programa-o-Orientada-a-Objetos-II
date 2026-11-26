package domain;

import java.util.UUID;

public abstract class BakeryProduct {

    protected String id;
    protected String name;
    protected String description;

    public BakeryProduct(String name, String description) {
        this(UUID.randomUUID().toString(), name, description);
    }

    /** Usado para reconstruir um produto salvo em arquivo, preservando o id original. */
    protected BakeryProduct(String id, String name, String description) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O id não pode ser vazio.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        this.id = id;
        this.name = name.trim();
        this.description = description == null ? "" : description.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public abstract double getPrice();

    public abstract int getQuantity();

    @Override
    public String toString() {
        return description.isEmpty() ? name : name + " - " + description;
    }
}
