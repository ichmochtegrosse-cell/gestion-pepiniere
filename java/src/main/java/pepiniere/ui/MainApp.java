package pepiniere.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MainApp extends Application {

    public enum Role { MAGASINIER, RESPONSABLE }

    private Role  roleActuel;
    private Stage primaryStage;

    // Menus à griser selon le rôle
    private MenuItem menuNouvelleCommande;
    private MenuItem menuSupprimerCommande;
    private MenuItem menuGererClients;
    private MenuItem menuSupprimerClient;
    private MenuItem menuAugmenterPrix;
    private MenuItem menuAdministration;
    private MenuItem menuRapports;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        afficherLogin();
    }

    private void afficherLogin() {
        Stage login = new Stage();
        login.setTitle("Pépinière — Connexion");
        login.setResizable(false);

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #1a3c5e;");

        Label titre = new Label("🌿 Pépinière UFHB");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titre.setTextFill(Color.WHITE);

        Label sous = new Label("M2 BDGL — Gestion Commerciale");
        sous.setFont(Font.font("Arial", 13));
        sous.setTextFill(Color.LIGHTGRAY);

        TextField     tfUser = new TextField();
        tfUser.setPromptText("Login");
        tfUser.setMaxWidth(220);

        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Mot de passe");
        pfPass.setMaxWidth(220);

        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("Magasinier", "Responsable");
        cbRole.setValue("Magasinier");
        cbRole.setMaxWidth(220);

        Label lblErr = new Label();
        lblErr.setTextFill(Color.SALMON);

        Button btnConn = new Button("Se connecter");
        btnConn.setStyle("-fx-background-color:#27ae60;-fx-text-fill:white;-fx-font-size:13px;-fx-padding:8 20;");
        btnConn.setOnAction(e -> {
            String user = tfUser.getText().trim();
            String pass = pfPass.getText();
            String role = cbRole.getValue();
            if (authentifier(user, pass, role)) {
                roleActuel = role.equals("Responsable") ? Role.RESPONSABLE : Role.MAGASINIER;
                login.close();
                ouvrirApp(user);
            } else {
                lblErr.setText("Identifiants incorrects !");
                pfPass.clear();
            }
        });

        root.getChildren().addAll(titre, sous,
            new Label("") {{setTextFill(Color.WHITE);}},
            styledLabel("Login :"), tfUser,
            styledLabel("Mot de passe :"), pfPass,
            styledLabel("Rôle :"), cbRole,
            btnConn, lblErr);

        login.setScene(new Scene(root, 320, 420));
        login.show();
    }

    private boolean authentifier(String user, String pass, String role) {
        return switch (role) {
            case "Magasinier"  -> user.equals("magasinier")  && pass.equals("mag2024");
            case "Responsable" -> user.equals("responsable") && pass.equals("resp2024");
            default -> false;
        };
    }

    private void ouvrirApp(String username) {
        primaryStage.setTitle("Pépinière — " + username.toUpperCase());
        BorderPane layout = new BorderPane();
        layout.setTop(new VBox(construireMenuBar(), construireBarreInfo(username)));
        layout.setCenter(construireAccueil());
        layout.setBottom(construireStatut());
        appliquerRestrictions();
        primaryStage.setScene(new Scene(layout, 1000, 650));
        primaryStage.show();
    }

    private MenuBar construireMenuBar() {
        MenuBar bar = new MenuBar();

        // Menu Articles
        Menu mArt = new Menu("📦 Articles");
        MenuItem mCreerArt  = new MenuItem("Créer un article");
        MenuItem mListeArt  = new MenuItem("Consulter articles");
        menuAugmenterPrix   = new MenuItem("Augmenter prix (%)");
        MenuItem mPrixMin   = new MenuItem("Article prix minimum");
        MenuItem mArtM      = new MenuItem("Articles commençant par M");
        mCreerArt.setOnAction(e  -> ArticleView.afficherCreation(primaryStage));
        mListeArt.setOnAction(e  -> ArticleView.afficherListe(primaryStage));
        menuAugmenterPrix.setOnAction(e -> ArticleView.afficherAugmentation(primaryStage));
        mPrixMin.setOnAction(e   -> ArticleView.afficherPrixMin(primaryStage));
        mArtM.setOnAction(e      -> ArticleView.afficherParLettre(primaryStage, "M"));
        mArt.getItems().addAll(mCreerArt, mListeArt, new SeparatorMenuItem(),
                               menuAugmenterPrix, mPrixMin, mArtM);

        // Menu Clients
        Menu mCli = new Menu("👤 Clients");
        MenuItem mListeCli  = new MenuItem("Consulter clients");
        menuGererClients    = new MenuItem("Modifier un client");
        menuSupprimerClient = new MenuItem("Supprimer un client");
        mListeCli.setOnAction(e      -> ClientView.afficherListe(primaryStage));
        menuGererClients.setOnAction(e    -> ClientView.afficherModif(primaryStage));
        menuSupprimerClient.setOnAction(e -> ClientView.afficherSuppression(primaryStage));
        mCli.getItems().addAll(mListeCli, new SeparatorMenuItem(),
                               menuGererClients, menuSupprimerClient);

        // Menu Commandes
        Menu mCmd = new Menu("📋 Commandes");
        MenuItem mListeCmd  = new MenuItem("Consulter commandes");
        menuNouvelleCommande  = new MenuItem("Nouvelle commande");
        menuSupprimerCommande = new MenuItem("Supprimer commande");
        MenuItem mQ2a = new MenuItem("Commandes client #10 (Q2a)");
        MenuItem mQ2c = new MenuItem("Commandes du 02/06/2000 (Q2c)");
        MenuItem mQ2d = new MenuItem("Livraisons client #10 (Q2d)");
        MenuItem mQ2e = new MenuItem("Livraisons 04/06/2000 (Q2e)");
        mListeCmd.setOnAction(e -> CommandeView.afficherListe(primaryStage));
        mQ2a.setOnAction(e -> CommandeView.afficherQ2a(primaryStage));
        mQ2c.setOnAction(e -> CommandeView.afficherQ2c(primaryStage));
        mQ2d.setOnAction(e -> CommandeView.afficherQ2d(primaryStage));
        mQ2e.setOnAction(e -> CommandeView.afficherQ2e(primaryStage));
        mCmd.getItems().addAll(mListeCmd, menuNouvelleCommande, menuSupprimerCommande,
                               new SeparatorMenuItem(), mQ2a, mQ2c, mQ2d, mQ2e);

        // Menu Rapports
        menuRapports = new MenuItem("Générer rapports");
        Menu mRap = new Menu("📊 Rapports");
        menuRapports.setOnAction(e -> info("Rapports", "Fonctionnalité disponible."));
        mRap.getItems().add(menuRapports);

        // Menu Administration
        menuAdministration = new MenuItem("Administration BD");
        Menu mAdmin = new Menu("⚙ Admin");
        menuAdministration.setOnAction(e -> info("Administration", "Accès réservé au Responsable."));
        mAdmin.getItems().add(menuAdministration);

        // Menu Session
        Menu mSess = new Menu("🔒 Session");
        MenuItem mDeco = new MenuItem("Se déconnecter");
        mDeco.setOnAction(e -> { primaryStage.close(); afficherLogin(); });
        mSess.getItems().add(mDeco);

        bar.getMenus().addAll(mArt, mCli, mCmd, mRap, mAdmin, mSess);
        return bar;
    }

    private void appliquerRestrictions() {
        if (roleActuel == Role.MAGASINIER) {
            menuNouvelleCommande.setDisable(true);
            menuSupprimerCommande.setDisable(true);
            menuGererClients.setDisable(true);
            menuSupprimerClient.setDisable(true);
            menuAugmenterPrix.setDisable(true);
            menuAdministration.setDisable(true);
            menuRapports.setDisable(true);
        }
    }

    private HBox construireBarreInfo(String username) {
        HBox bar = new HBox();
        bar.setPadding(new Insets(4, 12, 4, 12));
        bar.setStyle("-fx-background-color:#2c3e50;");
        String role = roleActuel == Role.RESPONSABLE ? "Responsable" : "Magasinier";
        String col  = roleActuel == Role.RESPONSABLE ? "#2ecc71" : "#f39c12";
        Label l = new Label("👤 " + username.toUpperCase() + "  |  Rôle : " + role);
        l.setTextFill(Color.web(col));
        l.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        bar.getChildren().add(l);
        return bar;
    }

    private VBox construireAccueil() {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        box.setStyle("-fx-background-color:#ecf0f1;");

        Label t = new Label("🌿 Bienvenue dans la Pépinière");
        t.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        t.setTextFill(Color.web("#1a3c5e"));

        Label s = new Label("KOUADIO KOUASSI HIPOLITE & KOUADIO KOUAKOU JEAN MARC\nMaster 2 BDGL — Université Félix Houphouët-Boigny — UFR MI");
        s.setFont(Font.font("Arial", 13));
        s.setTextFill(Color.GRAY);
        s.setAlignment(Pos.CENTER);

        HBox cartes = new HBox(15);
        cartes.setAlignment(Pos.CENTER);
        cartes.getChildren().addAll(
            carte("📦", "Articles",  "#3498db", () -> ArticleView.afficherListe(primaryStage)),
            carte("👤", "Clients",   "#2ecc71", () -> ClientView.afficherListe(primaryStage)),
            carte("📋", "Commandes", "#e67e22", () -> CommandeView.afficherListe(primaryStage))
        );
        box.getChildren().addAll(t, cartes, s);
        return box;
    }

    private VBox carte(String icone, String label, String couleur, Runnable action) {
        VBox c = new VBox(8);
        c.setAlignment(Pos.CENTER);
        c.setPrefSize(150, 120);
        c.setPadding(new Insets(15));
        c.setStyle("-fx-background-color:" + couleur + ";-fx-background-radius:10;-fx-cursor:hand;");
        Label i = new Label(icone); i.setFont(Font.font(34));
        Label l = new Label(label); l.setFont(Font.font("Arial", FontWeight.BOLD, 14)); l.setTextFill(Color.WHITE);
        c.getChildren().addAll(i, l);
        c.setOnMouseClicked(e -> action.run());
        c.setOnMouseEntered(e -> c.setOpacity(0.8));
        c.setOnMouseExited(e  -> c.setOpacity(1.0));
        return c;
    }

    private HBox construireStatut() {
        HBox bar = new HBox();
        bar.setPadding(new Insets(4, 10, 4, 10));
        bar.setStyle("-fx-background-color:#bdc3c7;");
        bar.getChildren().add(new Label("✅ PostgreSQL 17 — localhost:5432/pepiniere"));
        return bar;
    }

    private Label styledLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.LIGHTGRAY);
        l.setFont(Font.font("Arial", 12));
        return l;
    }

    private void info(String titre, String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}