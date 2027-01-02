package com.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/** About page content for the Admin dashboard. */
public final class AboutUsPage {

    private static final String GREEN = KrushiNextTheme.DARK_GREEN;
    private static final String PRIMARY = KrushiNextTheme.PRIMARY_GREEN;
    private static final String MUTED = KrushiNextTheme.MUTED_TEXT;

    public VBox getPageContent() {
        VBox content = new VBox(18);
        content.setPadding(new Insets(26, 30, 42, 30));
        content.setFillWidth(true);
        content.setStyle("-fx-background-color: transparent;");
        content.getChildren().addAll(
            createHero(),
            createFeatureSection(),
            createMissionCard(),
            createThanksCard(),
            createShashiBagalCard(),
            createInstructorSection(),
            createMentorSection(),
            createTeamLeaderCard(),
            createTeamSection()
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        KrushiNextTheme.applyScrollPane(scrollPane);

        VBox page = new VBox(scrollPane);
        page.setMinSize(0, 0);
        KrushiNextTheme.applyDashboardBackground(page);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        return page;
    }

    private VBox createHero() {
        Label title = new Label("About KrushiNext");
        title.setStyle("-fx-text-fill: " + GREEN + "; -fx-font-size: 32px; -fx-font-weight: bold;");

        Label tagline = new Label("Grow Smarter. Farm Greener.");
        tagline.setStyle("-fx-text-fill: " + PRIMARY + "; -fx-font-size: 17px; -fx-font-weight: bold;");

        Label description = bodyText(
            "KrushiNext is a digital agriculture platform connecting farmers, nurseries, and delivery partners. "
            + "It brings crop guidance, product discovery, order management, and delivery updates together "
            + "to support informed decisions and stronger farming communities.");

        VBox hero = new VBox(10, title, tagline, description);
        hero.setStyle(KrushiNextTheme.GLASS_CARD_STYLE + "-fx-padding: 24;");
        return hero;
    }

    private FlowPane createFeatureSection() {
        FlowPane features = new FlowPane(14, 14);
        features.setPrefWrapLength(900);
        features.getChildren().addAll(
            featureCard("\uD83C\uDF31  Smart Farming", "Practical crop guidance and tools help farmers plan and care for their crops."),
            featureCard("\uD83D\uDED2  Nursery Marketplace", "Discover nursery products, place orders, and manage buyer enquiries in one place."),
            featureCard("\uD83D\uDE9A  Reliable Delivery", "Track delivery assignments and order progress between nurseries and farmers.")
        );
        return features;
    }

    private VBox featureCard(String title, String description) {
        Label heading = new Label(title);
        heading.setWrapText(true);
        heading.setStyle("-fx-text-fill: " + PRIMARY + "; -fx-font-size: 17px; -fx-font-weight: bold;");
        VBox card = new VBox(8, heading, bodyText(description));
        card.setMinWidth(220);
        card.setPrefWidth(270);
        card.setMaxWidth(340);
        card.setStyle(KrushiNextTheme.GLASS_CARD_STYLE + "-fx-padding: 18;");
        return card;
    }

    private VBox createMissionCard() {
        Label heading = sectionTitle("Our Mission");
        Label mission = new Label(
            "Empowering farmers and nurseries with smarter tools, trusted connections, and sustainable growth.");
        mission.setWrapText(true);
        mission.setStyle("-fx-text-fill: " + GREEN + "; -fx-font-size: 20px; -fx-font-weight: bold;");
        VBox card = sectionCard(heading, mission);
        card.setStyle(KrushiNextTheme.SECTION_STYLE + "-fx-padding: 22;");
        return card;
    }

    private VBox createThanksCard() {
        Label heading = sectionTitle("A Special Thanks to Core2web");
        Label paragraph = bodyText(
            "We sincerely thank Core2web for providing us with a strong foundation in programming and technology. "
            + "Their practical learning approach and continuous guidance helped us develop the technical skills, "
            + "confidence, and problem-solving abilities needed to transform our ideas into a meaningful project.");
        return sectionCard(heading, paragraph);
    }

    private HBox createShashiBagalCard() {
        VBox text = new VBox(6,
            smallAccent("A Special Thanks to Our Respected Sir"),
            personName("Prof. Shashi Bagal Sir"),
            personRole("Founder, Core2web"),
            bodyText("Thank you for your valuable guidance, constant support, and encouragement throughout this journey."));
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox card = new HBox(20, avatar("SB", 88), text);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(KrushiNextTheme.GLASS_CARD_STYLE + "-fx-padding: 22;");
        return card;
    }

    private VBox createInstructorSection() {
        FlowPane people = new FlowPane(14, 14);
        people.setAlignment(Pos.CENTER_LEFT);
        people.setPrefWrapLength(900);
        people.getChildren().addAll(
            instructorCard("SP", "Sachin Patil Sir"),
            instructorCard("PB", "Pramod Bansode Sir"),
            instructorCard("AJ", "Akshay Jagtap Sir")
        );
        return sectionCard(sectionTitle("Meet Our Instructors"), people,
            centeredText("Together, we learn, grow, and build better futures."));
    }

    private VBox instructorCard(String initials, String name) {
        VBox card = personCard(initials, name, "Instructor");
        card.setMinWidth(190);
        card.setPrefWidth(215);
        return card;
    }

    private VBox createMentorSection() {
        FlowPane people = new FlowPane(14, 14);
        people.setAlignment(Pos.CENTER_LEFT);
        people.setPrefWrapLength(700);
        people.getChildren().addAll(
            personCard("SS", "Subodh Sir", "Super Mentor"),
            personCard("GS", "Govind Sir", "Super Mentor")
        );
        String initials = "SS"; // Example initials, replace with actual values
        var imageResource = getClass().getResource("/assets/" + initials + ".jpeg");
        return sectionCard(sectionTitle("Our Super Mentors"), people);
    }

    private HBox createTeamLeaderCard() {
        VBox text = new VBox(6,
            smallAccent("Thank You to Our Team Leader"),
            personName("Sudarshana Didi"),
            bodyText("We sincerely thank you for your exceptional leadership, constant guidance, and unwavering support throughout the development of this project. Your valuable insights and encouragement helped us overcome challenges, improve our ideas, and work together effectively as a team."));
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox card = new HBox(20, text, avatar("SD", 88));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(KrushiNextTheme.GLASS_CARD_STYLE + "-fx-padding: 22;");
        return card;
    }

    private VBox createTeamSection() {
        FlowPane people = new FlowPane(14, 14);
        people.setAlignment(Pos.CENTER_LEFT);
        people.setPrefWrapLength(900);
        people.getChildren().addAll(
            personCard("SN", "Snehal Nichit", "Team Leader"),
            personCard("AS", "Asmita Survase", "Team Member"),
            personCard("TS", "Tanvi Sapkal", "Team Member")
        );
        return sectionCard(sectionTitle("Meet Our Team"), people,
            centeredText("Together, we build better tomorrows."));
    }

    private VBox personCard(String initials, String name, String role) {
        VBox card = new VBox(9, avatar(initials, 66), personName(name), personRole(role));
        card.setAlignment(Pos.CENTER);
        card.setMinWidth(165);
        card.setPrefWidth(195);
        card.setStyle(KrushiNextTheme.INNER_CARD_STYLE + "-fx-padding: 16;");
        return card;
    }

    private Node avatar(String initials, double size) {
    StackPane circle = new StackPane();

    circle.setMinSize(size, size);
    circle.setPrefSize(size, size);
    circle.setMaxSize(size, size);

        var imageResource = getClass().getResource("/assets/" + initials + ".jpeg");
        if (imageResource == null) {
            imageResource = getClass().getResource("/assets/" + initials + ".jpg");
        }
        if (imageResource == null) {
            imageResource = getClass().getResource("/assets/" + initials + ".jpeg");
        }

        if (imageResource != null) {
        double imageSize = size - 4;

        ImageView imageView = new ImageView(
                new Image(imageResource.toExternalForm())
        );
        imageView.setFitWidth(imageSize);
        imageView.setFitHeight(imageSize);
        imageView.setPreserveRatio(false);
        imageView.setClip(new Circle(
                imageSize / 2,
                imageSize / 2,
                imageSize / 2
        ));

        circle.getChildren().add(imageView);
    } else {
        Label label = new Label(initials);
        label.setStyle(
                "-fx-text-fill: white;"
                + "-fx-font-size: " + (int) (size * 0.32) + "px;"
                + "-fx-font-weight: bold;"
        );
        circle.getChildren().add(label);
    }

    circle.setStyle(
            "-fx-background-color: " + PRIMARY + ";"
            + "-fx-background-radius: 100;"
            + "-fx-border-color: " + KrushiNextTheme.LIGHT_GREEN + ";"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 100;"
    );

    return circle;
}

    private VBox sectionCard(Node... children) {
        VBox card = new VBox(12, children);
        card.setFillWidth(true);
        card.setStyle(KrushiNextTheme.GLASS_CARD_STYLE + "-fx-padding: 22;");
        return card;
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + GREEN + "; -fx-font-size: 21px; -fx-font-weight: bold;");
        return label;
    }

    private Label personName(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + PRIMARY + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        return label;
    }

    private Label personRole(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private Label smallAccent(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + PRIMARY + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private Label bodyText(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 14px; -fx-line-spacing: 3;");
        return label;
    }

    private Label centeredText(String text) {
        Label label = bodyText(text);
        label.setAlignment(Pos.CENTER);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setStyle(label.getStyle() + "-fx-font-style: italic; -fx-font-weight: bold;");
        return label;
    }
}
