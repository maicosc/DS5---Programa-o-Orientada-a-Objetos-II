package infrastructure;

import application.ProductRepository;
import domain.BakeryProduct;

import java.util.ArrayList;
import java.util.List;

public class MemoryManager implements ProductRepository {

    /** Caminho relativo à raiz do projeto (pasta de onde o programa é executado). */
    private static final String FILE_PATH = "src/infrastructure/MemoryCremeCafe.txt";

    private static MemoryManager instance;

    private final List<BakeryProduct> products;
    private final FileManager fileManager;

    private MemoryManager() {
        this.fileManager = new FileManager(FILE_PATH);
        this.products = new ArrayList<>(fileManager.loadFromFile());
    }

    public static synchronized MemoryManager getInstance() {
        if (instance == null) {
            instance = new MemoryManager();
        }
        return instance;
    }

    @Override
    public synchronized void save(BakeryProduct product) {
        int index = indexOf(product.getId());
        if (index >= 0) {
            products.set(index, product);
        } else {
            products.add(product);
        }
        fileManager.saveToFile(products);
    }

    @Override
    public synchronized void delete(String id) {
        if (products.removeIf(p -> p.getId().equals(id))) {
            fileManager.saveToFile(products);
        }
    }

    @Override
    public synchronized List<BakeryProduct> findAll() {
        return new ArrayList<>(products);
    }

    private int indexOf(String id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
