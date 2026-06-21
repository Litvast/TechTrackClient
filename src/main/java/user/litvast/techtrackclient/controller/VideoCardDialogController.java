package user.litvast.techtrackclient.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import user.litvast.techtrackclient.ClientApplication;
import user.litvast.techtrackclient.model.equipment.computer.GpuMemoryType;
import user.litvast.techtrackclient.model.equipment.computer.VideoCard;

import java.io.IOException;
import java.util.Optional;

public class VideoCardDialogController {

    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField architectureField;
    @FXML private TextField clockFrequencyField;
    @FXML private TextField turboClockFrequencyField;
    @FXML private TextField lithographyField;
    @FXML private TextField numberOfAlusField;
    @FXML private TextField numberOfTmusField;
    @FXML private TextField numberOfRopsField;
    @FXML private ComboBox<GpuMemoryType> vramTypeCombo;
    @FXML private TextField vramCapacityField;
    @FXML private TextField vramFrequencyField;
    @FXML private TextField vramBusField;
    @FXML private TextField tdpField;
    @FXML private TextField pcieVersionField;

    private VideoCard videoCard;

    @FXML
    private void initialize() {
        vramTypeCombo.setItems(FXCollections.observableArrayList(GpuMemoryType.values()));
    }

    public void setVideoCard(VideoCard vc) {
        this.videoCard = vc;
        if (vc == null) return;
        nameField.setText(vc.getName());
        manufacturerField.setText(vc.getManufacturer());
        architectureField.setText(vc.getArchitecture());
        if (vc.getClockFrequencyMHz() != null)
            clockFrequencyField.setText(vc.getClockFrequencyMHz().toString());
        if (vc.getTurboClockFrequencyMHz() != null)
            turboClockFrequencyField.setText(vc.getTurboClockFrequencyMHz().toString());
        if (vc.getLithographyNm() != null)
            lithographyField.setText(vc.getLithographyNm().toString());
        if (vc.getNumberOfAlus() != null)
            numberOfAlusField.setText(vc.getNumberOfAlus().toString());
        if (vc.getNumberOfTmus() != null)
            numberOfTmusField.setText(vc.getNumberOfTmus().toString());
        if (vc.getNumberOfRops() != null)
            numberOfRopsField.setText(vc.getNumberOfRops().toString());
        vramTypeCombo.setValue(vc.getVramType());
        if (vc.getVramCapacityMb() != null)
            vramCapacityField.setText(vc.getVramCapacityMb().toString());
        if (vc.getVramFrequencyMHz() != null)
            vramFrequencyField.setText(vc.getVramFrequencyMHz().toString());
        if (vc.getVramBusBit() != null)
            vramBusField.setText(vc.getVramBusBit().toString());
        if (vc.getTdpWatts() != null)
            tdpField.setText(vc.getTdpWatts().toString());
        pcieVersionField.setText(vc.getPcieVersion());
    }

    public VideoCard getVideoCard() {
        videoCard.setName(nameField.getText());
        videoCard.setManufacturer(manufacturerField.getText());
        videoCard.setArchitecture(architectureField.getText());
        try { videoCard.setClockFrequencyMHz(Integer.parseInt(clockFrequencyField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setTurboClockFrequencyMHz(Integer.parseInt(turboClockFrequencyField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setLithographyNm(Integer.parseInt(lithographyField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setNumberOfAlus(Integer.parseInt(numberOfAlusField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setNumberOfTmus(Integer.parseInt(numberOfTmusField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setNumberOfRops(Integer.parseInt(numberOfRopsField.getText())); } catch (NumberFormatException ignored) {}
        videoCard.setVramType(vramTypeCombo.getValue());
        try { videoCard.setVramCapacityMb(Integer.parseInt(vramCapacityField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setVramFrequencyMHz(Integer.parseInt(vramFrequencyField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setVramBusBit(Integer.parseInt(vramBusField.getText())); } catch (NumberFormatException ignored) {}
        try { videoCard.setTdpWatts(Integer.parseInt(tdpField.getText())); } catch (NumberFormatException ignored) {}
        videoCard.setPcieVersion(pcieVersionField.getText());
        return videoCard;
    }

    public static VideoCard showDialog(VideoCard initial) {
        Dialog<VideoCard> dialog = new Dialog<>();
        dialog.setTitle(initial == null || initial.getId() == null ? "Новая видеокарта" : "Редактирование видеокарты");
        dialog.setHeaderText(null);

        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("view/video-card-dialog.fxml"));
        try {
            GridPane grid = loader.load();
            dialog.getDialogPane().setContent(grid);
            VideoCardDialogController controller = loader.getController();
            if (initial == null) initial = new VideoCard();
            controller.setVideoCard(initial);

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getVideoCard();
                }
                return null;
            });

            Optional<VideoCard> result = dialog.showAndWait();
            return result.orElse(null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}