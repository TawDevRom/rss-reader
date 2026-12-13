package com.example.newsaggregator.client;

import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.time.Duration;

public class MainController {
    @FXML private ListView<ArticleView> articleList;
    @FXML private TextField searchField;
    @FXML private TextField sourceNameField;
    @FXML private TextField feedUrlField;
    @FXML private Label statusLabel;
    @FXML private CheckBox unreadOnlyCheck;

    private final String apiBase = System.getenv().getOrDefault("NEWS_API_URL", "http://localhost:8080")
            .replaceAll("/$", "");
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @FXML
    public void initialize() {
        articleList.setCellFactory(list -> new ArticleCell(this::markRead, this::openLink));
        loadArticles();
    }

    @FXML public void handleSearch() { loadArticles(); }

    @FXML
    public void handleRefresh() {
        status("Обновляю RSS-источники…");
        HttpRequest request = HttpRequest.newBuilder(URI.create(apiBase + "/api/feeds/refresh"))
                .timeout(Duration.ofSeconds(90)).POST(HttpRequest.BodyPublishers.noBody()).build();
        http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        Platform.runLater(() -> status("Обновление завершено. " + response.body()));
                        Platform.runLater(this::loadArticles);
                    } else showError("Обновление RSS: HTTP " + response.statusCode() + responseDetails(response.body()));
                }).exceptionally(error -> { showError(error.getMessage()); return null; });
    }

    @FXML
    public void handleAddSource() {
        String name = sourceNameField.getText().trim();
        String url = feedUrlField.getText().trim();
        if (name.isBlank() || url.isBlank()) { status("Введите название и URL RSS-ленты"); return; }
        String json = "{\"name\":\"" + jsonEscape(name) + "\",\"feedUrl\":\"" + jsonEscape(url) + "\"}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(apiBase + "/api/sources"))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build();
        http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Platform.runLater(() -> { sourceNameField.clear(); feedUrlField.clear(); status("RSS-источник добавлен"); });
                handleRefresh();
            } else showError("Добавление источника: HTTP " + response.statusCode() + responseDetails(response.body()));
        }).exceptionally(error -> { showError(error.getMessage()); return null; });
    }

    @FXML
    public void handleExport() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить новости в CSV");
        chooser.setInitialFileName("news.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV-файл", "*.csv"));
        var target = chooser.showSaveDialog(articleList.getScene().getWindow());
        if (target == null) return;
        status("Формирую CSV…");
        HttpRequest request = HttpRequest.newBuilder(URI.create(apiBase + "/api/news/export.csv")).GET().build();
        http.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray()).thenAccept(response -> {
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                try { Files.write(target.toPath(), response.body()); status("Файл сохранён: " + target.getName()); }
                catch (IOException exception) { showError(exception.getMessage()); }
            } else showError("Не удалось получить CSV: HTTP " + response.statusCode());
        }).exceptionally(error -> { showError(error.getMessage()); return null; });
    }

    private void loadArticles() {
        String query = URLEncoder.encode(searchField.getText() == null ? "" : searchField.getText().trim(), StandardCharsets.UTF_8);
        String unread = unreadOnlyCheck.isSelected() ? "true" : "false";
        String url = apiBase + "/api/news?limit=200&unreadOnly=" + unread + "&query=" + query;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                var articles = JsonMiniParser.readArticles(response.body());
                Platform.runLater(() -> {
                    Map<String, List<ArticleView>> grouped = articles.stream()
                            .collect(Collectors.groupingBy(ArticleView::sourceName, TreeMap::new, Collectors.toList()));
                    List<ArticleView> displayItems = new ArrayList<>();
                    grouped.forEach((sourceName, sourceArticles) -> {
                        displayItems.add(ArticleView.group(sourceName));
                        displayItems.addAll(sourceArticles);
                    });
                    articleList.getItems().setAll(displayItems);
                    status("Новостей в списке: " + articles.size() + " · источников: " + grouped.size());
                });
            } else showError("Не удалось загрузить новости: HTTP " + response.statusCode() + responseDetails(response.body()));
        }).exceptionally(error -> { showError(error.getMessage()); return null; });
    }

    private void markRead(Long id) {
        if (id == null) return;
        HttpRequest request = HttpRequest.newBuilder(URI.create(apiBase + "/api/news/" + id + "/read"))
                .method("PATCH", HttpRequest.BodyPublishers.noBody()).build();
        http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenRun(() -> Platform.runLater(this::loadArticles))
                .exceptionally(error -> { showError(error.getMessage()); return null; });
    }

    private void openLink(String link) {
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(URI.create(link));
            else status("Откройте ссылку вручную: " + link);
        } catch (Exception exception) { showError("Не удалось открыть ссылку: " + exception.getMessage()); }
    }

    private String responseDetails(String body) {
        if (body == null || body.isBlank()) return "";
        String compact = body.replaceAll("\\s+", " ").trim();
        return ". Ответ сервера: " + (compact.length() > 220 ? compact.substring(0, 220) + "…" : compact);
    }

    private String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    private void status(String message) { Platform.runLater(() -> statusLabel.setText(message)); }
    private void showError(String message) { status("Ошибка: " + (message == null ? "неизвестная ошибка" : message)); }

    private static final class ArticleCell extends ListCell<ArticleView> {
        private final java.util.function.Consumer<Long> markRead;
        private final java.util.function.Consumer<String> openLink;
        ArticleCell(java.util.function.Consumer<Long> markRead, java.util.function.Consumer<String> openLink) {
            this.markRead = markRead; this.openLink = openLink;
        }
        @Override protected void updateItem(ArticleView article, boolean empty) {
            super.updateItem(article, empty);
            if (empty || article == null) { setGraphic(null); setText(null); return; }
            if (article.groupHeader()) {
                Label header = new Label(article.title());
                header.getStyleClass().add("source-header");
                setGraphic(header);
                setText(null);
                return;
            }
            VBox text = new VBox(5);
            Label title = new Label(article.title()); title.getStyleClass().add("article-title"); title.setWrapText(true);
            Label meta = new Label(article.sourceName() + " · " + article.publishedAt()); meta.getStyleClass().add("article-meta");
            Text description = new Text(article.description() == null ? "" : article.description());
            description.setWrappingWidth(770);
            Button open = new Button("Открыть новость"); open.setOnAction(event -> openLink.accept(article.link()));
            Button read = new Button(article.read() ? "Прочитано" : "Отметить прочитанной");
            read.setDisable(article.read()); read.setOnAction(event -> markRead.accept(article.id()));
            HBox actions = new HBox(8, open, read);
            text.getChildren().addAll(title, meta, description, actions);
            HBox row = new HBox(12);
            row.getStyleClass().add("article-card");
            if (article.imageUrl() != null && !article.imageUrl().isBlank()) {
                try {
                    ImageView image = new ImageView(new Image(article.imageUrl(), 130, 88, true, true, true));
                    image.setFitWidth(130); image.setFitHeight(88); row.getChildren().add(image);
                } catch (IllegalArgumentException ignored) { /* превью необязательно */ }
            }
            row.getChildren().add(text);
            FadeTransition fade = new FadeTransition(javafx.util.Duration.millis(260), row);
            fade.setFromValue(0.25);
            fade.setToValue(1.0);
            fade.play();
            setGraphic(row);
            setText(null);
        }
    }
}
