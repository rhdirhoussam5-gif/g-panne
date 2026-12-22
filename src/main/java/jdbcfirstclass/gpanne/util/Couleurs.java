package jdbcfirstclass.gpanne.util;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import jdbcfirstclass.gpanne.model.Panne;

/** Colore les cases priorite et statut dans les tableaux de pannes. */
public class Couleurs {

    public static void colorer(TableColumn<Panne, Object> colonne) {
        colonne.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Object valeur, boolean vide) {
                super.updateItem(valeur, vide);
                if (vide || valeur == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(valeur.toString());
                    setStyle("-fx-text-fill: black; -fx-background-color: " + couleur(valeur.toString()));
                }
            }
        });
    }

    private static String couleur(String valeur) {
        if (valeur.equals("CRITIQUE") || valeur.equals("DECLAREE")) {
            return "#f8b4b4";
        } else if (valeur.equals("HAUTE") || valeur.equals("EN_COURS")) {
            return "#fcd9a0";
        } else if (valeur.equals("BASSE") || valeur.equals("RESOLUE")) {
            return "#b7e4c0";
        } else if (valeur.equals("MOYENNE")) {
            return "#fdf3b0";
        }
        return "#dddddd";
    }
}
