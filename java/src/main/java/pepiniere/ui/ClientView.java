package pepiniere.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import pepiniere.dao.ClientDAO;
import pepiniere.model.Client;

import java.sql.SQLException;
import java.util.List;

public class ClientView {

    private static final ClientDAO dao = new ClientDAO();

    public static void afficherListe(Stage owner) {
        Stage s = ArticleView.fenetre(owner, "👤 Liste des Clients", 580, 380);
        TableView<Client> table = tableClients();
        charger(table);
        Button refresh = new Button("🔄 Rafraîchir");
        refresh.setOnAction(e -> charger(table));
        Button fermer = new Button("✖ Fermer");
        fermer.setOnAction(e -> s.close());
        HBox btns = new HBox(10, refresh, fermer);
        btns.setAlignment(Pos.CENTER_RIGHT);
        btns.setPadding(new Insets(8));
        VBox root = new VBox(10, new Label("Liste des clients :"), table, btns);
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 580, 380));
        s.show();
    }

    public static void afficherModif(Stage owner) {
        Stage s = ArticleView.fenetre(owner, "✏ Modifier un Client", 380, 230);
        TextField tfId  = new TextField(); tfId.setPromptText("N° client");
        TextField tfNom = new TextField(); tfNom.setPromptText("Nouveau nom");
        TextField tfTel = new TextField(); tfTel.setPromptText("Nouveau téléphone");
        Label lblMsg = new Label();
        Button btn = new Button("💾 Modifier");
        btn.setStyle("-fx-background-color:#2980b9;-fx-text-fill:white;");
        btn.setOnAction(e -> {
            try {
                Client c = new Client(
                    Integer.parseInt(tfId.getText().trim()),
                    tfNom.getText().trim(),
                    tfTel.getText().trim()
                );
                dao.update(c);
                lblMsg.setText("✅ Client modifié !");
            } catch (Exception ex) {
                lblMsg.setText("❌ " + ex.getMessage());
            }
        });
        Button fermer = new Button("✖ Fermer");
        fermer.setOnAction(e -> s.close());
        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10); form.setPadding(new Insets(15));
        form.add(new Label("N° Client :"),  0, 0); form.add(tfId,  1, 0);
        form.add(new Label("Nom :"),        0, 1); form.add(tfNom, 1, 1);
        form.add(new Label("Téléphone :"),  0, 2); form.add(tfTel, 1, 2);
        HBox btns = new HBox(10, btn, fermer);
        btns.setAlignment(Pos.CENTER_RIGHT);
        VBox root = new VBox(10, form, btns, lblMsg);
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 380, 230));
        s.show();
    }

    public static void afficherSuppression(Stage owner) {
        Stage s = ArticleView.fenetre(owner, "🗑 Supprimer un Client", 340, 180);
        TextField tfId = new TextField(); tfId.setPromptText("N° client à supprimer");
        Label lblMsg = new Label();
        Button btn = new Button("🗑 Supprimer");
        btn.setStyle("-fx-background-color:#e74c3c;-fx-text-fill:white;");
        btn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le client " + tfId.getText() + " ?",
                ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(b -> {
                if (b == ButtonType.YES) {
                    try {
                        dao.delete(Integer.parseInt(tfId.getText().trim()));
                        lblMsg.setText("✅ Client supprimé !");
                    } catch (Exception ex) {
                        lblMsg.setText("❌ " + ex.getMessage());
                    }
                }
            });
        });
        Button fermer = new Button("✖ Fermer");
        fermer.setOnAction(e -> s.close());
        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10); form.setPadding(new Insets(15));
        form.add(new Label("N° Client :"), 0, 0); form.add(tfId, 1, 0);
        HBox btns = new HBox(10, btn, fermer);
        btns.setAlignment(Pos.CENTER_RIGHT);
        VBox root = new VBox(10, form, btns, lblMsg);
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root, 340, 180));
        s.show();
    }

    @SuppressWarnings("unchecked")
    private static TableView<Client> tableClients() {
        TableView<Client> t = new TableView<>();
        TableColumn<Client, Integer> cId  = new TableColumn<>("N°");
        TableColumn<Client, String>  cNom = new TableColumn<>("Nom");
        TableColumn<Client, String>  cTel = new TableColumn<>("Téléphone");
        cId.setCellValueFactory(new PropertyValueFactory<>("noClient"));
        cNom.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        cTel.setCellValueFactory(new PropertyValueFactory<>("noTelephone"));
        cId.setPrefWidth(60); cNom.setPrefWidth(260); cTel.setPrefWidth(150);
        t.getColumns().addAll(cId, cNom, cTel);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return t;
    }

    private static void charger(TableView<Client> table) {
        try {
            List<Client> list = dao.findAll();
            table.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException ex) {
            ArticleView.erreur(ex.getMessage());
        }
    }
}