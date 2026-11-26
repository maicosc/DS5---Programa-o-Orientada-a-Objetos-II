package presentation;

import domain.BakeryProduct;

import java.util.List;

public interface ViewSoftware {

    void showHome();

    void showProducts(List<BakeryProduct> products);

    void showProductRegistration();

    void showKitRegistration();

    void showProductEdition();

    void showProductExclusion();
}
