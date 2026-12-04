package com.artgallery.controller;

import com.artgallery.model.Artwork;
import com.artgallery.model.Comment;
import com.artgallery.model.User;
import com.artgallery.service.CommentService;
import com.artgallery.service.LikeService;
import com.artgallery.service.RatingService;
import com.artgallery.util.ImageHelper;
import com.artgallery.util.InputValidator;
import com.artgallery.util.SceneNavigator;
import com.artgallery.util.UserSession;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ArtworkDetailsController {

    @FXML private Button backButton;
    @FXML private ImageView artworkImageView;
    @FXML private Label titleLabel;
    @FXML private Label artistLabel;
    @FXML private Label categoryLabel;
    @FXML private TextArea descriptionArea;

    // Likes
    @FXML private Button likeButton;
    @FXML private Label likesCountLabel;

    // Ratings
    @FXML private Slider ratingSlider;
    @FXML private Label ratingValueLabel;
    @FXML private Button submitRatingButton;
    @FXML private Label averageRatingLabel;

    // Comments
    @FXML private ListView<Comment> commentsListView;
    @FXML private TextArea commentArea;
    @FXML private Label charCountLabel;
    @FXML private Button addCommentButton;

    @FXML private Label messageLabel;

    private final LikeService likeService = new LikeService();
    private final RatingService ratingService = new RatingService();

    private Artwork artwork;
    private String username;   // the logged-in user

    @FXML
    public void initialize() {

        // Action event: back to the gallery (works even if no artwork is selected)
        backButton.setOnAction(e -> SceneNavigator.switchTo("GalleryView.fxml"));

        likeService.loadLikes();
        ratingService.loadRatings();

        artwork = UserSession.getSelectedArtwork();
        if (artwork == null) {
            messageLabel.setText("Artwork not found.");
            return;
        }

        displayArtwork();
        updateLikeDisplay();
        updateRatingDisplay();
        updateCommentsDisplay();

        // Only a logged-in user can like, rate or comment
        User currentUser = UserSession.getCurrentUser();
        if (currentUser == null) {
            likeButton.setDisable(true);
            submitRatingButton.setDisable(true);
            addCommentButton.setDisable(true);
            commentArea.setDisable(true);
            messageLabel.setText("Please log in to like, rate or comment.");
            return;
        }
        username = currentUser.getUsername();
        updateLikeDisplay();
        updateRatingDisplay();

        // Action events (lambdas)
        likeButton.setOnAction(e -> handleLike());
        submitRatingButton.setOnAction(e -> handleRating());
        addCommentButton.setOnAction(e -> handleAddComment());

        // Property event: show the slider value while it moves
        ratingSlider.valueProperty().addListener((obs, oldValue, newValue) ->
                ratingValueLabel.setText(Math.round(newValue.doubleValue()) + " stars"));

        // Property event: character counter + enable the button only for valid text
        commentArea.textProperty().addListener((obs, oldText, newText) -> {
            charCountLabel.setText(newText.length() + " / " + CommentService.MAX_LENGTH);
            addCommentButton.setDisable(!InputValidator.isValidComment(newText));
        });

        addCommentButton.setDisable(true);
        charCountLabel.setText("0 / " + CommentService.MAX_LENGTH);
    }

    private void displayArtwork() {
        titleLabel.setText(artwork.getTitle());
        artistLabel.setText(artwork.getArtist() + " (" + artwork.getYear() + ")");
        categoryLabel.setText(artwork.getCategory().getDisplayName());
        descriptionArea.setText(artwork.getDescription());

        Image image = ImageHelper.loadImage(artwork.getImagePath());
        if (image != null) {
            artworkImageView.setImage(image);
        } else {
            messageLabel.setText("Artwork image not found.");
        }
    }

    // ---------- Likes ----------

    private void handleLike() {
        boolean liked = likeService.toggleLike(username, artwork.getId());
        updateLikeDisplay();
        messageLabel.setText(liked ? "You liked this artwork!" : "You unliked this artwork.");
    }

    private void updateLikeDisplay() {
        boolean liked = username != null && likeService.hasLiked(username, artwork.getId());
        likeButton.setText(liked ? "Unlike" : "Like");
        likesCountLabel.setText(likeService.countLikes(artwork.getId()) + " likes");
    }

    // ---------- Ratings ----------

    private void handleRating() {
        int stars = (int) Math.round(ratingSlider.getValue());
        try {
            ratingService.rateArtwork(username, artwork.getId(), stars);
            updateRatingDisplay();
            messageLabel.setText("Rating saved successfully!");
        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());
        }
    }

    private void updateRatingDisplay() {
        if (username != null) {
            int oldRating = ratingService.getUserRating(username, artwork.getId());
            if (oldRating > 0) {
                ratingSlider.setValue(oldRating);
            }
        }

        double average = ratingService.getAverageRating(artwork.getId());
        long count = ratingService.countRatings(artwork.getId());

        averageRatingLabel.setText(String.format("Average: %.1f / 5 (%d ratings)", average, count));
        ratingValueLabel.setText(Math.round(ratingSlider.getValue()) + " stars");
    }

    // ---------- Comments ----------

    private void updateCommentsDisplay() {
        commentsListView.setItems(FXCollections.observableArrayList(
                CommentService.getCommentsForArtwork(artwork.getId())));
    }

    private void handleAddComment() {
        String text = commentArea.getText();

        if (!InputValidator.isValidComment(text)) {
            messageLabel.setText("Comment must be 1-200 characters and cannot contain |");
            return;
        }

        try {
            CommentService.addComment(username, artwork.getId(), text);
            updateCommentsDisplay();
            commentArea.clear();
            messageLabel.setText("Comment added successfully!");
        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());
        }
    }
}
