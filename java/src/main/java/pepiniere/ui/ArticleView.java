package pepiniere.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pepiniere.dao.ArticleDAO;
import pepiniere.model.Article;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ArticleView {

    private static final ArticleDAO dao = new ArticleDAO();

    public static void afficherListe(Stage owner) {
        Stage s = fenetre(owner, "📦 Liste des Articles", 700, 400);
        TableView<Article> table = tableArticles();
        charger(table);
        Button refresh = new Button("🔄 Rafraîchir");
        refresh.setOnAction(e -> charger(table));
        Button fermer = new Button("✖ Fermer");
        fermer.setOnAction(e -> s.close());
        HBox btns = new HBox(10, refresh, fermer);
        btns.setAlignment(Pos.CENTER_RIGHT);
        btns.setPadding(new Insets(8));
        VBox root = new VBox(10, new Label("Tous les articles :"), table, btns);
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 700, 400));
        s.show();
    }

    public static void afficherCreation(Stage owner) {
        Stage s = fenetre(owner, "➕ Créer un Article", 380, 280);
        TextField tfDesc  = new TextField(); tfDesc.setPromptText("ex: Manguier greffé");
        TextField tfPrix  = new TextField(); tfPrix.setPromptText("ex: 5000.00");
        TextField tfStock = new TextField(); tfStock.setPromptText("ex: 50");
        Label lblMsg = new Label();
        Button btnSave = new Button("💾 Créer");
        btnSave.setStyle("-fx-background-color:#27ae60;-fx-text-fill:white;");
        btnSave.setOnAction(e -> {
            try {
                Article a = new Article();
                a.setDescription(tfDesc.getText().trim());
                a.setPrixUnitaire(new BigDecimal(tfPrix.getText().trim()));
                a.setQuantiteEnStock(Integer.parseInt(tfStock.getText().trim()));
                dao.create(a);
                lblMsg.setText("✅ Article créé avec ID auto-généré !");
                tfDesc.clear(); tfPrix.clear(); tfStock.clear();
            } catch (Exception ex) {
                lblMsg.setText("❌ " + ex.getMessage());
            }
        });
        Button fermer = new Button("✖ Fermer");
        fermer.setOnAction(e -> s.close());
        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10); form.setPadding(new Insets(15));
        form.add(new Label("Description :"), 0, 0); form.add(tfDesc, 1, 0);
        form.add(new Label("Prix (FCFA) :"), 0, 1); form.add(tfPrix, 1, 1);
        form.add(new Label("Stock :"),       0, 2); form.add(tfStock, 1, 2);
        HBox btns = new HBox(10, btnSave, fermer);
        btns.setAlignment(Pos.CENTER_RIGHT);
        VBox root = new VBox(10, form, btns, lblMsg);
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 380, 280));
        s.show();
    }

    public static void afficherAugmentation(Stage owner) {
        Stage s = fenetre(owner, "💹 Augmenter Prix", 360, 220);
        TextField tfId  = new TextField(); tfId.setPromptText("N° article");
        TextField tfPct = new TextField(); tfPct.setPromptText("ex: 10 pour +10%");
        Label lblMsg = new Label();
        Button btn = new Button("✔ Appliquer");
        btn.setStyle("-fx-background-color:#e67e22;-fx-text-fill:white;");
        btn.setOnAction(e -> {
            try {
                dao.augmenterPrix(Integer.parseInt(tfId.getText().trim()),
                                  new BigDecimal(tfPct.getText().trim()));
                lblMsg.setText("✅ Prix mis à jour !");
            } catch (Exception ex) {
                lblMsg.setText("❌ " + ex.getMessage());
            }
        });
        Button fermer = new Button("✖ Fermer");
        fermer.setOnAction(e -> s.close());
        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10); form.setPadding(new Insets(15));
        form.add(new Label("N° Article :"),   0, 0); form.add(tfId, 1, 0);
        form.add(new Label("Pourcentage :"),  0, 1); form.add(tfPct, 1, 1);
        HBox btns = new HBox(10, btn, fermer);
        btns.setAlignment(Pos.CENTER_RIGHT);
        VBox root = new VBox(10, form, btns, lblMsg);
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 360, 220));
        s.show();
    }

    public static void afficherPrixMin(Stage owner) {
        Stage s = fenetre(owner, "💰 Article Prix Minimum (Q2b)", 650, 180);
        TableView<Article> table = tableArticles();
        try {
            table.setItems(FXCollections.observableArrayList(dao.findPrixMinimum()));
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
        VBox root = new VBox(10, new Label("Article au prix minimum :"), table, btnFermer(s));
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 650, 180));
        s.show();
    }

    public static void afficherParLettre(Stage owner, String lettre) {
        Stage s = fenetre(owner, "🔍 Articles commençant par '" + lettre + "' (Q2f)", 700, 300);
        TableView<Article> table = tableArticles();
        try {
            List<Article> list = dao.findByLettre(lettre);
            table.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
        VBox root = new VBox(10, new Label("Articles commençant par '" + lettre + "' :"), table, btnFermer(s));
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 700, 300));
        s.show();
    }

    @SuppressWarnings("unchecked")
    private static TableView<Article> tableArticles() {
        TableView<Article> t = new TableView<>();
        TableColumn<Article, Integer>    cId    = new TableColumn<>("N°");
        TableColumn<Article, String>     cDesc  = new TableColumn<>("Description");
        TableColumn<Article, BigDecimal> cPrix  = new TableColumn<>("Prix (FCFA)");
        TableColumn<Article, Integer>    cStock = new TableColumn<>("Stock");
        cId.setCellValueFactory(new PropertyValueFactory<>("noArticle"));
        cDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        cPrix.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        cStock.setCellValueFactory(new PropertyValueFactory<>("quantiteEnStock"));
        cId.setPrefWidth(60); cDesc.setPrefWidth(220); cPrix.setPrefWidth(120); cStock.setPrefWidth(80);
        t.getColumns().addAll(cId, cDesc, cPrix, cStock);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return t;
    }

    private static void charger(TableView<Article> table) {
        try {
            table.setItems(FXCollections.observableArrayList(dao.findAll()));
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    static Stage fenetre(Stage owner, String titre, double w, double h) {
        Stage s = new Stage();
        s.setTitle(titre);
        s.initModality(Modality.WINDOW_MODAL);
        s.initOwner(owner);
        return s;
    }

    static HBox btnFermer(Stage s) {
        Button b = new Button("✖ Fermer");
        b.setOnAction(e -> s.close());
        HBox box = new HBox(b);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setPadding(new Insets(5));
        return box;
    }

    static void erreur(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}