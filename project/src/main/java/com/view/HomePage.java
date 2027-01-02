
package com.view;

import com.config.FirebaseConfig;
//import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
//import javafx.scene.control.Dialog;
//import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HomePage {

    public Stage primaryStage;

    private final String green = "#08784F";
    private final String darkGreen = "#06452F";
    private final String background = "#F5FAF1";

    public void show(Stage stage) {

        primaryStage = stage;
        System.out.println(primaryStage.getWidth() + " x " + primaryStage.getHeight());
        showHomePage();

    }

    private void showHomePage() {

        VBox page = new VBox(0);
        page.setStyle("-fx-background-color: " + background + ";");

        page.getChildren().addAll(
                createNavbar(),
                createHero(),
                createRoles(),
                createFooter()
        );

        // ScrollPane scroll = new ScrollPane(page);
        // scroll.setFitToWidth(true);
        // scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        // scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        // scroll.setPannable(true);
        // scroll.setStyle("-fx-background: " + background + "; -fx-background-color: " + background + ";");

        Scene sc = new Scene(page, 1540, 790);

        primaryStage.setScene(sc);
        primaryStage.setTitle("KrushiNext");
        // ScreenUtil.setScreenSize(primaryStage);
        //primaryStage.show();
    }

    // NAVBAR

    private HBox createNavbar() {

        HBox nav = new HBox(20);
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(12, 30, 12, 30));
        nav.setStyle("-fx-background-color: white;");

        Image logo = new Image("/assets/logo.png", 50, 50, true, true);

        ImageView iv = new ImageView(logo);
        iv.setFitHeight(50);
        iv.setFitWidth(50);

        Text name = new Text("KrushiNext");
        name.setFont(Font.font("System", FontWeight.BOLD, 28));
        name.setFill(Color.web(darkGreen));

        Text tagline = new Text("Smart Farming, Better Future.");
        tagline.setFont(Font.font("System", 13));
        tagline.setFill(Color.web(green));

        VBox brand = new VBox(2, name, tagline);
        brand.setAlignment(Pos.CENTER_LEFT);

        HBox logoBox = new HBox(8, iv, brand);
        logoBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox links = new HBox(15);
        links.setAlignment(Pos.CENTER);

        Button home = greenButton("Home");
        Button about = greenButton("About Us");
        Button features = greenButton("Features");
        Button contact = greenButton("Contact Us");
        // Button login = greenButton("Login");

        home.setOnAction(e -> showHomePage());

        about.setOnAction(e -> showAboutPopup());

        features.setOnAction(e -> showFeaturesPopup());

        contact.setOnAction(e -> showContactPopup());

        // login.setOnAction(e -> showLoginOptions());

        links.getChildren().addAll(home, about, features, contact);

        nav.getChildren().addAll(logoBox, spacer, links);

        return nav;
    }

    // ABOUT US POPUP

    private void showAboutPopup() {

        Stage popup = new Stage();

        popup.initOwner(primaryStage);
        popup.initModality(Modality.WINDOW_MODAL);
        popup.setTitle("About KrushiNext");

        VBox main = new VBox(12);
        main.setPadding(new Insets(18));
        main.setStyle("-fx-background-color: #F5FAF1;");

        // TOP HERO SECTION

        VBox hero = new VBox(10);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(16));
        hero.setStyle(
                "-fx-background-color: #06452F;"
                + "-fx-background-radius: 16;"
        );

        Label logo = new Label("🌿 KrushiNext");
        logo.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 31));
        logo.setTextFill(Color.WHITE);

        Label tagline = new Label("Grow Smarter. Farm Greener.");
        tagline.setFont(Font.font("System", FontWeight.BOLD, 18));
        tagline.setTextFill(Color.web("#D5E9D8"));

        Label intro = new Label(
                "An AI-Powered Smart Agriculture Platform\n"
                + "Connecting technology with modern farming."
        );
        intro.setFont(Font.font(15));
        intro.setTextFill(Color.WHITE);
        intro.setAlignment(Pos.CENTER);
        intro.setWrapText(true);

        hero.getChildren().addAll(logo, tagline, intro);

        // MISSION, VISION AND GOAL

        HBox informationCards = new HBox(12);
        informationCards.setAlignment(Pos.CENTER);
        informationCards.setSpacing(10);

        VBox mission = aboutInfoCard(
                "🎯",
                "Our Mission",
                "Support farmers with smart technology and better farming decisions."
        );

        VBox vision = aboutInfoCard(
                "👁",
                "Our Vision",
                "Build a smarter, sustainable and connected agricultural future."
        );

        VBox goal = aboutInfoCard(
                "🌱",
                "Our Goal",
                "Connect farmers with crops, experts, nurseries and buyers."
        );

        informationCards.getChildren().addAll(
                mission, vision, goal
        );

        // WHAT MAKES US SPECIAL

        Label specialTitle = new Label("🌾 What Makes KrushiNext Special?");
        specialTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        specialTitle.setTextFill(Color.web(darkGreen));

        GridPane highlights = new GridPane();
        highlights.setHgap(12);
        highlights.setVgap(12);

        highlights.add(
                aboutHighlight("🌿", "Smart Crop Discovery"),
                0, 0
        );

        highlights.add(
                aboutHighlight("🤖", "AI Farming Assistance"),
                1, 0
        );

        highlights.add(
                aboutHighlight("📊", "Crop Health Monitoring"),
                0, 1
        );

        highlights.add(
                aboutHighlight("🤝", "Farmer & Buyer Connection"),
                1, 1
        );

        // BOTTOM MESSAGE

        Label bottomMessage = new Label(
                "Growing a smarter future, together. 🌱"
        );

        bottomMessage.setFont(Font.font("System", FontWeight.BOLD, 18));
        bottomMessage.setTextFill(Color.web(green));

        bottomMessage.setAlignment(Pos.CENTER);
        bottomMessage.setMaxWidth(Double.MAX_VALUE);

        // CLOSE BUTTON

        Button close = greenButton("Close");
        close.setPrefWidth(130);
        close.setOnAction(e -> popup.close());

        HBox closeBox = new HBox(close);
        closeBox.setAlignment(Pos.CENTER);

        main.getChildren().addAll(
                hero,
                informationCards,
                specialTitle,
                highlights,
                bottomMessage,
                closeBox
        );

        popup.setScene(new Scene(main, 820, 650));
        popup.setResizable(false);
        popup.show();
    }

    // INFORMATION CARD

    private VBox aboutInfoCard(
            String icon,
            String title,
            String description) {

        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setPrefWidth(205);
        card.setPrefHeight(130);

        card.setStyle(
                "-fx-background-color: #E6F5E3;"
                + "-fx-background-radius: 14;"
                + "-fx-border-color: #D7E9D5;"
                + "-fx-border-radius: 14;"
        );

        Label symbol = new Label(icon);
        symbol.setFont(Font.font(24));

        Label heading = new Label(title);
        heading.setFont(Font.font("System", FontWeight.BOLD, 16));
        heading.setTextFill(Color.web(darkGreen));

        Label detail = new Label(description);
        detail.setFont(Font.font(13));
        detail.setWrapText(true);
        detail.setTextFill(Color.web("#52665A"));
        detail.setAlignment(Pos.CENTER);
        detail.setMaxWidth(175);

        card.getChildren().addAll(
                symbol,
                heading,
                detail
        );

        return card;
    }

    // FEATURE HIGHLIGHT

    private HBox aboutHighlight(String icon, String title) {

        HBox item = new HBox(10);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(14));

        item.setPrefWidth(315);
        item.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #E3EDE0;"
                + "-fx-border-radius: 10;"
        );

        Label symbol = new Label(icon);
        symbol.setFont(Font.font(23));

        Label heading = new Label(title);
        heading.setFont(Font.font("System", FontWeight.BOLD, 14));
        heading.setTextFill(Color.web(darkGreen));
        heading.setWrapText(true);

        item.getChildren().addAll(symbol, heading);

        return item;
    }

    // LOGIN OPTIONS

    private void showLoginOptions() {

        Stage popupStage = new Stage();

        popupStage.initOwner(primaryStage);
        popupStage.initModality(Modality.WINDOW_MODAL);
        popupStage.setTitle("Choose Login");

        VBox content = new VBox(15);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        content.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 15;"
        );

        Label heading = new Label("Choose Your Login");
        heading.setFont(Font.font("System", FontWeight.BOLD, 23));
        heading.setTextFill(Color.web(darkGreen));

        Button admin = greenButton("Admin Login");
        Button farmer = greenButton("Farmer Login");
        Button nursery = greenButton("Nursery / Buyer Login");
        Button delivery = greenButton("Delivery Partner Login");

        admin.setMaxWidth(Double.MAX_VALUE);
        farmer.setMaxWidth(Double.MAX_VALUE);
        nursery.setMaxWidth(Double.MAX_VALUE);
        delivery.setMaxWidth(Double.MAX_VALUE);

        admin.setOnAction(e -> {
                popupStage.close();

                new com.view.AdminAccessPage().show(primaryStage);
                });

        farmer.setOnAction(e -> {
            popupStage.close();
            Platform.runLater(() ->
                    new FarmerAccessPage().show(primaryStage)
            );
        });

        nursery.setOnAction(e -> {
                popupStage.close();
                new NurseryLoginPage().show(primaryStage);
                });

        delivery.setOnAction(e -> {
            popupStage.close();
            Platform.runLater(() ->
                    new DeliveryPartnerAccessPage().show(primaryStage)
            );
        });

        content.getChildren().addAll(
                heading,
                admin,
                farmer,
                nursery,
                delivery
        );

        Scene scene = new Scene(content, 1540, 790);
        //ScreenUtil.setScreenSize(primaryStage);

        popupStage.setScene(scene);
        popupStage.setResizable(false);
        popupStage.show();
    }

    // FEATURES POPUP

    private void showFeaturesPopup() {

        Stage popup = new Stage();

        popup.initOwner(primaryStage);
        popup.initModality(Modality.WINDOW_MODAL);
        popup.setTitle("KrushiNext Features");

        VBox content = new VBox(18);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        content.setStyle(
                "-fx-background-color: #F5FAF1;"
                + "-fx-background-radius: 15;"
        );

        Label heading = new Label("🌿 Explore Our Features");
        heading.setFont(Font.font("System", FontWeight.BOLD, 26));
        heading.setTextFill(Color.web(darkGreen));

        Label subtitle = new Label(
                "Everything you need for smarter and better farming"
        );
        subtitle.setFont(Font.font(15));
        subtitle.setTextFill(Color.web(green));

        GridPane featureGrid = new GridPane();
        featureGrid.setAlignment(Pos.CENTER);
        featureGrid.setHgap(15);
        featureGrid.setVgap(15);

        VBox feature1 = featureCard(
                "🌱",
                "Smart Crop Recommendations",
                "Discover suitable and profitable crops according to your land."
        );

        VBox feature2 = featureCard(
                "🌍",
                "Land & Soil Analysis",
                "Understand your land and soil to make better farming decisions."
        );

        VBox feature3 = featureCard(
                "🤖",
                "AI Farming Assistant",
                "Get smart farming guidance and helpful agricultural suggestions."
        );

        VBox feature4 = featureCard(
                "📈",
                "Crop Health Analyzer",
                "Monitor crop development and keep track of crop health."
        );

        // VBox feature5 = featureCard(
        //         "🛒",
        //         "",
        //         "Connect with buyers and explore agricultural products."
        // );

        feature1.setPrefSize(290, 130);
        feature2.setPrefSize(290, 130);
        feature3.setPrefSize(290, 130);
        feature4.setPrefSize(290, 130);
        // feature5.setPrefSize(290, 130);

        featureGrid.add(feature1, 0, 0);
        featureGrid.add(feature2, 1, 0);
        featureGrid.add(feature3, 0, 1);
        featureGrid.add(feature4, 1, 1);
        // featureGrid.add(feature5, 0, 2, 2, 1);

        Button close = greenButton("Close");
        close.setOnAction(e -> popup.close());

        content.getChildren().addAll(
                heading,
                subtitle,
                featureGrid,
                close
        );

        popup.setScene(new Scene(content, 680, 680));
        popup.setResizable(false);
        popup.show();
    }

    // CONTACT US POPUP

    private void showContactPopup() {

        Stage popup = new Stage();

        popup.initOwner(primaryStage);
        popup.initModality(Modality.WINDOW_MODAL);
        popup.setTitle("Contact Us");

        VBox content = new VBox(18);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        content.setStyle(
                "-fx-background-color: #F5FAF1;"
        );

        // Label heading = new Label("📞 Contact Our Team");
        // heading.setFont(Font.font("System", FontWeight.BOLD, 27));
        // heading.setTextFill(Color.web(darkGreen));

        // Label subtitle = new Label(
        //         "We are here to help you!"
        // );
        // subtitle.setFont(Font.font(16));
        // subtitle.setTextFill(Color.web(green));

        // VBox contactList = new VBox(12);
        // contactList.setAlignment(Pos.CENTER);
        // Label loading = new Label("Loading contact details...");
        // loading.setTextFill(Color.web(green));
        // contactList.getChildren().add(loading);
        // loadContactDetails(contactList);

        // Button close = greenButton("Close");
        // close.setOnAction(e -> popup.close());

        // content.getChildren().addAll(
        //         heading,
        //         subtitle,
        //         // contactList,
        //         close
        // );

        popup.setScene(new Scene(content, 480, 570));
        // ScreenUtil.setScreenSize(primaryStage);
        popup.setResizable(false);
        popup.show();
    }

    private void loadContactDetails(VBox contactList) {
        Thread loader = new Thread(() -> {
            List<ContactInfo> contacts = new ArrayList<>();
            String failureMessage = null;
            try {
                FirebaseConfig.getFirebaseConfig();
                var snapshot = FirebaseConfig.getFirestore()
                        .collection("publicContent")
                        .document("contact")
                        .get()
                        .get();
                Object rawMembers = findContactField(snapshot.getData(), "members");
                if (rawMembers instanceof List<?> members) {
                    for (Object rawMember : members) {
                        if (rawMember instanceof Map<?, ?> member) {
                            String name = contactValue(findContactField(
                                    member, "name", "full name", "member name"));
                            String email = contactValue(findContactField(
                                    member, "email", "email address"));
                            String mobile = contactValue(findContactField(
                                    member, "mobile", "mobile number", "mobile no",
                                    "phone", "phone number", "phone no", "contact number"));
                            if (!name.isBlank() || !email.isBlank() || !mobile.isBlank()) {
                                contacts.add(new ContactInfo(name, email, mobile));
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                failureMessage = "Contact details could not be loaded from Firebase.";
            }

            String finalFailureMessage = failureMessage;
            Platform.runLater(() -> {
                contactList.getChildren().clear();
                if (finalFailureMessage != null) {
                    Label message = new Label(finalFailureMessage);
                    message.setWrapText(true);
                    contactList.getChildren().add(message);
                } else if (contacts.isEmpty()) {
                    Label message = new Label("No contact details are configured yet.");
                    message.setTextFill(Color.web(green));
                    contactList.getChildren().add(message);
                } else {
                    for (ContactInfo contact : contacts) {
                        contactList.getChildren().add(contactCard(
                                contact.name(),
                                contact.email().isBlank() ? "" : "Email: " + contact.email(),
                                contact.mobile().isBlank() ? "" : "Mobile: " + contact.mobile()
                        ));
                    }
                }
            });
        }, "contact-details-loader");
        loader.setDaemon(true);
        loader.start();
    }

    private String contactValue(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private Object findContactField(Map<?, ?> fields, String... expectedNames) {
        if (fields == null) return null;
        for (Map.Entry<?, ?> field : fields.entrySet()) {
            if (field.getKey() != null) {
                String actualName = normalizeContactFieldName(field.getKey().toString());
                for (String expectedName : expectedNames) {
                    if (actualName.equals(normalizeContactFieldName(expectedName))) {
                        return field.getValue();
                    }
                }
            }
        }
        return null;
    }

    private String normalizeContactFieldName(String name) {
        return name.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
    }

    private record ContactInfo(String name, String email, String mobile) {}
    private VBox contactCard(String name, String email, String mobile) {

        VBox card = new VBox(7);
        card.setPadding(new Insets(12, 20, 12, 20));
        card.setMaxWidth(380);
        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #DCEBDD;"
                + "-fx-border-radius: 12;"
        );

        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        nameLabel.setTextFill(Color.web(darkGreen));

        // Label emailLabel = new Label(email);
        // emailLabel.setFont(Font.font(13));
        // emailLabel.setTextFill(Color.web("#52665A"));

        // Label mobileLabel = new Label(mobile);
        // mobileLabel.setFont(Font.font(13));
        // nameLabel.setFont(Font.font("System", FontWeight.BOLD, 17));
        // nameLabel.setTextFill(Color.web(darkGreen));

        Label emailLabel = new Label(email);
        emailLabel.setFont(Font.font(14));
        emailLabel.setTextFill(Color.web("#52665A"));

        Label mobileLabel = new Label(mobile);
        mobileLabel.setFont(Font.font(14));
        mobileLabel.setTextFill(Color.web("#52665A"));

        card.getChildren().addAll(
                nameLabel,
                emailLabel,
                mobileLabel
        );

        return card;
    }

    // HERO SECTION

    private HBox createHero() {

        HBox hero = new HBox(25);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(30, 40, 30, 40));
        hero.setStyle(
                "-fx-background-color: linear-gradient(to right, "
                + "#F5F8E9, #DCEFD2);"
        );

        VBox left = new VBox(14);
        left.setAlignment(Pos.CENTER_LEFT);
        left.setPrefWidth(560);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label welcome = new Label("🌱 Welcome to");
        welcome.setFont(Font.font("System", FontWeight.BOLD, 21));
        welcome.setTextFill(Color.web(darkGreen));

        Label title = new Label("KrushiNext");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 49));
        title.setTextFill(Color.web(green));

        Label subtitle = new Label(
                "Your Smart Partner in Modern Agriculture"
        );
        subtitle.setFont(Font.font("System", FontWeight.BOLD, 19));
        subtitle.setTextFill(Color.web(darkGreen));
        subtitle.setWrapText(true);

        Label description = new Label(
                "Discover the right crops for your land, connect with "
                + "agricultural experts, track crop growth, and find "
                + "buyers — all in one platform."
        );

        left.getChildren().addAll(
                welcome, title, subtitle, description
        );

        description.setFont(Font.font(16));
        description.setWrapText(true);
        description.setMaxWidth(500);

        Button explore = greenButton("Explore Crops  →");
        Button started = outlineButton("Get Started  →");

        explore.setOnAction(e -> showMessage(
                "Explore Crops",
                "Crop discovery will be available here."
        ));

        started.setOnAction(e -> showMessage(
                "Get Started",
                "Choose your role below to continue."
        ));

        HBox actions = new HBox(12, explore, started);
        actions.setAlignment(Pos.CENTER_LEFT);

        StackPane imagePanel = new StackPane();
        imagePanel.setMinSize(300, 260);
        imagePanel.setPrefSize(650, 340);
        imagePanel.setStyle(
                "-fx-background-color: #D6EACB;"
                + "-fx-background-radius: 15;"
        );
        HBox.setHgrow(imagePanel, Priority.ALWAYS);

        try {

            Image farmer = new Image(
                    getClass().getResourceAsStream("/assets/farmer - Copy.png")
            );

            ImageView farmerView = new ImageView(farmer);

            farmerView.setFitWidth(600);
            farmerView.setFitHeight(230);
            farmerView.setStyle("-fx-border-radius: 2px");
             farmerView.setPreserveRatio(false);
            farmerView.setSmooth(true);

            imagePanel.getChildren().add(farmerView);

        } catch (Exception ex) {

            Label placeholder = new Label("🌾 👨‍🌾 🌱");
            placeholder.setFont(Font.font(56));
            imagePanel.getChildren().add(placeholder);

        }

        hero.getChildren().addAll(left, imagePanel);

        return hero;
    }

    // ROLE CARDS

    private VBox createRoles() {

        VBox section = new VBox(12);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(25, 40, 25, 40));

        Label roleTitle = sectionTitle("🌿 Choose Your Role 🌿");
        roleTitle.setStyle(
                "-fx-text-fill:#2E7D32;"
                + "-fx-font-size:27px;"
                + "-fx-font-weight:bold;"
        );

        section.getChildren().add(roleTitle);

        Label subtitle = new Label(
                "Log in to access your personalized dashboard"
        );
        subtitle.setTextFill(Color.web("#667C6D"));

        HBox cards = new HBox(22);
        cards.setAlignment(Pos.CENTER);

        cards.getChildren().addAll(

                roleCard(
                        "admin.png",
                        "Admin",
                        "Manage users, crops and platform activities.",
                        "#E6F5E3"
                ),

                roleCard(
                        "farmer.png",
                        "Farmer",
                        "Discover suitable crops and get expert guidance.",
                        "#E2F3FC"
                ),

                roleCard(
                        "nursery.png",
                        "Nursery / Buyer",
                        "Supply plants and seeds, and connect with buyers.",
                        "#FFF0DE"
                ),

                roleCard(
                        "delivery",
                        "Delivery Partner",
                        "Accept delivery orders and transport nursery products to farmers.",
                        "#E8F5E2"
                )
        );

        section.getChildren().addAll(subtitle, cards);

        return section;
    }

    private VBox roleCard(
            String imageName,
            String title,
            String description,
            String color) {

        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18));
        card.setMinHeight(180);

        card.setStyle(
                "-fx-background-color: " + color + ";"
                + "-fx-background-radius: 14;"
                + "-fx-border-color: #D7E9D5;"
                + "-fx-border-radius: 14;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefWidth(260);
        card.setMinWidth(0);

        StackPane imageBox = new StackPane();
        imageBox.setPrefSize(100, 100);
        imageBox.setMinSize(100, 100);

        if (imageName.equals("delivery")) {

            Image truckImage = new Image(
                    getClass().getResourceAsStream("/assets/delivery.jpeg")
            );

            ImageView truckView = new ImageView(truckImage);
            truckView.setFitWidth(85);
            truckView.setFitHeight(85);
            truckView.setPreserveRatio(true);

            imageBox.getChildren().add(truckView);

        } else {

            Image image = new Image(
                    getClass().getResourceAsStream("/assets/" + imageName)
            );

            ImageView roleImage = new ImageView(image);

            roleImage.setFitWidth(100);
            roleImage.setFitHeight(100);
            roleImage.setPreserveRatio(true);

            imageBox.getChildren().add(roleImage);
        }

        Label heading = new Label(title);
        heading.setFont(Font.font("System", FontWeight.BOLD, 21));
        heading.setStyle(
                "-fx-text-fill: #2E7D32;"
                + "-fx-font-weight: bold;"
        );

        Label detail = new Label(description);
        detail.setWrapText(true);
        detail.setMaxWidth(270);
        detail.setAlignment(Pos.CENTER);
        detail.setStyle("-fx-text-fill: #388E3C;");

        Button login = greenButton("Login  →");
        login.setMaxWidth(160);

        login.setOnAction(e -> {
                if (title.equals("Farmer")) {

                new FarmerAccessPage().show(primaryStage);

                } else if (title.equals("Delivery Partner")) {

                new DeliveryPartnerAccessPage().show(primaryStage);

                } else if (title.equals("Nursery / Buyer")) {

                new NurseryLoginPage().show(primaryStage);

                } else if (title.equals("Admin")) {

                new com.view.AdminAccessPage().show(primaryStage);

                }
            
            
        });

        card.getChildren().addAll(
                imageBox,
                heading,
                detail,
                login
        );

        return card;
    }

    // FEATURES CARD

    private VBox featureCard(
            String icon,
            String title,
            String description) {

        VBox card = new VBox(9);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18));
        card.setMinHeight(125);

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #E3EDE0;"
                + "-fx-border-radius: 12;"
        );

        Label symbol = new Label(icon);
        symbol.setFont(Font.font(27));

        Label heading = new Label(title);
        heading.setFont(Font.font("System", FontWeight.BOLD, 14));
        heading.setTextFill(Color.web(darkGreen));
        heading.setWrapText(true);

        Label detail = new Label(description);
        detail.setWrapText(true);
        detail.setMaxWidth(250);
        detail.setFont(Font.font(12));
        detail.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                symbol,
                heading,
                detail
        );

        return card;
    }

    // WORKFLOW

    private VBox createWorkflow() {

        VBox section = new VBox(16);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(15, 40, 30, 40));

        section.getChildren().add(
                sectionTitle("How KrushiNext Works")
        );

        HBox steps = new HBox(18);
        steps.setAlignment(Pos.CENTER);
        steps.setPadding(new Insets(22));

        steps.setStyle(
                "-fx-background-color: #E8F5E2;"
                + "-fx-background-radius: 14;"
        );

        steps.getChildren().addAll(

                workflowStep(
                        "1", "🌱",
                        "Enter Land &", "Soil Details"
                ),

                workflowStep(
                        "2", "🌿",
                        "Discover", "Suitable Crops"
                ),

                workflowStep(
                        "3", "👨‍🌾",
                        "Get Expert Guidance", "& Monitor Growth"
                ),

                workflowStep(
                        "4", "🚜",
                        "Sell Crops", "to Buyers"
                )
        );

        section.getChildren().add(steps);

        return section;
    }

    private VBox workflowStep(
            String number,
            String icon,
            String line1,
            String line2) {

        VBox step = new VBox(8);
        step.setAlignment(Pos.CENTER);
        step.setPadding(new Insets(8));

        HBox.setHgrow(step, Priority.ALWAYS);

        Label num = new Label(number);

        num.setStyle(
                "-fx-background-color: " + green + ";"
                + "-fx-text-fill: white;"
                + "-fx-background-radius: 50%;"
                + "-fx-padding: 6 11;"
                + "-fx-font-weight: bold;"
        );

        Label symbol = new Label(icon);
        symbol.setFont(Font.font(27));

        Label first = new Label(line1);
        first.setFont(Font.font("System", FontWeight.BOLD, 14));
        first.setWrapText(true);

        Label second = new Label(line2);
        second.setWrapText(true);

        step.getChildren().addAll(
                num,
                symbol,
                first,
                second
        );

        return step;
    }

    // FOOTER

    private HBox createFooter() {

        HBox footer = new HBox(25);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(5, 25, 5, 25));

        footer.setStyle(
                "-fx-background-color: " + darkGreen + ";"
        );

        VBox branding = new VBox(4);

        Label name = new Label("🌿 KrushiNext");
        name.setFont(Font.font("System", FontWeight.BOLD, 23));
        name.setTextFill(Color.WHITE);

        Label tagline = new Label("Smart Farming, Better Future.");
        tagline.setTextFill(Color.web("#D5E9D8"));

        branding.getChildren().addAll(name, tagline);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label team = new Label("Developed by Team AgroPlus");
        team.setTextFill(Color.WHITE);

        footer.getChildren().addAll(
                branding,
                spacer,
                team
        );

        return footer;
    }

    // REUSABLE COMPONENTS

    private Label sectionTitle(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 24));
        label.setTextFill(Color.web(darkGreen));

        return label;
    }

    private Button greenButton(String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: " + green + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 11 20;"
                + "-fx-background-radius: 24;"
                + "-fx-cursor: hand;"
        );

        return button;
    }

    private Button outlineButton(String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: white;"
                + "-fx-text-fill: " + green + ";"
                + "-fx-border-color: " + green + ";"
                + "-fx-border-radius: 24;"
                + "-fx-background-radius: 24;"
                + "-fx-padding: 11 20;"
                + "-fx-cursor: hand;"
        );

        return button;
    }

    // GENERAL MESSAGE POPUP

    private void showMessage(String title, String message) {

        Stage popup = new Stage();

        popup.initOwner(primaryStage);
        popup.initModality(Modality.WINDOW_MODAL);
        popup.setTitle(title);

        VBox content = new VBox(18);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30));

        content.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 15;"
        );

        Label heading = new Label(title);
        heading.setFont(Font.font("System", FontWeight.BOLD, 25));
        heading.setTextFill(Color.web(darkGreen));

        Label description = new Label(message);
        description.setFont(Font.font(15));
        description.setWrapText(true);
        description.setMaxWidth(380);
        description.setAlignment(Pos.CENTER);
        description.setTextFill(Color.web(green));

        Button close = greenButton("Close");
        close.setOnAction(e -> popup.close());

        content.getChildren().addAll(
                heading,
                description,
                close
        );

        popup.setScene(new Scene(content, 450, 250));
        popup.setResizable(false);
        popup.show();
    }
}
