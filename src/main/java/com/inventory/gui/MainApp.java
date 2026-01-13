package com.inventory.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.FadeTransition;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.chart.*;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import com.inventory.database.MongoDBConnection;
import com.inventory.database.UserRepository;
import com.inventory.database.VendorRepository;
import com.inventory.model.*;
import com.inventory.service.*;
import com.inventory.thread.*;
import com.inventory.util.SampleDataInitializer;
import com.inventory.util.DataMigrationUtility;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Main JavaFX Application
 * Demonstrates GUI with modern, eye-catching design
 */
public class MainApp extends Application {

    private InventoryManager inventoryManager;
    private BillingService billingService;
    private StockMonitor stockMonitor;
    private UserRepository userRepository;
    private ReportService reportService;
    private VendorRepository vendorRepository;
    private ComboBox<Vendor> vendorSelector;

    // Threads
    private StockUpdateThread stockUpdateThread;
    private LowStockMonitorThread lowStockMonitorThread;

    // UI Components
    private TableView<Product> productTable;
    private Label totalProductsLabel;
    private Label totalValueLabel;
    private Label lowStockCountLabel;
    private TextArea outputArea;
    private TextArea inventoryReportArea;
    private Label totalVendorsLabel; // Label for vendor count
    private TableView<Vendor> vendorTable;
    private PieChart categoryChart;
    private BarChart<String, Number> stockChart;

    // Current bill
    private Bill currentBill;
    private TableView<BillItem> billItemsTable;
    private Label billTotalLabel;

    @Override
    public void start(Stage primaryStage) {
        // Initialize services
        initializeServices();

        // Show Login View first
        showLoginView(primaryStage);
    }

    private void initializeServices() {
        try {
            // Test database connection
            if (!MongoDBConnection.getInstance().testConnection()) {
                showError("Database Connection Failed",
                        "Could not connect to MongoDB Atlas. Please check your configuration.");
            }

            inventoryManager = new InventoryManager();
            billingService = new BillingService(inventoryManager);
            stockMonitor = new StockMonitor(inventoryManager);
            userRepository = new UserRepository();
            reportService = new ReportService();
            vendorRepository = new VendorRepository(MongoDBConnection.getInstance().getDatabase()); // Initialize
                                                                                                    // VendorRepository
            currentBill = billingService.createBill();

            // Run data migration
            DataMigrationUtility.migrateProducts();

            // Initialize sample data if database is empty
            SampleDataInitializer.initializeSampleData(inventoryManager);

            log("Services initialized successfully");
        } catch (Exception e) {
            showError("Initialization Error", "Failed to initialize services: " + e.getMessage());
        }
    }

    private void startBackgroundThreads() {
        // Stock update thread - runs every 30 seconds
        stockUpdateThread = new StockUpdateThread(inventoryManager, 30000);
        stockUpdateThread.start();

        // Low stock monitor thread - runs every 60 seconds
        lowStockMonitorThread = new LowStockMonitorThread(stockMonitor, 60000);
        lowStockMonitorThread.start();

        log("Background threads started");
    }

    private void stopBackgroundThreads() {
        if (stockUpdateThread != null) {
            stockUpdateThread.stopThread();
        }
        if (lowStockMonitorThread != null) {
            lowStockMonitorThread.stopMonitoring();
        }
        log("Background threads stopped");
    }

    private BorderPane createMainLayout() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #1a1a2e, #16213e);");

        // Top: Header
        root.setTop(createHeader());

        // Center: Tab Pane with main content
        root.setCenter(createTabPane());

        return root;
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #0f3460, #16213e);" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");

        Label title = new Label("Inventory & Billing Management System");
        title.setGraphic(new FontIcon(FontAwesomeSolid.STORE));
        title.setGraphicTextGap(15);
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; " +
                "-fx-text-fill: linear-gradient(to right, #00d4ff, #00ff88);" +
                "-fx-effect: dropshadow(gaussian, rgba(0,212,255,0.5), 5, 0, 0, 0);");

        Label subtitle = new Label("Mini POS System - Real-time Inventory Management");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #a0a0a0;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private TabPane createTabPane() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: transparent;");

        // Dashboard Tab
        Tab dashboardTab = new Tab("Dashboard", createDashboardView());
        dashboardTab.setGraphic(new FontIcon(FontAwesomeSolid.CHART_LINE));
        dashboardTab.setStyle("-fx-font-size: 14px;");

        // Product Management Tab
        Tab productsTab = new Tab("Products", createProductManagementView());
        productsTab.setGraphic(new FontIcon(FontAwesomeSolid.BOXES));
        productsTab.setStyle("-fx-font-size: 14px;");

        // Billing Tab
        Tab billingTab = new Tab("Billing", createBillingView());
        billingTab.setGraphic(new FontIcon(FontAwesomeSolid.CREDIT_CARD));
        billingTab.setStyle("-fx-font-size: 14px;");

        // Inventory Tab
        Tab inventoryTab = new Tab("Inventory", createInventoryView());
        inventoryTab.setGraphic(new FontIcon(FontAwesomeSolid.CLIPBOARD_LIST));
        inventoryTab.setStyle("-fx-font-size: 14px;");

        // Vendors Tab
        Tab vendorsTab = new Tab("Vendors", createVendorView());
        vendorsTab.setGraphic(new FontIcon(FontAwesomeSolid.USERS));
        vendorsTab.setStyle("-fx-font-size: 14px;");

        tabPane.getTabs().addAll(dashboardTab, productsTab, billingTab, inventoryTab, vendorsTab);

        return tabPane;
    }

    // Add this method to replace your createDashboardView() method in MainApp.java

    /**
     * COMPLETE FIXED IMPLEMENTATION FOR BAR CHART
     * Copy these methods to your MainApp.java
     */

    // 1. UPDATE YOUR createDashboardView() method - Bar Chart initialization
    private ScrollPane createDashboardView() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(20));
        dashboard.setStyle("-fx-background-color: transparent;");

        // Statistics Cards (keep your existing code)
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);

        totalProductsLabel = new Label("0");
        VBox totalProductsCard = createStatCard("Total Products", totalProductsLabel, "#00d4ff",
                FontAwesomeSolid.BOXES);
        HBox.setHgrow(totalProductsCard, Priority.ALWAYS);

        totalValueLabel = new Label("$0.00");
        VBox totalValueCard = createStatCard("Total Value", totalValueLabel, "#00ff88", FontAwesomeSolid.DOLLAR_SIGN);
        HBox.setHgrow(totalValueCard, Priority.ALWAYS);

        lowStockCountLabel = new Label("0");
        VBox lowStockCard = createStatCard("Low Stock Items", lowStockCountLabel, "#ff6b6b",
                FontAwesomeSolid.EXCLAMATION_TRIANGLE);
        HBox.setHgrow(lowStockCard, Priority.ALWAYS);

        totalVendorsLabel = new Label("0");
        VBox totalVendorsCard = createStatCard("Total Vendors", totalVendorsLabel, "#ffa500", FontAwesomeSolid.USERS);
        HBox.setHgrow(totalVendorsCard, Priority.ALWAYS);

        statsBox.getChildren().addAll(totalProductsCard, totalValueCard, lowStockCard, totalVendorsCard);
        dashboard.getChildren().add(statsBox);

        // Charts Section
        HBox chartsBox = new HBox(20);
        chartsBox.setAlignment(Pos.CENTER);
        chartsBox.setPadding(new Insets(10, 0, 10, 0));

        // Pie Chart
        categoryChart = new PieChart();
        categoryChart.setTitle("Inventory by Category");
        categoryChart.setLabelsVisible(true);
        categoryChart.setLegendSide(Side.RIGHT);
        categoryChart.setPrefHeight(400);
        categoryChart.setPrefWidth(500);
        categoryChart.setStartAngle(90);
        VBox pieContainer = createChartContainer(categoryChart);
        HBox.setHgrow(pieContainer, Priority.ALWAYS);

        // Bar Chart - FIXED INITIALIZATION
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Product");
        yAxis.setLabel("Stock Quantity");

        stockChart = new BarChart<>(xAxis, yAxis);
        stockChart.setTitle("Top Products Stock Levels");
        stockChart.setLegendVisible(false);
        stockChart.setPrefHeight(400);
        stockChart.setPrefWidth(500);
        stockChart.setAnimated(true);
        stockChart.setBarGap(3); // Gap between bars
        stockChart.setCategoryGap(10); // Gap between categories
        xAxis.setTickLabelRotation(-45);

        // IMPORTANT: Set the chart style BEFORE adding data
        stockChart.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-padding: 15;");

        VBox barContainer = createChartContainer(stockChart);
        HBox.setHgrow(barContainer, Priority.ALWAYS);

        chartsBox.getChildren().addAll(pieContainer, barContainer);
        dashboard.getChildren().add(chartsBox);

        // System Log Section (keep your existing code)
        VBox logBox = new VBox(10);
        logBox.setPadding(new Insets(20, 0, 20, 0));
        logBox.setStyle("-fx-background-color: rgba(15, 23, 42, 0.6); " +
                "-fx-background-radius: 15; " +
                "-fx-border-color: rgba(30, 41, 59, 0.8); " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 15; " +
                "-fx-padding: 20;");

        Label outputLabel = new Label("System Log");
        FontIcon logIcon = new FontIcon(FontAwesomeSolid.TERMINAL);
        logIcon.setIconColor(javafx.scene.paint.Color.web("#10b981"));
        logIcon.setIconSize(20);
        outputLabel.setGraphic(logIcon);
        outputLabel.setGraphicTextGap(10);
        outputLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #10b981;");

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefHeight(250);
        outputArea.setMaxHeight(250);
        outputArea.setStyle("-fx-control-inner-background: #0f172a; " +
                "-fx-text-fill: #10b981; " +
                "-fx-font-family: 'Consolas', 'Monaco', 'Courier New', monospace; " +
                "-fx-font-size: 13px; " +
                "-fx-background-radius: 8; " +
                "-fx-border-radius: 8; " +
                "-fx-border-color: #1e293b; " +
                "-fx-border-width: 1;");

        ScrollPane logScrollPane = new ScrollPane(outputArea);
        logScrollPane.setFitToWidth(true);
        logScrollPane.setFitToHeight(true);
        logScrollPane.setPrefHeight(250);
        logScrollPane.setMaxHeight(250);
        logScrollPane.setStyle("-fx-background: transparent; " +
                "-fx-background-color: transparent; " +
                "-fx-border-width: 0;");

        logBox.getChildren().addAll(outputLabel, logScrollPane);
        dashboard.getChildren().add(logBox);

        // Wrap in ScrollPane
        ScrollPane scrollPane = new ScrollPane(dashboard);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        updateDashboard();

        return scrollPane;
    }

    // 2. SIMPLIFIED createChartContainer() method
    private VBox createChartContainer(Chart chart) {
        VBox container = new VBox(10);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(20));
        container.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, rgba(30, 41, 59, 0.8), rgba(15, 23, 42, 0.95));"
                        +
                        "-fx-background-radius: 20; " +
                        "-fx-border-color: rgba(99, 102, 241, 0.4); " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 20; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.6), 25, 0, 0, 12);");

        container.getChildren().add(chart);
        VBox.setVgrow(chart, Priority.ALWAYS);

        return container;
    }

    // 3. FIXED updateCharts() method
    private void updateCharts() {
        if (categoryChart == null || stockChart == null)
            return;

        List<Product> products = inventoryManager.getAllProducts();

        if (products == null || products.isEmpty()) {
            System.out.println("No products to display in charts");
            return;
        }

        // ==================== PIE CHART ====================
        Map<Category, Integer> categoryCounts = new HashMap<>();
        for (Product p : products) {
            categoryCounts.merge(p.getCategory(), 1, Integer::sum);
        }

        categoryChart.getData().clear();
        String[] pieColors = { "#6366f1", "#10b981", "#f59e0b", "#ef4444", "#8b5cf6" };
        int colorIndex = 0;

        for (Map.Entry<Category, Integer> entry : categoryCounts.entrySet()) {
            PieChart.Data slice = new PieChart.Data(entry.getKey().toString(), entry.getValue());
            categoryChart.getData().add(slice);
            final int index = colorIndex;

            slice.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle(
                            "-fx-pie-color: " + pieColors[index % pieColors.length] + ";" +
                                    "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                                    "-fx-border-width: 2;");
                }
            });
            colorIndex++;
        }

        // ==================== BAR CHART - THE FIX ====================
        stockChart.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Stock");

        // Get top 10 products
        List<Product> topProducts = products.stream()
                .sorted((p1, p2) -> Integer.compare(p2.getStock(), p1.getStock()))
                .limit(10)
                .collect(java.util.stream.Collectors.toList());

        System.out.println("Adding " + topProducts.size() + " products to bar chart");

        for (Product p : topProducts) {
            XYChart.Data<String, Number> dataPoint = new XYChart.Data<>(p.getName(), p.getStock());
            series.getData().add(dataPoint);
            System.out.println("Added: " + p.getName() + " - Stock: " + p.getStock());

            // Style bars immediately when node is available
            dataPoint.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    styleBarNode(newNode);
                }
            });
        }

        stockChart.getData().add(series);

        // Force layout
        stockChart.layout();

        System.out.println("Charts updated successfully");
    }

    // 4. ADD THIS NEW METHOD for bar styling
    private void styleBarNode(javafx.scene.Node node) {
        String barStyle = "-fx-background-color: linear-gradient(to top, " +
                "#4338ca 0%, " +
                "#6366f1 30%, " +
                "#818cf8 60%, " +
                "#a5b4fc 100%);" +
                "-fx-background-radius: 5 5 0 0;" +
                "-fx-background-insets: 0;" +
                "-fx-padding: 2;";

        node.setStyle(barStyle);

        // Hover effect
        node.setOnMouseEntered(e -> {
            node.setStyle(barStyle +
                    "-fx-effect: dropshadow(gaussian, #6366f1, 20, 0.8, 0, 0);" +
                    "-fx-cursor: hand;");
            node.setScaleX(1.05);
            node.setScaleY(1.05);
        });

        node.setOnMouseExited(e -> {
            node.setStyle(barStyle);
            node.setScaleX(1.0);
            node.setScaleY(1.0);
        });
    }

    private VBox createStatCard(String title, Label valueLabel, String color, FontAwesomeSolid iconCode) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: rgba(255,255,255,0.05); " +
                "-fx-background-radius: 15; " +
                "-fx-border-color: " + color + "; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 15; " +
                "-fx-effect: dropshadow(gaussian, " + color + "40, 10, 0, 0, 0);");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(200);

        FontIcon icon = new FontIcon(iconCode);
        icon.setIconSize(24);
        icon.setIconColor(javafx.scene.paint.Color.web(color));

        Label titleLabel = new Label(title);
        titleLabel.setGraphic(icon);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #a0a0a0;");

        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(titleLabel, valueLabel);

        return card;
    }

    private ScrollPane createProductManagementView() {
        VBox productView = new VBox(15);
        productView.setPadding(new Insets(20));
        productView.setStyle("-fx-background-color: transparent;");

        // Add Product Button
        Button addButton = createStyledButton("Add Product", "#6366f1");
        addButton.setGraphic(new FontIcon(FontAwesomeSolid.PLUS));
        addButton.setOnAction(e -> showAddProductDialog());

        // Refresh Button
        Button refreshButton = createStyledButton("Refresh", "#10b981");
        refreshButton.setGraphic(new FontIcon(FontAwesomeSolid.SYNC));
        refreshButton.setOnAction(e -> refreshProductTable());

        HBox buttonBox = new HBox(10, addButton, refreshButton);

        // Product Table
        productTable = createProductTable();
        VBox.setVgrow(productTable, Priority.ALWAYS);

        productView.getChildren().addAll(buttonBox, productTable);

        ScrollPane scrollPane = new ScrollPane(productView);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        return scrollPane;
    }

    private TableView<Product> createProductTable() {
        TableView<Product> table = new TableView<>();
        table.setStyle("-fx-background-color: rgba(255,255,255,0.05); " +
                "-fx-table-cell-border-color: transparent;");

        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getProductId()));
        idCol.setPrefWidth(100);

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(200);

        TableColumn<Product, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCategory().toString()));
        categoryCol.setPrefWidth(120);

        TableColumn<Product, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                String.format("$%.2f", data.getValue().getPrice())));
        priceCol.setPrefWidth(100);

        TableColumn<Product, String> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getStock())));
        stockCol.setPrefWidth(80);

        TableColumn<Product, String> vendorCol = new TableColumn<>("Vendor");
        vendorCol.setCellValueFactory(data -> {
            String vid = data.getValue().getVendorId();
            Vendor v = vendorRepository.getVendorById(vid);
            return new javafx.beans.property.SimpleStringProperty(v != null ? v.getName() : "None (" + vid + ")");
        });
        vendorCol.setPrefWidth(150);

        TableColumn<Product, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(column -> new TableCell<Product, Void>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox pane = new HBox(5, editBtn, deleteBtn);

            {
                editBtn.getStyleClass().add("edit-button");
                deleteBtn.getStyleClass().add("delete-button");
                editBtn.setOnAction(event -> showEditProductDialog(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(event -> {
                    Product p = getTableView().getItems().get(getIndex());
                    deleteProduct(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        table.getColumns().addAll(idCol, nameCol, categoryCol, priceCol, stockCol, vendorCol, actionCol);

        // Assign to productTable BEFORE calling refreshProductTable
        productTable = table;
        refreshProductTable();

        return table;
    }

    private VBox createBillingView() {
        VBox billingView = new VBox(15);
        billingView.setPadding(new Insets(20));

        // Bill Items Table
        billItemsTable = new TableView<>();
        billItemsTable.setPrefHeight(300);

        TableColumn<BillItem, String> productCol = new TableColumn<>("Product");
        productCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getProduct().getName()));
        productCol.setPrefWidth(250);

        TableColumn<BillItem, String> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getQuantity())));
        qtyCol.setPrefWidth(100);

        TableColumn<BillItem, String> subtotalCol = new TableColumn<>("Subtotal");
        subtotalCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                String.format("$%.2f", data.getValue().getSubtotal())));
        subtotalCol.setPrefWidth(120);

        billItemsTable.getColumns().addAll(productCol, qtyCol, subtotalCol);

        // Add Item Section
        HBox addItemBox = new HBox(15);
        addItemBox.setAlignment(Pos.CENTER_LEFT);
        addItemBox.setPadding(new Insets(10, 0, 10, 0));

        ComboBox<Product> productSelector = new ComboBox<>();
        productSelector.setPromptText("Select Product...");
        productSelector.setPrefWidth(300);
        productSelector.getItems().addAll(inventoryManager.getAllProducts());

        // Custom cell factory to show product name and stock
        productSelector.setCellFactory(lv -> new ListCell<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getProductId() + ") - Stock: " + item.getStock());
                }
            }
        });
        productSelector.setButtonCell(productSelector.getCellFactory().call(null));

        TextField quantityField = new TextField();
        quantityField.setPromptText("Qty");
        quantityField.setPrefWidth(80);

        Button addItemButton = createStyledButton("Add to Cart", "#6366f1");
        addItemButton.setGraphic(new FontIcon(FontAwesomeSolid.CART_PLUS));
        addItemButton.setOnAction(e -> {
            Product selected = productSelector.getValue();
            if (selected != null) {
                addItemToBill(selected.getProductId(), quantityField.getText());
                quantityField.clear();
            } else {
                showError("No Selection", "Please select a product from the list.");
            }
        });

        addItemBox.getChildren().addAll(new Label("Select Product:"), productSelector,
                new Label("Quantity:"), quantityField, addItemButton);

        // Total and Process
        billTotalLabel = new Label("Total: $0.00");
        billTotalLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #00ff88; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,255,136,0.3), 10, 0, 0, 0);");

        Button processBillButton = createStyledButton("Process Bill", "#10b981");
        processBillButton.setGraphic(new FontIcon(FontAwesomeSolid.CREDIT_CARD));
        processBillButton.setOnAction(e -> processBill());

        Button newBillButton = createStyledButton("New Bill", "#ef4444");
        newBillButton.setGraphic(new FontIcon(FontAwesomeSolid.PLUS_SQUARE));
        newBillButton.setOnAction(e -> createNewBill());

        HBox actionBox = new HBox(10, billTotalLabel, processBillButton, newBillButton);
        actionBox.setAlignment(Pos.CENTER_LEFT);

        billingView.getChildren().addAll(
                new Label("Current Bill Items:"),
                billItemsTable,
                addItemBox,
                actionBox);

        return billingView;
    }

    private VBox createInventoryView() {
        VBox inventoryView = new VBox(15);
        inventoryView.setPadding(new Insets(20));

        Label title = new Label("Stock Status Report");
        title.setGraphic(new FontIcon(FontAwesomeSolid.CHART_BAR));
        title.setGraphicTextGap(10);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        inventoryReportArea = new TextArea();
        inventoryReportArea.setEditable(false);
        inventoryReportArea.setPrefHeight(600);
        inventoryReportArea.setStyle("-fx-control-inner-background: #1a1a2e; " +
                "-fx-text-fill: #00ff88; " +
                "-fx-font-family: 'Courier New';");

        Button generateLowStockButton = createStyledButton("Generate Low Stock Report", "#00d4ff");
        generateLowStockButton.setOnAction(e -> generateLowStockReport());

        Button generateDetailedReportButton = createStyledButton("Generate & Download Report", "#00d4ff");
        generateDetailedReportButton.setOnAction(e -> generateDetailedReport());

        HBox buttonBox = new HBox(10, generateLowStockButton, generateDetailedReportButton);

        inventoryView.getChildren().addAll(title, buttonBox, inventoryReportArea);

        return inventoryView;
    }

    private void generateDetailedReport() {
        List<Product> products = inventoryManager.getAllProducts();

        // Prepare vendor map
        Map<String, String> vendorMap = new HashMap<>();
        for (Vendor v : vendorRepository.getAllVendors()) {
            vendorMap.put(v.getVendorId(), v.getName());
        }

        inventoryReportArea.setText(reportService.generateTextReport(products, vendorMap));

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Detailed Inventory Report");
        fileChooser.setInitialFileName("Inventory_Report_Detailed_" + LocalDate.now() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        File file = fileChooser.showSaveDialog(inventoryReportArea.getScene().getWindow());

        if (file != null) {
            try {
                reportService.generatePdfReport(products, vendorMap, file);
                log("Detailed report saved to: " + file.getAbsolutePath());

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Report Generated");
                alert.setHeaderText("Success!");
                alert.setContentText("Your detailed inventory report (with vendor info) has been saved.");
                alert.showAndWait();
            } catch (IOException e) {
                showError("Export Error", "Failed to generate PDF: " + e.getMessage());
            }
        }
    }

    private void generateLowStockReport() {
        List<Product> lowStock = inventoryManager.getLowStockProducts(10);
        StringBuilder report = new StringBuilder();
        report.append("---------- STOCK ALERT REPORT ----------\n\n");

        if (lowStock.isEmpty()) {
            report.append("All stock levels are healthy.");
        } else {
            for (Product p : lowStock) {
                report.append("- ").append(p.getName())
                        .append(" (Stock: ").append(p.getStock()).append(")\n");
            }
        }

        inventoryReportArea.setText(report.toString());
    }

    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + color + "; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 10 20; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;");

        button.setOnMouseEntered(e -> button
                .setStyle(button.getStyle() + "-fx-effect: dropshadow(gaussian, " + color + ", 10, 0, 0, 0);"));
        button.setOnMouseExited(e -> button.setStyle(
                button.getStyle().replace("-fx-effect: dropshadow(gaussian, " + color + ", 10, 0, 0, 0);", "")));

        return button;
    }

    private void showAddProductDialog() {
        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Add New Product");
        dialog.setHeaderText("Enter product details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField priceField = new TextField();
        TextField stockField = new TextField();
        ComboBox<Category> categoryComboBox = new ComboBox<>(); // Renamed from categoryBox
        categoryComboBox.getItems().addAll(Category.values());
        categoryComboBox.setValue(Category.GROCERY);

        vendorSelector = new ComboBox<>(); // Initialized vendorSelector
        vendorSelector.setPromptText("Select Vendor");
        vendorSelector.getItems().addAll(vendorRepository.getAllVendors());
        vendorSelector.setCellFactory(lv -> new ListCell<Vendor>() {
            @Override
            protected void updateItem(Vendor item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getVendorId() + ")");
            }
        });
        vendorSelector.setButtonCell(vendorSelector.getCellFactory().call(null));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Price ($):"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Stock Quantity:"), 0, 2);
        grid.add(stockField, 1, 2);
        grid.add(new Label("Category:"), 0, 3);
        grid.add(categoryComboBox, 1, 3);
        grid.add(new Label("Vendor:"), 0, 4);
        grid.add(vendorSelector, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String name = nameField.getText();
                    double price = Double.parseDouble(priceField.getText());
                    int stock = Integer.parseInt(stockField.getText());
                    Category category = categoryComboBox.getValue();

                    Vendor selectedVendor = vendorSelector.getValue();
                    String vendorId = selectedVendor != null ? selectedVendor.getVendorId() : "None";

                    // Generate ID automatically
                    String id = inventoryManager.generateNextProductId(category);

                    Product product;
                    switch (category) {
                        case GROCERY:
                            product = new GroceryProduct(id, name, price, stock, "Premium " + name,
                                    vendorId, LocalDate.now().plusDays(30), 1.0, "Manufacturer");
                            break;
                        case CLOTHING:
                            product = new ClothProduct(id, name, price, stock, "Quality " + name,
                                    vendorId, "M", "Blue", "Cotton", "Brand");
                            break;
                        case ELECTRONICS:
                            product = new ElectronicsProduct(id, name, price, stock, "Latest " + name,
                                    vendorId, 12, "Brand", "Model", 100.0);
                            break;
                        default:
                            return null;
                    }

                    inventoryManager.addProduct(product);
                    log("Product added: " + name + " (ID: " + id + ", Vendor: " + vendorId + ")");
                    refreshProductTable();
                    updateDashboard();

                } catch (Exception e) {
                    showError("Error", "Failed to add product: " + e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showEditProductDialog(Product product) {
        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Edit Product");
        dialog.setHeaderText("Update details for " + product.getName());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(product.getName());
        TextField priceField = new TextField(String.valueOf(product.getPrice()));
        TextField stockField = new TextField(String.valueOf(product.getStock()));

        ComboBox<Vendor> vSelector = new ComboBox<>();
        vSelector.getItems().addAll(vendorRepository.getAllVendors());
        Vendor currentVendor = vendorRepository.getVendorById(product.getVendorId());
        if (currentVendor != null)
            vSelector.setValue(currentVendor);

        vSelector.setCellFactory(lv -> new ListCell<Vendor>() {
            @Override
            protected void updateItem(Vendor item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        vSelector.setButtonCell(vSelector.getCellFactory().call(null));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Price:"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Stock:"), 0, 2);
        grid.add(stockField, 1, 2);
        grid.add(new Label("Vendor:"), 0, 3);
        grid.add(vSelector, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(db -> {
            if (db == saveButtonType) {
                try {
                    product.setName(nameField.getText());
                    product.setPrice(Double.parseDouble(priceField.getText()));
                    product.setStock(Integer.parseInt(stockField.getText()));
                    Vendor v = vSelector.getValue();
                    product.setVendorId(v != null ? v.getVendorId() : "None");

                    inventoryManager.updateProduct(product);
                    log("Product updated: " + product.getName());
                    refreshProductTable();
                    updateDashboard();
                } catch (Exception e) {
                    showError("Error", "Failed to update: " + e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteProduct(Product product) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Product");
        confirm.setHeaderText("Delete " + product.getName() + "?");
        confirm.setContentText("This action cannot be undone.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    inventoryManager.deleteProduct(product.getProductId());
                    log("Product deleted: " + product.getName());
                    refreshProductTable();
                    updateDashboard();
                } catch (Exception e) {
                    showError("Error", "Failed to delete: " + e.getMessage());
                }
            }
        });
    }

    private void addItemToBill(String productId, String quantityStr) {
        try {
            int quantity = Integer.parseInt(quantityStr);
            billingService.addItemToBill(currentBill, productId, quantity);
            refreshBillTable();
            log("Added item to bill: " + productId + " x" + quantity);
        } catch (Exception e) {
            showError("Error", "Failed to add item: " + e.getMessage());
        }
    }

    private void processBill() {
        if (currentBill.isEmpty()) {
            showError("Empty Bill", "Please add items to the bill first.");
            return;
        }

        try {
            // Wait for processing to complete in a thread (demonstrating multithreading)
            BillProcessingThread billThread = new BillProcessingThread(currentBill);
            Thread thread = billThread.startProcessing();
            thread.join();

            // Open FileChooser before finalizing so the user can choose where to save the
            // receipt
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Customer Receipt");
            fileChooser.setInitialFileName("Receipt_" + currentBill.getBillId() + ".pdf");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

            File file = fileChooser.showSaveDialog(billTotalLabel.getScene().getWindow());

            if (file != null) {
                // Actually process the bill (updates inventory)
                billingService.processBill(currentBill);

                // Generate the professional PDF receipt
                reportService.generateReceiptPdf(currentBill, file);

                log("Bill processed and receipt saved to: " + file.getAbsolutePath());

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText("Bill Processed Successfully");
                alert.setContentText(
                        "The transaction is complete and the PDF receipt has been Generated and Saved successfully.");
                alert.showAndWait();

                // Reset for next customer
                createNewBill();
                refreshProductTable();
                updateDashboard();
            } else {
                log("Bill processing cancelled by user (no save location chosen).");
            }

        } catch (Exception e) {
            showError("Error", "Failed to process bill: " + e.getMessage());
        }
    }

    private void createNewBill() {
        currentBill = billingService.createBill();
        refreshBillTable();
        log("New bill created: " + currentBill.getBillId());
    }

    private void refreshProductTable() {
        List<Product> products = inventoryManager.getAllProducts();
        productTable.getItems().clear();
        productTable.getItems().addAll(products);
    }

    private void refreshBillTable() {
        billItemsTable.getItems().clear();
        billItemsTable.getItems().addAll(currentBill.getItems());
        billTotalLabel.setText(String.format("Total: $%.2f", currentBill.getTotalAmount()));
    }

    private void updateDashboard() {
        totalProductsLabel.setText(String.valueOf(inventoryManager.getProductCount()));
        totalValueLabel.setText(String.format("$%.2f", inventoryManager.getTotalInventoryValue()));
        lowStockCountLabel.setText(String.valueOf(inventoryManager.getLowStockProducts(10).size()));
        if (totalVendorsLabel != null) {
            totalVendorsLabel.setText(String.valueOf(vendorRepository.getAllVendors().size()));
        }
        updateCharts();
    }

    private Node createVendorView() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setStyle("-fx-background-color: #0a0e27;");

        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0a0e27; -fx-background-color: transparent;");

        Label title = new Label("Vendor Management");
        title.setGraphic(new FontIcon(FontAwesomeSolid.USERS));
        title.setGraphicTextGap(15);
        title.setStyle("-fx-font-size: 24px; -fx-text-fill: #e2e8f0; -fx-font-weight: bold;");

        // Vendor Table
        vendorTable = new TableView<>();
        vendorTable.setMinHeight(200);
        VBox.setVgrow(vendorTable, Priority.ALWAYS);

        TableColumn<Vendor, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("vendorId"));
        idCol.setPrefWidth(80);

        TableColumn<Vendor, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(180);

        TableColumn<Vendor, String> contactCol = new TableColumn<>("Contact");
        contactCol.setCellValueFactory(new PropertyValueFactory<>("contact"));
        contactCol.setPrefWidth(130);

        TableColumn<Vendor, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<Vendor, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(250);

        vendorTable.getColumns().addAll(idCol, nameCol, contactCol, emailCol, descCol);

        // Products from Vendor Section
        VBox purchasedBox = new VBox(12);
        purchasedBox.setPadding(new Insets(20));
        purchasedBox.setStyle("-fx-background-color: #0f172a; " +
                "-fx-background-radius: 8; " +
                "-fx-border-color: #1e293b; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 8;");

        Label pTitle = new Label("Products from Selected Vendor");
        pTitle.setGraphic(new FontIcon(FontAwesomeSolid.BOX_OPEN));
        pTitle.setGraphicTextGap(10);
        pTitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #10b981; -fx-font-weight: 600;");

        TableView<Product> productsByVendorTable = new TableView<>();
        productsByVendorTable.setMinHeight(150);
        VBox.setVgrow(productsByVendorTable, Priority.ALWAYS);

        TableColumn<Product, String> pIdCol = new TableColumn<>("Product ID");
        pIdCol.setCellValueFactory(new PropertyValueFactory<>("productId"));
        pIdCol.setPrefWidth(120);

        TableColumn<Product, String> pNameCol = new TableColumn<>("Product Name");
        pNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        pNameCol.setPrefWidth(300);

        TableColumn<Product, Integer> pStockCol = new TableColumn<>("Stock");
        pStockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        pStockCol.setPrefWidth(100);

        TableColumn<Product, String> pPriceCol = new TableColumn<>("Price");
        pPriceCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                String.format("$%.2f", data.getValue().getPrice())));
        pPriceCol.setPrefWidth(120);

        productsByVendorTable.getColumns().addAll(pIdCol, pNameCol, pStockCol, pPriceCol);

        purchasedBox.getChildren().addAll(pTitle, productsByVendorTable);

        // Selection listener
        vendorTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                List<Product> vendorProducts = inventoryManager.getAllProducts().stream()
                        .filter(p -> newV.getVendorId().equals(p.getVendorId()))
                        .toList();
                productsByVendorTable.getItems().setAll(vendorProducts);
            } else {
                productsByVendorTable.getItems().clear();
            }
        });

        // Add Vendor Form
        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-background-color: #0f172a; " +
                "-fx-background-radius: 8; " +
                "-fx-border-color: #1e293b; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 8;");

        Label formTitle = new Label("Add New Vendor");
        formTitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #e2e8f0; -fx-font-weight: 600;");

        GridPane form = new GridPane();
        form.setHgap(20);
        form.setVgap(15);

        // Create text fields
        TextField vNameField = new TextField();
        vNameField.setPromptText("Vendor Name");
        TextField vContactField = new TextField();
        vContactField.setPromptText("Contact Number");
        TextField vEmailField = new TextField();
        vEmailField.setPromptText("Email Address");
        TextField vAddressField = new TextField();
        vAddressField.setPromptText("Physical Address");
        TextField vDescField = new TextField();
        vDescField.setPromptText("Description");

        // Layout form
        form.add(createFormLabel("Name:"), 0, 0);
        form.add(vNameField, 1, 0);
        form.add(createFormLabel("Contact:"), 2, 0);
        form.add(vContactField, 3, 0);

        form.add(createFormLabel("Email:"), 0, 1);
        form.add(vEmailField, 1, 1);
        form.add(createFormLabel("Address:"), 2, 1);
        form.add(vAddressField, 3, 1);

        form.add(createFormLabel("Description:"), 0, 2);
        form.add(vDescField, 1, 2, 3, 1);

        // Create button
        Button addVendorBtn = createStyledButton("Add Vendor", "#6366f1");
        addVendorBtn.setGraphic(new FontIcon(FontAwesomeSolid.USER_PLUS));
        addVendorBtn.setMinWidth(150);
        addVendorBtn.setOnAction(e -> {
            String name = vNameField.getText().trim();
            if (name.isEmpty()) {
                showError("Input Error", "Vendor Name cannot be empty.");
                return;
            }

            String id = "VEN" + String.format("%03d", vendorRepository.getAllVendors().size() + 1);
            Vendor v = new Vendor(id, name, vDescField.getText().trim(),
                    vContactField.getText().trim(),
                    vEmailField.getText().trim(),
                    vAddressField.getText().trim());
            vendorRepository.addVendor(v);
            log("Added Vendor: " + name + " (" + id + ")");
            refreshVendorTable();
            updateDashboard();

            // Clear all fields
            vNameField.clear();
            vDescField.clear();
            vContactField.clear();
            vEmailField.clear();
            vAddressField.clear();
        });

        HBox buttonRow = new HBox();
        buttonRow.setAlignment(Pos.CENTER_RIGHT);
        buttonRow.getChildren().add(addVendorBtn);

        formBox.getChildren().addAll(formTitle, form, buttonRow);

        // Add all components to main layout
        mainContainer.getChildren().addAll(title, vendorTable, purchasedBox, formBox);

        refreshVendorTable();
        return scrollPane;
    }

    // Helper method for form labels
    private Label createFormLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8; -fx-font-weight: 500;");
        label.setMinWidth(80);
        label.setMaxWidth(80);
        return label;
    }

    private void refreshVendorTable() {
        if (vendorTable != null) {
            vendorTable.getItems().setAll(vendorRepository.getAllVendors());
        }
    }

    private void log(String message) {
        if (outputArea != null) {
            outputArea.appendText(
                    "[" + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
                            + "] " + message + "\n");
        }
        System.out.println(message);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        log("ERROR: " + message);
    }

    private void showLoginView(Stage stage) {
        VBox loginBox = new VBox(25);
        loginBox.setPadding(new Insets(60));
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setStyle("-fx-background-color: linear-gradient(to bottom right, #1a1a2e, #16213e);");

        Label title = new Label("Admin Login");
        FontIcon loginIcon = new FontIcon(FontAwesomeSolid.LOCK);
        loginIcon.setIconSize(40);
        loginIcon.setIconColor(javafx.scene.paint.Color.WHITE);
        title.setGraphic(loginIcon);
        title.setGraphicTextGap(20);
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: white; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,212,255,0.5), 10, 0, 0, 0);");

        Label subtitle = new Label("Please enter your credentials to access the system");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #a0a0a0;");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");
        emailField.setPrefWidth(350);
        emailField.setMaxWidth(350);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(350);
        passwordField.setMaxWidth(350);

        TextField passwordTextField = new TextField();
        passwordTextField.setPromptText("Password");
        passwordTextField.setPrefWidth(350);
        passwordTextField.setMaxWidth(350);
        passwordTextField.setManaged(false);
        passwordTextField.setVisible(false);

        // Bind visibility and management
        passwordTextField.managedProperty().bind(passwordTextField.visibleProperty());
        passwordField.managedProperty().bind(passwordField.visibleProperty());

        // Sync values
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());

        CheckBox showPassword = new CheckBox("Show Password");
        showPassword.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 13px;");
        passwordTextField.visibleProperty().bind(showPassword.selectedProperty());
        passwordField.visibleProperty().bind(showPassword.selectedProperty().not());

        Button loginButton = createStyledButton("Login to System", "#00d4ff");
        loginButton.setMinWidth(350);

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #ff6b6b; -fx-font-size: 14px;");

        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();

            User user = userRepository.findByEmail(email);
            if (user != null && user.getPassword().equals(password)) {
                showMainDashboard(stage);
            } else {
                errorLabel.setText("❌ Invalid email or password. Please try again.");
            }
        });

        // Login on Enter key
        passwordField.setOnAction(e -> loginButton.fire());
        passwordTextField.setOnAction(e -> loginButton.fire());

        loginBox.getChildren().addAll(title, subtitle, emailField, passwordField, passwordTextField, showPassword,
                loginButton, errorLabel);

        Scene scene = new Scene(loginBox, 550, 500);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        stage.setTitle("Inventory System - Authentication");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    private void showMainDashboard(Stage primaryStage) {
        // Start background threads
        startBackgroundThreads();

        // Create UI
        BorderPane root = createMainLayout();

        // Apply styling
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        primaryStage.setTitle("Inventory & Billing Management System");
        primaryStage.setScene(scene);

        // Window management: Start maximized
        primaryStage.setMaximized(true);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);

        primaryStage.setOnCloseRequest(e -> {
            stopBackgroundThreads();
            MongoDBConnection.getInstance().closeConnection();
        });
        primaryStage.show();

        // Fade in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}


// mvn javafx:run

// mvn clean install -DskipTests; mvn javafx:run