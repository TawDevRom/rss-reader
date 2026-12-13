module com.newsaggregator.client {
    requires com.newsaggregator.core;
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires java.desktop;

    exports com.example.newsaggregator.client;
    opens com.example.newsaggregator.client to javafx.fxml;
}
