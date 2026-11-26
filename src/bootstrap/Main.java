package bootstrap;

import application.ProductRepository;
import application.ProductService;
import infrastructure.MemoryManager;
import presentation.gui.ViewGUI;
import presentation.ViewSoftware;
import presentation.textual.ViewTerminal;
import java.awt.GraphicsEnvironment;


public class Main {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0].trim().toLowerCase() : "";
        if (mode.equals("gui") && GraphicsEnvironment.isHeadless()) {
            System.out.println("Ambiente sem interface gráfica. Iniciando no terminal.");
            mode = "terminal";
        }
        ProductRepository repository;
        try {
            repository = MemoryManager.getInstance();
        } catch (RuntimeException e) {
            System.err.println("Erro ao iniciar o sistema: " + e.getMessage());
            System.exit(1);
            return;
        }

        ProductService service = new ProductService(repository);
        ViewSoftware view = mode.equals("gui") ? new ViewGUI(service) : new ViewTerminal(service);
        view.showHome();
    }
}
