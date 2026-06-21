package user.litvast.techtrackclient.controller;

import javafx.stage.Stage;
import java.util.function.Consumer;

public interface PickerController<T> {
    void setPickerMode(boolean pickerMode, Consumer<T> selectionCallback);
    void setStage(Stage stage);
}