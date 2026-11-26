package application;

import domain.BakeryProduct;

import java.util.List;

public interface ProductRepository {

    void save(BakeryProduct product);

    void delete(String id);

    List<BakeryProduct> findAll();
}
