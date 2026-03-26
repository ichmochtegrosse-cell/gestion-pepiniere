package pepiniere.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import pepiniere.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeView {
    public static void afficherListe(Stage owner) {
        afficher(owner, "Commandes", List.of("N Cmd","Date","Client"), "SELECT co.noCommande,co.dateCommande,c.nomClient FROM Commande co JOIN Client c ON co.noClient=c.noClient ORDER BY co.noCommande", 600, 400);
    }
    public static void afficherQ2a(Stage owner) {
        afficher(owner, "Q2a", List.of("N Cmd","Date"), "SELECT noCommande,dateCommande FROM Commande WHERE noClient=10 AND noCommande>5 ORDER BY noCommande", 450, 280);
    }
    public static void afficherQ2c(Stage owner) {
        afficher(owner, "Q2c", List.of("N Client","Tel","N Cmd"), "SELECT c.noClient,c.noTelephone,co.noCommande FROM Client c JOIN Commande co ON c.noClient=co.noClient WHERE co.dateCommande='2000-06-02' ORDER BY c.noClient", 500, 250);
    }
    public static void afficherQ2d(Stage owner) {
        afficher(owner, "Q2d", List.of("N Livraison"), "SELECT DISTINCT dl.noLivraison FROM DetailLivraison dl JOIN Commande co ON dl.noCommande=co.noCommande WHERE co.noClient=10 ORDER BY dl.noLivraison", 350, 280);
    }
    public static void afficherQ2e(Stage owner) {
        afficher(owner, "Q2e", List.of("N Livraison"), "SELECT l.noLivraison FROM Livraison l JOIN DetailLivraison dl ON l.noLivraison=dl.noLivraison WHERE l.dateLivraison='2000-06-04' GROUP BY l.noLivraison HAVING COUNT(*)>=2 ORDER BY l.noLivraison", 350, 220);
    }
    @SuppressWarnings("unchecked")
    private static void afficher(Stage owner, String titre, List<String> cols, String sql, double w, double h) {
        Stage s = ArticleView.fenetre(owner, titre, w, h);
        TableView<List<String>> table = new TableView<>();
        for (int i = 0; i < cols.size(); i++) {
            final int idx = i;
            TableColumn<List<String>,String> col = new TableColumn<>(cols.get(i));
            col.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().size()>idx ? d.getValue().get(idx) : ""));
            col.setPrefWidth(150);
            table.getColumns().add(col);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        try (Connection conn=DatabaseConnection.getInstance(); Statement stmt=conn.createStatement(); ResultSet rs=stmt.executeQuery(sql)) {
            List<List<String>> rows=new ArrayList<>();
            int nb=rs.getMetaData().getColumnCount();
            while(rs.next()){List<String> row=new ArrayList<>();for(int i=1;i<=nb;i++){String v=rs.getString(i);row.add(v!=null?v:"");}rows.add(row);}
            table.setItems(FXCollections.observableArrayList(rows));
        } catch(SQLException ex){table.setPlaceholder(new Label("Erreur: "+ex.getMessage()));}
        Label info=new Label("Resultats: "+table.getItems().size()+" ligne(s)");
        VBox root=new VBox(10,new Label(titre),table,info,ArticleView.btnFermer(s));
        root.setPadding(new Insets(15));
        s.setScene(new Scene(root,w,h));
        s.show();
    }
}