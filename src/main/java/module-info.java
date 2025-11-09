module lt.ugnikalnis.evakuacija {
    requires javafx.controls;
    requires javafx.fxml;

    opens lt.ugnikalnis.evakuacija to javafx.fxml;
    opens lt.ugnikalnis.evakuacija.ui to javafx.fxml;

    exports lt.ugnikalnis.evakuacija;
}
