/**
 * Game module
 */
module cs230.group3 {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;

    opens cs230.group3 to javafx.fxml;
    exports cs230.group3;
}
