package ism.mae.views;

import ism.mae.entity.User;
import ism.mae.service.UserService;
import java.util.Optional;
import java.util.Scanner;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class AuthView {
    
    private final UserService userService;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * @return 
     */
    public Optional<User> displayLogin() {
        Optional<User> optUser = Optional.empty();

        do {
            System.out.println("\n=============================================");
            System.out.println("  GESTION COMMERCIALE (GESCOM) - CONNEXION");
            System.out.println("=============================================");
            
            System.out.print("Login (rs/bt) : ");
            String login = scanner.nextLine();
            
            System.out.print("Password (rs/bt) : ");
            String password = scanner.nextLine();

            optUser = userService.authenticate(login, password);

            if (optUser.isPresent()) {
                User userConnecte = optUser.get();
                System.out.println("\nBienvenue, " + userConnecte.getName() + " ! (Rôle: " + userConnecte.getRole() + ")");
                break;
            } else {
                System.out.println("Login ou mot de passe incorrect. Veuillez réessayer.");
            }
        } while (true);
        
        return optUser;
    }
}