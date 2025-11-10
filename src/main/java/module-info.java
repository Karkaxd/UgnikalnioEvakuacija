module lt.ugnikalnis.evakuacija {
    requires javafx.controls;
    requires javafx.fxml;

    exports lt.ugnikalnis.evakuacija;
    exports lt.ugnikalnis.evakuacija.model;
    exports lt.ugnikalnis.evakuacija.game;
    exports lt.ugnikalnis.evakuacija.ui;

    opens lt.ugnikalnis.evakuacija.ui to javafx.fxml;
}
