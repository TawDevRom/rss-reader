package com.example.newsaggregator.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class NewsAggregatorApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // FXML и CSS лежат в том же открытом JPMS-пакете, что и класс приложения.
        URL viewUrl = NewsAggregatorApplication.class.getResource("main-view.fxml");
        if (viewUrl == null) {
            throw new IllegalStateException("Не найден ресурс main-view.fxml в пакете клиента");
        }
        URL cssUrl = NewsAggregatorApplication.class.getResource("app.css");
        if (cssUrl == null) {
            throw new IllegalStateException("Не найден ресурс app.css в пакете клиента");
        }

        FXMLLoader loader = new FXMLLoader(viewUrl);
        Parent root = loader.load();
        Scene scene = new Scene(root, 1120, 780);
        scene.getStylesheets().add(cssUrl.toExternalForm());

        stage.setTitle("News Aggregator — Агрегатор новостей");
        stage.setMinWidth(860);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
