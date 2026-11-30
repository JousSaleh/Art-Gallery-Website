package com.artgallery.controller;

import com.artgallery.model.ArtworkCategory;
import com.artgallery.service.StatisticsService;
import com.artgallery.util.SceneNavigator;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.Map;

public class StatisticsController {

    // Statistics labels
    @FXML private Label totalArtworksLabel;
    @FXML private Label oilCountLabel;
    @FXML private Label pastelCountLabel;
    @FXML private Label totalLikesLabel;
    @FXML private Label totalCommentsLabel;

    // Rankings
    @FXML private ListView<String> mostLikedListView;
    @FXML private ListView<String> topRatedListView;

    @FXML
    public void initialize() {

        mostLikedListView.setPlaceholder(
                new Label("No likes yet")
        );

        topRatedListView.setPlaceholder(
                new Label("No ratings yet")
        );

        refreshStatistics();
    }

    private void refreshStatistics() {

        StatisticsService statistics = new StatisticsService();

        Map<ArtworkCategory, Long> categoryCounts =
                statistics.countArtworksPerCategory();

        long oilCount = categoryCounts.getOrDefault(
                ArtworkCategory.OIL, 0L
        );

        long pastelCount = categoryCounts.getOrDefault(
                ArtworkCategory.PASTEL, 0L
        );

        totalArtworksLabel.setText(
                "Total artworks: " + statistics.getTotalArtworks()
        );

        oilCountLabel.setText(
                "Oil paintings: " + oilCount
        );

        pastelCountLabel.setText(
                "Pastel paintings: " + pastelCount
        );

        totalLikesLabel.setText(
                "Total likes: " + statistics.getTotalLikes()
        );

        totalCommentsLabel.setText(
                "Total comments: " + statistics.getTotalComments()
        );

        mostLikedListView.setItems(
                FXCollections.observableArrayList(
                        statistics.getMostLikedArtworks(5)
                )
        );

        topRatedListView.setItems(
                FXCollections.observableArrayList(
                        statistics.getTopRatedArtworks(5)
                )
        );
    }

    @FXML
    private void handleRefresh() {
        refreshStatistics();
    }

    @FXML
    private void handleBack() {
        SceneNavigator.switchTo("GalleryView.fxml");
    }
}
