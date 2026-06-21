package user.litvast.techtrackclient.font;

import javafx.scene.text.Font;
import user.litvast.techtrackclient.ClientApplication;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

public class FontLoader {

    private static final List<String> fontNameList = Arrays.asList("boncei");

    public static void loadFonts() {
        for (String fontName : fontNameList) {
            try (InputStream inputStream = ClientApplication.class.getResourceAsStream("fonts/" + fontName + ".ttf")) {
                if (inputStream == null) throw new RuntimeException("Файл шрифта не найден по адресу: fonts/" + fontName + ".ttf");

                Font font = Font.loadFont(inputStream, 12);

                if (font == null) throw new RuntimeException("Не удалось загрузить шрифт по адресу: fonts/" + fontName + ".ttf");

            } catch (IOException e) {
                throw new RuntimeException("Ошибка загрузки шрифта \"" + fontName + "\".");
            }
        }
    }
}
