package ism.mae;

import ism.mae.config.Database;
import ism.mae.entity.User;
import ism.mae.repository.CategorieRepository;
import ism.mae.repository.CommandeRepository;
import ism.mae.repository.ProduitRepository;
import ism.mae.repository.UserRepository;
import ism.mae.repository.impl.CategorieRepositoryImpl;
import ism.mae.repository.impl.CommandeRepositoryImpl;
import ism.mae.repository.impl.ProduitRepositoryImpl;
import ism.mae.repository.impl.UserRepositoryImpl;
import ism.mae.service.CategorieService;
import ism.mae.service.CommandeService;
import ism.mae.service.ProduitService;
import ism.mae.service.UserService;
import ism.mae.service.impl.CategorieServiceImpl;
import ism.mae.service.impl.CommandeServiceImpl;
import ism.mae.service.impl.ProduitServiceImpl;
import ism.mae.service.impl.UserServiceImpl;
import ism.mae.views.AuthView;
import ism.mae.views.BoutiquierView;
import ism.mae.views.RsView;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // Repositories
        UserRepository userRepository = new UserRepositoryImpl();
        CategorieRepository categorieRepository = new CategorieRepositoryImpl();
        ProduitRepository produitRepository = new ProduitRepositoryImpl();
        CommandeRepository commandeRepository = new CommandeRepositoryImpl();

        // Services
        UserService userService = new UserServiceImpl(userRepository);
        CategorieService categorieService = new CategorieServiceImpl(categorieRepository);
        ProduitService produitService = new ProduitServiceImpl(produitRepository, categorieRepository);
        CommandeService commandeService = new CommandeServiceImpl(commandeRepository, produitRepository);

        // AUTHENTIFICATION
        AuthView authView = new AuthView(userService);

        Optional<User> optUser = authView.displayLogin();

        if (optUser.isEmpty()) {
            System.out.println("Application fermée.");
            Database.closeConnection();
            scanner.close();
            return;
        }

        User userConnecte = optUser.get();

        // LANCEMENT DE LA VUE SELON LE RÔLE

        switch (userConnecte.getRole()) {
            case "RESPONSABLE_STOCK":
                RsView rsView = new RsView(categorieService, produitService);
                rsView.main();
                break;

            case "BOUTIQUIER":
                BoutiquierView boutiquierView = new BoutiquierView(commandeService, produitService);
                boutiquierView.main();
                break;

            default:
                System.out.println("Rôle non reconnu.");
                break;
        }

        Database.closeConnection();
        System.out.println("\nA Bientôt !");
        scanner.close();
    }
}