package Gui;

import Main.*;

import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.Date;
import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Optional;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.ZoneId;


public class App extends Application {

    private PharmacyManagementSystem pharmacySystem;
    private Customer currentCustomer;
    private Order currentOrder;

    private Stage primaryStage;
    private Scene welcomeScene;
    private Scene adminScene;
    private Scene customerScene;

    private Label statusLabel = new Label("Welcome!");
    private TableView<PharmacyItem> adminInventoryTable;
    private TableView<PharmacyItem> customerInventoryTable;
    private TableView<PharmacyItem> customerCartTable;
    private Label cartTotalLabel = new Label("Cart Total: $0.00");

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Pharmacy Management System");

        initializeSystem();

        welcomeScene = createWelcomeScene();
        adminScene = createAdminScene();
        customerScene = createCustomerScene();

        primaryStage.setScene(welcomeScene);
        primaryStage.show();
    }

    private void initializeSystem() {
        pharmacySystem = new PharmacyManagementSystem();
        currentCustomer = new Customer();
        currentOrder = new Order();

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, 6);
        Date futureDate = cal.getTime();

        Liquid dummyLiquid = new Liquid(
                "Cough Syrup", "HealthCorp", "Relief for cough",
                9.99, 10, 5.0, futureDate, false, 100.0
        );

        Tablet dummyTablet = new Tablet(
                "PainKiller", "PharmaMax", "Pain relief tablet",
                5.49, 20, 500.0, futureDate, true, 500, 30
        );

        Bandages dummyBandages = new Bandages(
                "Elastic Bandage", "MediWrap", "Stretchable bandage",
                3.99, 15, "Wound Care", "Medium", "Cotton", 10
        );

        Gym_Supplements dummyGymSupplements = new Gym_Supplements(
                "Whey Protein", "MuscleFuel Inc.", "High quality protein powder",
                29.99, 50, 30.0, futureDate, false, 25, "Vanilla"
        );

        Syringe dummySyringe = new Syringe(
                "Insulin Syringe", "MediInject", "Disposable syringe",
                0.50, 100, "Injection Supplies", 25.0, 1.0
        );

        Injection dummyInjection = new Injection(
                "Flu Vaccine", "VaccineCo", "Seasonal flu shot",
                25.00, 30, 0.5, futureDate, true, 0.5, 23.0
        );

        pharmacySystem.addItem(dummyLiquid);
        pharmacySystem.addItem(dummyTablet);
        pharmacySystem.addItem(dummyBandages);
        pharmacySystem.addItem(dummyGymSupplements);
        pharmacySystem.addItem(dummySyringe);
        pharmacySystem.addItem(dummyInjection);

        System.out.println("System initialized with dummy data. Inventory size: " + pharmacySystem.getInventory().size());

        currentCustomer.setBalance(500.0);
    }

    private Scene createWelcomeScene() {
        Label welcomeLabel = new Label("Welcome to our Pharmacy!");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Button adminButton = new Button("Admin");
        Button customerButton = new Button("Customer");
        Button exitButton = new Button("Exit");

        adminButton.setOnAction(e -> {
             refreshAdminInventoryTable();
             primaryStage.setScene(adminScene);
        });
        customerButton.setOnAction(e -> {
            currentCustomer = new Customer();
            currentOrder = new Order();
            currentCustomer.setBalance(500.0);
            statusLabel.setText("Welcome, Customer!");
            refreshCustomerInventoryTable();
            refreshCustomerCartTable();
            primaryStage.setScene(customerScene);
        });
        exitButton.setOnAction(e -> primaryStage.close());

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.getChildren().addAll(welcomeLabel, adminButton, customerButton, exitButton, statusLabel);

        return new Scene(layout, 400, 300);
    }

    private Scene createAdminScene() {
        Label adminLabel = new Label("Admin Panel");
        adminLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        adminInventoryTable = new TableView<>();
        adminInventoryTable.setEditable(false);

        TableColumn<PharmacyItem, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<PharmacyItem, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<PharmacyItem, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<PharmacyItem, Double> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceColumn.setCellFactory(tc -> new TableCell<PharmacyItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });

        TableColumn<PharmacyItem, Integer> quantityColumn = new TableColumn<>("Quantity");
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        adminInventoryTable.getColumns().addAll(idColumn, nameColumn, typeColumn, priceColumn, quantityColumn);

        refreshAdminInventoryTable();

        Button viewInventoryButton = new Button("Refresh Inventory");
        Button addItemButton = new Button("Add Item");
        Button removeItemButton = new Button("Remove Selected Item");
        Button updateItemButton = new Button("Update Selected Item");
        Button viewItemByNameButton = new Button("View Item by Name");
        Button backButton = new Button("Back to Welcome");

        viewInventoryButton.setOnAction(e -> refreshAdminInventoryTable());
        addItemButton.setOnAction(e -> showAddItemDialog());
        removeItemButton.setOnAction(e -> removeSelectedItem());
        updateItemButton.setOnAction(e -> updateSelectedItem());
        viewItemByNameButton.setOnAction(e -> showViewItemDialog());
        backButton.setOnAction(e -> primaryStage.setScene(welcomeScene));

        VBox layout = new VBox(10);
        layout.setAlignment(Pos.TOP_LEFT);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                adminLabel,
                new HBox(10, viewInventoryButton, addItemButton, removeItemButton, updateItemButton, viewItemByNameButton),
                adminInventoryTable,
                backButton,
                statusLabel
        );
        VBox.setVgrow(adminInventoryTable, Priority.ALWAYS);

        return new Scene(layout, 800, 600);
    }

    private Scene createCustomerScene() {
        Label customerLabel = new Label("Customer Area");
        customerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        customerInventoryTable = new TableView<>();
        customerInventoryTable.setEditable(false);

        TableColumn<PharmacyItem, String> custNameColumn = new TableColumn<>("Name");
        custNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<PharmacyItem, String> custTypeColumn = new TableColumn<>("Type");
        custTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<PharmacyItem, Double> custPriceColumn = new TableColumn<>("Price");
        custPriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        custPriceColumn.setCellFactory(tc -> new TableCell<PharmacyItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });

        TableColumn<PharmacyItem, Integer> custQuantityColumn = new TableColumn<>("Available Quantity");
        custQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<PharmacyItem, Void> addToCartColumn = new TableColumn<>("Action");
        addToCartColumn.setCellFactory(param -> new TableCell<PharmacyItem, Void>() {
            private final Button btn = new Button("Add to Cart");

            {
                btn.setOnAction(event -> {
                    PharmacyItem item = getTableView().getItems().get(getIndex());
                    showAddToCartDialog(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });

        customerInventoryTable.getColumns().addAll(custNameColumn, custTypeColumn, custPriceColumn, custQuantityColumn, addToCartColumn);

        refreshCustomerInventoryTable();

        customerCartTable = new TableView<>();
        customerCartTable.setEditable(false);

        TableColumn<PharmacyItem, String> cartNameColumn = new TableColumn<>("Item");
        cartNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<PharmacyItem, String> cartTypeColumn = new TableColumn<>("Type");
        cartTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<PharmacyItem, Integer> cartQuantityColumn = new TableColumn<>("Quantity");
        cartQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<PharmacyItem, Double> cartPriceColumn = new TableColumn<>("Price Per Item");
        cartPriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        cartPriceColumn.setCellFactory(tc -> new TableCell<PharmacyItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });

        TableColumn<PharmacyItem, Double> cartSubtotalColumn = new TableColumn<>("Subtotal");
        cartSubtotalColumn.setCellValueFactory(cellData -> {
            PharmacyItem item = cellData.getValue();
            double subtotal = item.getPrice() * item.getQuantity();
            return new SimpleDoubleProperty(subtotal).asObject();
        });
        cartSubtotalColumn.setCellFactory(tc -> new TableCell<PharmacyItem, Double>() {
            @Override
            protected void updateItem(Double subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                if (empty || subtotal == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", subtotal));
                }
            }
        });

        TableColumn<PharmacyItem, Void> removeFromCartColumn = new TableColumn<>("Remove");
        removeFromCartColumn.setCellFactory(param -> new TableCell<PharmacyItem, Void>() {
            private final Button btn = new Button("Remove");

            {
                btn.setOnAction(event -> {
                    PharmacyItem item = getTableView().getItems().get(getIndex());
                    removeSelectedItemFromCart(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });

        customerCartTable.getColumns().addAll(cartNameColumn, cartTypeColumn, cartQuantityColumn, cartPriceColumn, cartSubtotalColumn, removeFromCartColumn);

        refreshCustomerCartTable();

        Label inventoryLabel = new Label("Available Items:");
        Label cartLabel = new Label("Your Cart:");

        Button refreshInventoryButton = new Button("Refresh Available Items");
        Button viewCartButton = new Button("Refresh Cart");
        Button checkoutButton = new Button("Checkout");
        Button backButton = new Button("Back to Welcome");

        refreshInventoryButton.setOnAction(e -> refreshCustomerInventoryTable());
        viewCartButton.setOnAction(e -> refreshCustomerCartTable());
        checkoutButton.setOnAction(e -> showCheckoutDialog());
        backButton.setOnAction(e -> primaryStage.setScene(welcomeScene));

        VBox layout = new VBox(10);
        layout.setAlignment(Pos.TOP_LEFT);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                customerLabel,
                new HBox(10, inventoryLabel, refreshInventoryButton),
                customerInventoryTable,
                new Separator(),
                new HBox(10, cartLabel, viewCartButton),
                customerCartTable,
                cartTotalLabel,
                checkoutButton,
                backButton,
                statusLabel
        );
        VBox.setVgrow(customerInventoryTable, Priority.ALWAYS);
        VBox.setVgrow(customerCartTable, Priority.ALWAYS);

        return new Scene(layout, 800, 700);
    }

    private void refreshAdminInventoryTable() {
        System.out.println("refreshAdminInventoryTable() called.");
        List<PharmacyItem> inventoryList = pharmacySystem.getInventory();
        System.out.println("Fetched inventory list size from backend: " + inventoryList.size());
        ObservableList<PharmacyItem> inventoryData = FXCollections.observableArrayList(inventoryList);
        System.out.println("Created ObservableList size: " + inventoryData.size());
        adminInventoryTable.setItems(inventoryData);
        System.out.println("Set items on adminInventoryTable.");
        statusLabel.setText("Admin Inventory refreshed.");
    }

    private void refreshCustomerInventoryTable() {
        System.out.println("refreshCustomerInventoryTable() called.");
        List<PharmacyItem> availableItems = new ArrayList<>();
        for(PharmacyItem item : pharmacySystem.getInventory()){
            if(item.getQuantity() > 0){
                availableItems.add(item);
            }
        }
        System.out.println("Fetched available items list size: " + availableItems.size());
        ObservableList<PharmacyItem> inventoryData = FXCollections.observableArrayList(availableItems);
        System.out.println("Created ObservableList for customer size: " + inventoryData.size());
        customerInventoryTable.setItems(inventoryData);
        System.out.println("Set items on customerInventoryTable.");
        statusLabel.setText("Available items refreshed.");
    }

    private void refreshCustomerCartTable() {
        System.out.println("refreshCustomerCartTable() called.");
        List<PharmacyItem> cartList = currentOrder.getCart();
         System.out.println("Fetched cart list size: " + cartList.size());
        ObservableList<PharmacyItem> cartData = FXCollections.observableArrayList(cartList);
         System.out.println("Created ObservableList for cart size: " + cartData.size());
        customerCartTable.setItems(cartData);
        double total = currentOrder.calculateTotalAmount();
        cartTotalLabel.setText("Cart Total: $" + String.format("%.2f", total));
        statusLabel.setText("Cart refreshed.");
    }

    private void removeSelectedItem() {
        PharmacyItem selectedItem = adminInventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "No Item Selected", "Please select an item from the table to remove.");
            return;
        }

        Optional<ButtonType> result = showAlertWithConfirmation("Confirm Removal", "Remove Item", "Are you sure you want to remove '" + selectedItem.getName() + "' (ID: " + selectedItem.getId() + ")?");

        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<PharmacyItem> inventoryList = pharmacySystem.getInventory();
            int indexToRemove = -1;
            for (int i = 0; i < inventoryList.size(); i++) {
                if (inventoryList.get(i).getId() == selectedItem.getId()) {
                    indexToRemove = i;
                    break;
                }
            }

            if (indexToRemove != -1) {
                PharmacyItem removedItem = inventoryList.remove(indexToRemove);
                System.out.println("Removed item from backend inventory: " + removedItem.getName() + ". New inventory size: " + inventoryList.size());
                showAlert(Alert.AlertType.INFORMATION, "Success", "Item Removed", "'" + selectedItem.getName() + "' has been removed from inventory.");
                refreshAdminInventoryTable();
                refreshCustomerInventoryTable();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Removal Failed", "Could not remove '" + selectedItem.getName() + "'. Item not found in system list.");
            }
        }
    }

    private void updateSelectedItem() {
        PharmacyItem selectedItem = adminInventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "No Item Selected", "Please select an item from the table to update.");
            return;
        }

        Dialog<PharmacyItem> updateDialog = createUpdateItemDialog(selectedItem);

        Optional<PharmacyItem> result = updateDialog.showAndWait();

        if (result.isPresent()) {
            PharmacyItem updatedItem = result.get();

            List<PharmacyItem> inventoryList = pharmacySystem.getInventory();
             boolean updated = false;
            for (PharmacyItem item : inventoryList) {
                if (item.getId() == updatedItem.getId()) {
                    item.setName(updatedItem.getName());
                    item.setManufacturer(updatedItem.getManufacturer());
                    item.setDescription(updatedItem.getDescription());
                    item.setPrice(updatedItem.getPrice());
                    item.setQuantity(updatedItem.getQuantity());

                    if (item instanceof Medication && updatedItem instanceof Medication) {
                        Medication medItem = (Medication) item;
                        Medication updatedMedItem = (Medication) updatedItem;
                        medItem.setDosage(updatedMedItem.getDosage());
                        medItem.setExpirationDate(updatedMedItem.getExpirationDate());
                        medItem.setRequiresPrescription(updatedMedItem.getRequiresPrescription());

                        if (item instanceof Tablet && updatedItem instanceof Tablet) {
                            Tablet tabItem = (Tablet) item;
                            Tablet updatedTabItem = (Tablet) updatedItem;
                            tabItem.setConcentration(updatedTabItem.getConcentration());
                            tabItem.setCount(updatedTabItem.getCount());
                        } else if (item instanceof Liquid && updatedItem instanceof Liquid) {
                            Liquid liqItem = (Liquid) item;
                            Liquid updatedLiqItem = (Liquid) updatedItem;
                            liqItem.setVolume(updatedLiqItem.getVolume());
                        } else if (item instanceof Injection && updatedItem instanceof Injection) {
                            Injection injItem = (Injection) item;
                            Injection updatedInjItem = (Injection) updatedItem;
                            injItem.setVolumePerDose(updatedInjItem.getVolumePerDose());
                            injItem.setNeedleGauge(updatedInjItem.getNeedleGauge());
                        } else if (item instanceof Gym_Supplements && updatedItem instanceof Gym_Supplements) {
                             Gym_Supplements gymItem = (Gym_Supplements) item;
                             Gym_Supplements updatedGymItem = (Gym_Supplements) updatedItem;
                             gymItem.setserving(updatedGymItem.getserving());
                             gymItem.setflavor(updatedGymItem.getflavor());
                        }
                    } else if (item instanceof MedicalSupply && updatedItem instanceof MedicalSupply) {
                        MedicalSupply medSupItem = (MedicalSupply) item;
                        MedicalSupply updatedMedSupItem = (MedicalSupply) updatedItem;
                        medSupItem.setCategory(updatedMedSupItem.getCategory());

                        if (item instanceof Bandages && updatedItem instanceof Bandages) {
                            Bandages bandItem = (Bandages) item;
                            Bandages updatedBandItem = (Bandages) updatedItem;
                            bandItem.setSize(updatedBandItem.getSize());
                            bandItem.setMaterial(updatedBandItem.getMaterial());
                            bandItem.setQuantityPerPack(updatedBandItem.getQuantityPerPack());
                        } else if (item instanceof Syringe && updatedItem instanceof Syringe) {
                             Syringe syrItem = (Syringe) item;
                             Syringe updatedSyrItem = (Syringe) updatedItem;
                             syrItem.setCapacity(updatedSyrItem.getCapacity());
                             syrItem.setNeedleGauge(updatedSyrItem.getNeedleGauge());
                        }
                    }
                    updated = true;
                    break;
                }
            }

            if (updated) {
                System.out.println("Updated item in backend inventory: " + updatedItem.getName());
                showAlert(Alert.AlertType.INFORMATION, "Update Success", "Item Updated", "'" + updatedItem.getName() + "' has been updated.");
                refreshAdminInventoryTable();
                refreshCustomerInventoryTable();
            } else {
                 showAlert(Alert.AlertType.ERROR, "Update Failed", "Item Not Found", "Could not find the item in the system list to update.");
            }

        } else {
            statusLabel.setText("Update cancelled.");
        }
    }

    private Dialog<PharmacyItem> createUpdateItemDialog(PharmacyItem itemToUpdate) {
        Dialog<PharmacyItem> dialog = new Dialog<>();
        dialog.setTitle("Update Item: " + itemToUpdate.getName());
        dialog.setHeaderText("Update details for " + itemToUpdate.getName() + " (ID: " + itemToUpdate.getId() + ")");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField(itemToUpdate.getName());
        TextField manufacturerField = new TextField(itemToUpdate.getManufacturer());
        TextField descriptionField = new TextField(itemToUpdate.getDescription());
        TextField priceField = new TextField(String.valueOf(itemToUpdate.getPrice()));
        TextField quantityField = new TextField(String.valueOf(itemToUpdate.getQuantity()));

        grid.add(new Label("Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Manufacturer:"), 0, 1); grid.add(manufacturerField, 1, 1);
        grid.add(new Label("Description:"), 0, 2); grid.add(descriptionField, 1, 2);
        grid.add(new Label("Price:"), 0, 3); grid.add(priceField, 1, 3);
        grid.add(new Label("Quantity:"), 0, 4); grid.add(quantityField, 1, 4);

        int row = 5;

        if (itemToUpdate instanceof Medication) {
            Medication medication = (Medication) itemToUpdate;
            TextField dosageField = new TextField(String.valueOf(medication.getDosage()));
            DatePicker expirationDatePicker = new DatePicker();
            if (medication.getExpirationDate() != null) {
                 expirationDatePicker.setValue(medication.getExpirationDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
            }
            CheckBox requiresPrescriptionCheckbox = new CheckBox("Requires Prescription");
            requiresPrescriptionCheckbox.setSelected(medication.getRequiresPrescription());

            grid.add(new Label("Dosage:"), 0, row); grid.add(dosageField, 1, row++);
            grid.add(new Label("Expiration Date:"), 0, row); grid.add(expirationDatePicker, 1, row++);
            grid.add(requiresPrescriptionCheckbox, 0, row++, 2, 1);

            if (itemToUpdate instanceof Tablet) {
                Tablet tablet = (Tablet) itemToUpdate;
                TextField concentrationField = new TextField(String.valueOf(tablet.getConcentration()));
                TextField countField = new TextField(String.valueOf(tablet.getCount()));
                grid.add(new Label("Concentration:"), 0, row); grid.add(concentrationField, 1, row++);
                grid.add(new Label("Count (per pack):"), 0, row); grid.add(countField, 1, row++);
            } else if (itemToUpdate instanceof Liquid) {
                Liquid liquid = (Liquid) itemToUpdate;
                TextField volumeField = new TextField(String.valueOf(liquid.getVolume()));
                grid.add(new Label("Volume:"), 0, row); grid.add(volumeField, 1, row++);
            } else if (itemToUpdate instanceof Injection) {
                 Injection injection = (Injection) itemToUpdate;
                 TextField volumePerDoseField = new TextField(String.valueOf(injection.getVolumePerDose()));
                 TextField needleGaugeField = new TextField(String.valueOf(injection.getNeedleGauge()));
                 grid.add(new Label("Volume per Dose:"), 0, row); grid.add(volumePerDoseField, 1, row++);
                 grid.add(new Label("Needle Gauge:"), 0, row); grid.add(needleGaugeField, 1, row++);
            } else if (itemToUpdate instanceof Gym_Supplements) {
                 Gym_Supplements gymSupplements = (Gym_Supplements) itemToUpdate;
                 TextField servingField = new TextField(String.valueOf(gymSupplements.getserving()));
                 TextField flavorField = new TextField(gymSupplements.getflavor());
                 grid.add(new Label("Serving (grams):"), 0, row); grid.add(servingField, 1, row++);
                 grid.add(new Label("Flavor:"), 0, row); grid.add(flavorField, 1, row++);
            }
        } else if (itemToUpdate instanceof MedicalSupply) {
            MedicalSupply medicalSupply = (MedicalSupply) itemToUpdate;
            TextField categoryField = new TextField(medicalSupply.getCategory());
            grid.add(new Label("Category:"), 0, row); grid.add(categoryField, 1, row++);

            if (itemToUpdate instanceof Bandages) {
                Bandages bandages = (Bandages) itemToUpdate;
                TextField sizeField = new TextField(bandages.getSize());
                TextField materialField = new TextField(bandages.getMaterial());
                TextField quantityPerPackField = new TextField(String.valueOf(bandages.getQuantityPerPack()));
                grid.add(new Label("Size:"), 0, row); grid.add(sizeField, 1, row++);
                grid.add(new Label("Material:"), 0, row); grid.add(materialField, 1, row++);
                grid.add(new Label("Quantity per Pack:"), 0, row); grid.add(quantityPerPackField, 1, row++);
            } else if (itemToUpdate instanceof Syringe) {
                 Syringe syringe = (Syringe) itemToUpdate;
                 TextField capacityField = new TextField(String.valueOf(syringe.getCapacity()));
                 TextField needleGaugeField = new TextField(String.valueOf(syringe.getNeedleGauge()));
                 grid.add(new Label("Capacity:"), 0, row); grid.add(capacityField, 1, row++);
                 grid.add(new Label("Needle Gauge:"), 0, row); grid.add(needleGaugeField, 1, row++);
            }
        }

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    PharmacyItem updatedItem = null;
                    String type = itemToUpdate.getType();

                    String name = nameField.getText();
                    String manufacturer = manufacturerField.getText();
                    String description = descriptionField.getText();

                    double price;
                    try {
                        price = Double.parseDouble(priceField.getText());
                         if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid number format for Price.");
                    }

                    int quantity;
                     try {
                        quantity = Integer.parseInt(quantityField.getText());
                         if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid number format for Quantity.");
                    }

                    if (name.trim().isEmpty() || manufacturer.trim().isEmpty() || description.trim().isEmpty()) {
                        throw new IllegalArgumentException("Name, Manufacturer, and Description cannot be empty.");
                    }

                    if ("Tablet".equals(type)) {
                        double dosage;
                         try {
                             dosage = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Dosage:']")) + 1)).getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                        DatePicker expirationDatePicker = (DatePicker) grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Expiration Date:']")) + 1);
                        Date expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                        CheckBox requiresPrescriptionCheckbox = (CheckBox) grid.lookup("CheckBox[text='Requires Prescription']");
                        boolean requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                        int concentration;
                         try {
                             concentration = Integer.parseInt(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Concentration:']")) + 1)).getText());
                              if (concentration <= 0) throw new IllegalArgumentException("Concentration must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Concentration.");
                         }
                        int count;
                         try {
                             count = Integer.parseInt(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Count (per pack):']")) + 1)).getText());
                              if (count <= 0) throw new IllegalArgumentException("Count must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Count.");
                         }
                        updatedItem = new Tablet(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, concentration, count);

                    } else if ("Liquid".equals(type)) {
                         double dosage;
                         try {
                             dosage = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Dosage:']")) + 1)).getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                        DatePicker expirationDatePicker = (DatePicker) grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Expiration Date:']")) + 1);
                        Date expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                        CheckBox requiresPrescriptionCheckbox = (CheckBox) grid.lookup("CheckBox[text='Requires Prescription']");
                        boolean requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                        double volume;
                         try {
                             volume = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Volume:']")) + 1)).getText());
                              if (volume <= 0) throw new IllegalArgumentException("Volume must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Volume.");
                         }
                        updatedItem = new Liquid(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, volume);

                    } else if ("Injection".equals(type)) {
                         double dosage;
                         try {
                             dosage = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Dosage:']")) + 1)).getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                        DatePicker expirationDatePicker = (DatePicker) grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Expiration Date:']")) + 1);
                        Date expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                        CheckBox requiresPrescriptionCheckbox = (CheckBox) grid.lookup("CheckBox[text='Requires Prescription']");
                        boolean requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                        double volumePerDose;
                         try {
                             volumePerDose = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Volume per Dose:']")) + 1)).getText());
                              if (volumePerDose <= 0) throw new IllegalArgumentException("Volume per Dose must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Volume per Dose.");
                         }
                        double needleGauge;
                         try {
                             needleGauge = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Needle Gauge:']")) + 1)).getText());
                              if (needleGauge <= 0) throw new IllegalArgumentException("Needle Gauge must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Needle Gauge.");
                         }
                        updatedItem = new Injection(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, volumePerDose, needleGauge);

                    } else if ("Gym Supplements".equals(type)) {
                         double dosage;
                         try {
                             dosage = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Dosage:']")) + 1)).getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                         DatePicker expirationDatePicker = (DatePicker) grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Expiration Date:']")) + 1);
                         Date expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                         CheckBox requiresPrescriptionCheckbox = (CheckBox) grid.lookup("CheckBox[text='Requires Prescription']");
                         boolean requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                         int serving;
                         try {
                             serving = Integer.parseInt(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Serving (grams):']")) + 1)).getText());
                              if (serving <= 0) throw new IllegalArgumentException("Serving size must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Serving (grams).");
                         }
                         String flavor = ((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Flavor:']")) + 1)).getText();
                         if (flavor.trim().isEmpty()) throw new IllegalArgumentException("Flavor cannot be empty.");
                         updatedItem = new Gym_Supplements(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, serving, flavor);

                    } else if ("Bandages".equals(type)) {
                        String category = ((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Category:']")) + 1)).getText();
                        String size = ((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Size:']")) + 1)).getText();
                        String material = ((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Material:']")) + 1)).getText();
                        int quantityPerPack;
                         try {
                             quantityPerPack = Integer.parseInt(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Quantity per Pack:']")) + 1)).getText());
                              if (quantityPerPack <= 0) throw new IllegalArgumentException("Quantity per pack must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Quantity per Pack.");
                         }
                         if (category.trim().isEmpty() || size.trim().isEmpty() || material.trim().isEmpty()) throw new IllegalArgumentException("Category, Size, and Material cannot be empty.");
                        updatedItem = new Bandages(name, manufacturer, description, price, quantity, category, size, material, quantityPerPack);

                    } else if ("Syringe".equals(type)) {
                        String category = ((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Category:']")) + 1)).getText();
                        double capacity;
                         try {
                             capacity = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Capacity:']")) + 1)).getText());
                              if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Capacity.");
                         }
                        double needleGauge;
                         try {
                             needleGauge = Double.parseDouble(((TextField)grid.getChildren().get(grid.getChildren().indexOf(grid.lookup("Label[text='Needle Gauge:']")) + 1)).getText());
                              if (needleGauge <= 0) throw new IllegalArgumentException("Needle Gauge must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Needle Gauge.");
                         }
                         if (category.trim().isEmpty()) throw new IllegalArgumentException("Category cannot be empty.");
                        updatedItem = new Syringe(name, manufacturer, description, price, quantity, category, capacity, needleGauge);
                    }

                    if (updatedItem != null) {
                         return itemToUpdate;
                    } else {
                        return null;
                    }

                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Invalid Number Format", "Please enter valid numbers.");
                    return null;
                } catch (IllegalArgumentException e) {
                     showAlert(Alert.AlertType.ERROR, "Input Error", "Validation Failed", e.getMessage());
                     return null;
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Error", "An error occurred", "Failed to process update: " + e.getMessage());
                    e.printStackTrace();
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    private void showAddItemDialog() {
        Dialog<PharmacyItem> dialog = new Dialog<>();
        dialog.setTitle("Add New Pharmacy Item");
        dialog.setHeaderText("Enter details for the new item");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<String> itemTypeComboBox = new ComboBox<>();
        itemTypeComboBox.getItems().addAll("Tablet", "Liquid", "Injection", "Bandages", "Syringe", "Gym Supplements");
        itemTypeComboBox.setPromptText("Select Item Type");

        grid.add(new Label("Item Type:"), 0, 0);
        grid.add(itemTypeComboBox, 1, 0);

        VBox dynamicFieldsContent = new VBox(10);
        ScrollPane dynamicFieldsScrollPane = new ScrollPane(dynamicFieldsContent);
        dynamicFieldsScrollPane.setFitToWidth(true);
        dynamicFieldsScrollPane.setPrefHeight(200);

        grid.add(dynamicFieldsScrollPane, 0, 1, 2, 1);
        GridPane.setVgrow(dynamicFieldsScrollPane, Priority.ALWAYS);

        TextField nameField = new TextField();
        TextField manufacturerField = new TextField();
        TextField descriptionField = new TextField();
        TextField priceField = new TextField();
        TextField quantityField = new TextField();
        TextField dosageField = new TextField();
        DatePicker expirationDatePicker = new DatePicker();
        CheckBox requiresPrescriptionCheckbox = new CheckBox("Requires Prescription");
        TextField concentrationField = new TextField();
        TextField countField = new TextField();
        TextField volumeField = new TextField();
        TextField volumePerDoseField = new TextField();
        TextField needleGaugeInjectionField = new TextField();
        TextField servingField = new TextField();
        TextField flavorField = new TextField();
        TextField categoryField = new TextField();
        TextField sizeField = new TextField();
        TextField materialField = new TextField();
        TextField quantityPerPackField = new TextField();
        TextField capacityField = new TextField();
        TextField needleGaugeSyringeField = new TextField();

        itemTypeComboBox.valueProperty().addListener((obs, oldType, newType) -> {
            dynamicFieldsContent.getChildren().clear();
            nameField.clear();
            manufacturerField.clear();
            descriptionField.clear();
            priceField.clear();
            quantityField.clear();
            dosageField.clear();
            expirationDatePicker.setValue(null);
            requiresPrescriptionCheckbox.setSelected(false);
            concentrationField.clear();
            countField.clear();
            volumeField.clear();
            volumePerDoseField.clear();
            needleGaugeInjectionField.clear();
            servingField.clear();
            flavorField.clear();
            categoryField.clear();
            sizeField.clear();
            materialField.clear();
            quantityPerPackField.clear();
            capacityField.clear();
            needleGaugeSyringeField.clear();

            if (newType != null) {
                dynamicFieldsContent.getChildren().addAll(
                        new Label("Name:"), nameField,
                        new Label("Manufacturer:"), manufacturerField,
                        new Label("Description:"), descriptionField,
                        new Label("Price:"), priceField,
                        new Label("Quantity:"), quantityField
                );

                if ("Tablet".equals(newType) || "Liquid".equals(newType) || "Injection".equals(newType) || "Gym Supplements".equals(newType)) {
                    dynamicFieldsContent.getChildren().addAll(
                            new Label("Dosage:"), dosageField,
                            new Label("Expiration Date:"), expirationDatePicker,
                            requiresPrescriptionCheckbox
                    );
                    if ("Tablet".equals(newType)) {
                        dynamicFieldsContent.getChildren().addAll(
                                new Label("Concentration:"), concentrationField,
                                new Label("Count (per pack):"), countField
                        );
                    } else if ("Liquid".equals(newType)) {
                        dynamicFieldsContent.getChildren().addAll(
                                new Label("Volume:"), volumeField
                        );
                    } else if ("Injection".equals(newType)) {
                        dynamicFieldsContent.getChildren().addAll(
                                new Label("Volume per Dose:"), volumePerDoseField,
                                new Label("Needle Gauge:"), needleGaugeInjectionField
                        );
                    } else if ("Gym Supplements".equals(newType)) {
                         dynamicFieldsContent.getChildren().addAll(
                                new Label("Serving (grams):"), servingField,
                                new Label("Flavor:"), flavorField
                         );
                    }
                } else if ("Bandages".equals(newType) || "Syringe".equals(newType)) {
                    dynamicFieldsContent.getChildren().addAll(
                            new Label("Category:"), categoryField
                    );
                    if ("Bandages".equals(newType)) {
                        dynamicFieldsContent.getChildren().addAll(
                                new Label("Size:"), sizeField,
                                new Label("Material:"), materialField,
                                new Label("Quantity per Pack:"), quantityPerPackField
                        );
                    } else if ("Syringe".equals(newType)) {
                        dynamicFieldsContent.getChildren().addAll(
                                new Label("Capacity:"), capacityField,
                                new Label("Needle Gauge:"), needleGaugeSyringeField
                        );
                    }
                }
            }
        });

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String selectedType = itemTypeComboBox.getValue();
                if (selectedType == null) {
                    showAlert(Alert.AlertType.WARNING, "Input Error", "Missing Item Type", "Please select an item type.");
                    return null;
                }

                try {
                    String name = nameField.getText();
                    String manufacturer = manufacturerField.getText();
                    String description = descriptionField.getText();

                    double price;
                     try {
                        price = Double.parseDouble(priceField.getText());
                         if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid number format for Price.");
                    }

                    int quantity;
                     try {
                        quantity = Integer.parseInt(quantityField.getText());
                         if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
                    } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Quantity. Please enter a whole number.");
                    }

                    if (name.trim().isEmpty() || manufacturer.trim().isEmpty() || description.trim().isEmpty()) {
                        throw new IllegalArgumentException("Name, Manufacturer, and Description cannot be empty.");
                    }

                    PharmacyItem newItem = null;

                    double dosage = 0;
                    Date expirationDate = null;
                    boolean requiresPrescription = false;
                    int concentration = 0;
                    int count = 0;
                    double volume = 0;
                    double volumePerDose = 0;
                    double needleGaugeInjection = 0;
                    int serving = 0;
                    String flavor = "";
                    String category = "";
                    String size = "";
                    String material = "";
                    int quantityPerPack = 0;
                    double capacity = 0;
                    double needleGaugeSyringe = 0;

                    if ("Tablet".equals(selectedType)) {
                         try {
                             dosage = Double.parseDouble(dosageField.getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                        expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                        requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                         try {
                             concentration = Integer.parseInt(concentrationField.getText());
                              if (concentration <= 0) throw new IllegalArgumentException("Concentration must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Concentration.");
                         }
                         try {
                             count = Integer.parseInt(countField.getText());
                              if (count <= 0) throw new IllegalArgumentException("Count must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Count.");
                         }
                        newItem = new Tablet(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, concentration, count);

                    } else if ("Liquid".equals(selectedType)) {
                         try {
                             dosage = Double.parseDouble(dosageField.getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                        expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                        requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                         try {
                             volume = Double.parseDouble(volumeField.getText());
                              if (volume <= 0) throw new IllegalArgumentException("Volume must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Volume.");
                         }
                        newItem = new Liquid(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, volume);

                    } else if ("Injection".equals(selectedType)) {
                         try {
                             dosage = Double.parseDouble(dosageField.getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                        expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                        requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                         try {
                             volumePerDose = Double.parseDouble(volumePerDoseField.getText());
                              if (volumePerDose <= 0) throw new IllegalArgumentException("Volume per Dose must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Volume per Dose.");
                         }
                         try {
                             needleGaugeInjection = Double.parseDouble(needleGaugeInjectionField.getText());
                              if (needleGaugeInjection <= 0) throw new IllegalArgumentException("Needle Gauge must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Needle Gauge.");
                         }
                        newItem = new Injection(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, volumePerDose, needleGaugeInjection);

                    } else if ("Gym Supplements".equals(selectedType)) {
                         try {
                             dosage = Double.parseDouble(dosageField.getText());
                              if (dosage <= 0) throw new IllegalArgumentException("Dosage must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Dosage.");
                         }
                         expirationDate = (expirationDatePicker.getValue() != null) ? Date.from(expirationDatePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()) : null;
                         requiresPrescription = requiresPrescriptionCheckbox.isSelected();
                         try {
                             serving = Integer.parseInt(servingField.getText());
                              if (serving <= 0) throw new IllegalArgumentException("Serving size must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Serving (grams).");
                         }
                         flavor = flavorField.getText();
                         if (flavor.trim().isEmpty()) throw new IllegalArgumentException("Flavor cannot be empty.");
                         newItem = new Gym_Supplements(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription, serving, flavor);

                    } else if ("Bandages".equals(selectedType)) {
                        category = categoryField.getText();
                        size = sizeField.getText();
                        material = materialField.getText();
                         try {
                             quantityPerPack = Integer.parseInt(quantityPerPackField.getText());
                              if (quantityPerPack <= 0) throw new IllegalArgumentException("Quantity per pack must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Quantity per Pack.");
                         }
                         if (category.trim().isEmpty() || size.trim().isEmpty() || material.trim().isEmpty()) throw new IllegalArgumentException("Category, Size, and Material cannot be empty.");
                        newItem = new Bandages(name, manufacturer, description, price, quantity, category, size, material, quantityPerPack);

                    } else if ("Syringe".equals(selectedType)) {
                        category = categoryField.getText();
                         try {
                             capacity = Double.parseDouble(capacityField.getText());
                              if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Capacity.");
                         }
                         try {
                             needleGaugeSyringe = Double.parseDouble(needleGaugeSyringeField.getText());
                              if (needleGaugeSyringe <= 0) throw new IllegalArgumentException("Needle Gauge must be positive.");
                         } catch (NumberFormatException e) {
                             throw new IllegalArgumentException("Invalid number format for Needle Gauge.");
                         }
                         if (category.trim().isEmpty()) throw new IllegalArgumentException("Category cannot be empty.");
                        newItem = new Syringe(name, manufacturer, description, price, quantity, category, capacity, needleGaugeSyringe);
                    }

                    if (newItem != null) {
                        return newItem;
                    } else {
                        return null;
                    }

                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Invalid Number Format", e.getMessage());
                    return null;
                } catch (IllegalArgumentException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Validation Failed", e.getMessage());
                    return null;
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Error", "An error occurred", "Failed to add item: " + e.getMessage());
                    e.printStackTrace();
                    return null;
                }
            }
            return null;
        });

        Optional<PharmacyItem> result = dialog.showAndWait();

        if (result.isPresent()) {
            PharmacyItem newItem = result.get();
            pharmacySystem.addItem(newItem);
            System.out.println("Added item to backend inventory: " + newItem.getName() + ". New inventory size: " + pharmacySystem.getInventory().size());
            showAlert(Alert.AlertType.INFORMATION, "Success", "Item Added", "'" + newItem.getName() + "' has been added to inventory.");
            refreshAdminInventoryTable();
            refreshCustomerInventoryTable();
        } else {
            statusLabel.setText("Add item cancelled.");
        }
    }

    private void showViewItemDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("View Item Details");
        dialog.setHeaderText("Enter the name of the item to view");

        ButtonType viewButtonType = new ButtonType("View", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(viewButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        grid.add(new Label("Item Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        TextArea itemDetailsArea = new TextArea();
        itemDetailsArea.setEditable(false);
        itemDetailsArea.setPrefSize(400, 200);
        grid.add(itemDetailsArea, 0, 1, 2, 1);

        dialog.getDialogPane().setContent(grid);

        viewButtonType.getButtonData();
        final Button viewButton = (Button) dialog.getDialogPane().lookupButton(viewButtonType);
        viewButton.setDisable(true);
        nameField.textProperty().addListener((obs, oldText, newText) -> {
            viewButton.setDisable(newText.trim().isEmpty());
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == viewButtonType) {
                String name = nameField.getText();
                if (name.trim().isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Input Error", "Missing Name", "Please enter an item name.");
                    return null;
                }
                PharmacyItem foundItem = pharmacySystem.getItemByName(name);
                if (foundItem != null) {
                    StringBuilder details = new StringBuilder();
                    details.append("ID: ").append(foundItem.getId()).append("\n");
                    details.append("Name: ").append(foundItem.getName()).append("\n");
                    details.append("Type: ").append(foundItem.getType()).append("\n");
                    details.append("Manufacturer: ").append(foundItem.getManufacturer()).append("\n");
                    details.append("Description: ").append(foundItem.getDescription()).append("\n");
                    details.append("Price: $").append(String.format("%.2f", foundItem.getPrice())).append("\n");
                    details.append("Quantity: ").append(foundItem.getQuantity()).append("\n");

                    if (foundItem instanceof Medication) {
                        Medication medItem = (Medication) foundItem;
                        details.append("Dosage: ").append(medItem.getDosage()).append("\n");
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yy");
                        String expiryStr = (medItem.getExpirationDate() != null) ? dateFormat.format(medItem.getExpirationDate()) : "N/A";
                        details.append("Expiration Date: ").append(expiryStr).append("\n");
                        details.append("Requires Prescription: ").append(medItem.getRequiresPrescription()).append("\n");

                        if (foundItem instanceof Tablet) {
                            Tablet tabItem = (Tablet) foundItem;
                            details.append("Concentration: ").append(tabItem.getConcentration()).append(" mg").append("\n");
                            details.append("Count: ").append(tabItem.getCount()).append(" tablets per pack").append("\n");
                        } else if (foundItem instanceof Liquid) {
                            Liquid liqItem = (Liquid) foundItem;
                            details.append("Volume: ").append(liqItem.getVolume()).append(" ml").append("\n");
                        } else if (foundItem instanceof Injection) {
                            Injection injItem = (Injection) foundItem;
                            details.append("Volume per Dose: ").append(injItem.getVolumePerDose()).append(" ml").append("\n");
                            details.append("Needle Gauge: ").append(injItem.getNeedleGauge()).append("G").append("\n");
                        } else if (foundItem instanceof Gym_Supplements) {
                             Gym_Supplements gymItem = (Gym_Supplements) foundItem;
                             details.append("Serving: ").append(gymItem.getserving()).append(" grams").append("\n");
                             details.append("Flavor: ").append(gymItem.getflavor()).append("\n");
                        }
                    } else if (foundItem instanceof MedicalSupply) {
                        MedicalSupply medSupItem = (MedicalSupply) foundItem;
                        details.append("Category: ").append(medSupItem.getCategory()).append("\n");

                        if (foundItem instanceof Bandages) {
                            Bandages bandItem = (Bandages) foundItem;
                            details.append("Size: ").append(bandItem.getSize()).append("\n");
                            details.append("Material: ").append(bandItem.getMaterial()).append("\n");
                            details.append("Quantity per Pack: ").append(bandItem.getQuantityPerPack()).append("\n");
                        } else if (foundItem instanceof Syringe) {
                             Syringe syrItem = (Syringe) foundItem;
                             details.append("Capacity: ").append(syrItem.getCapacity()).append("\n");
                             details.append("Needle Gauge: ").append(syrItem.getNeedleGauge()).append("\n");
                        }
                    }

                    itemDetailsArea.setText(details.toString());
                    return null;
                } else {
                    itemDetailsArea.setText("Item '" + name + "' not found.");
                    showAlert(Alert.AlertType.INFORMATION, "Not Found", "Item Not Found", "An item with the name '" + name + "' was not found in the inventory.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait();
        statusLabel.setText("View item dialog closed.");
    }

    private void showAddToCartDialog(PharmacyItem item) {
         if (item.getQuantity() <= 0) {
            showAlert(Alert.AlertType.WARNING, "Out of Stock", "Item Out of Stock", "'" + item.getName() + "' is currently out of stock.");
            return;
        }

        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Add to Cart: " + item.getName());
        dialog.setHeaderText("Add '" + item.getName() + "' to your cart");

        ButtonType addButtonType = new ButtonType("Add to Cart", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label("Item:"), 0, 0); grid.add(new Label(item.getName()), 1, 0);
        grid.add(new Label("Available:"), 0, 1); grid.add(new Label(String.valueOf(item.getQuantity())), 1, 1);
        grid.add(new Label("Quantity:"), 0, 2);
        Spinner<Integer> quantitySpinner = new Spinner<>(1, item.getQuantity(), 1);
        grid.add(quantitySpinner, 1, 2);

        Label prescriptionRequiredLabel = new Label("Prescription Required:");
        Label prescriptionDateLabel = new Label("Prescription Date (DD/MM/YY):");
        DatePicker prescriptionDatePicker = new DatePicker();
        Label doctorNameLabel = new Label("Doctor Name:");
        TextField doctorNameField = new TextField();

        final boolean requiresPrescription;
        if (item instanceof Medication) {
            Medication medication = (Medication) item;
            requiresPrescription = medication.getRequiresPrescription();
            if (requiresPrescription) {
                grid.add(prescriptionRequiredLabel, 0, 3, 2, 1);
                grid.add(prescriptionDateLabel, 0, 4); grid.add(prescriptionDatePicker, 1, 4);
                grid.add(doctorNameLabel, 0, 5); grid.add(doctorNameField, 1, 5);
            }
        } else {
            requiresPrescription = false;
        }

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    int desiredQuantity = quantitySpinner.getValue();

                    if (desiredQuantity <= 0 || desiredQuantity > item.getQuantity()) {
                        throw new IllegalArgumentException("Invalid quantity selected.");
                    }

                    if (requiresPrescription) {
                        LocalDate prescriptionLocalDate = prescriptionDatePicker.getValue();
                        String doctorName = doctorNameField.getText();

                        if (prescriptionLocalDate == null) {
                            throw new IllegalArgumentException("Prescription date is required.");
                        }
                        if (doctorName.trim().isEmpty()) {
                            throw new IllegalArgumentException("Doctor name is required for prescription.");
                        }

                        Date prescriptionDate = Date.from(prescriptionLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
                        Prescription tempPrescription = new Prescription();
                        tempPrescription.setDate(prescriptionDate);
                        if (tempPrescription.isExpired()) {
                            throw new IllegalArgumentException("Prescription is expired (more than 20 days old).");
                        }
                    }

                    return desiredQuantity;

                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Invalid Number Format", "Please enter a valid number for quantity.");
                    return null;
                } catch (IllegalArgumentException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Validation Failed", e.getMessage());
                    return null;
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Error", "An error occurred", "Failed to add item to cart: " + e.getMessage());
                    e.printStackTrace();
                    return null;
                }
            }
            return null;
        });

        Optional<Integer> result = dialog.showAndWait();

        if (result.isPresent()) {
            int desiredQuantity = result.get();

            PharmacyItem itemInInventory = null;
            for(PharmacyItem invItem : pharmacySystem.getInventory()){
                if(invItem.getId() == item.getId()){
                    itemInInventory = invItem;
                    break;
                }
            }

            if (itemInInventory != null && itemInInventory.getQuantity() >= desiredQuantity) {
                itemInInventory.setQuantity(itemInInventory.getQuantity() - desiredQuantity);

                PharmacyItem itemForCart = null;
                String type = itemInInventory.getType();

                 if ("Tablet".equals(type)) {
                    Tablet invTab = (Tablet) itemInInventory;
                    itemForCart = new Tablet(invTab.getName(), invTab.getManufacturer(), invTab.getDescription(), invTab.getPrice(), desiredQuantity, invTab.getDosage(), invTab.getExpirationDate(), invTab.getRequiresPrescription(), invTab.getConcentration(), invTab.getCount());
                 } else if ("Liquid".equals(type)) {
                    Liquid invLiq = (Liquid) itemInInventory;
                    itemForCart = new Liquid(invLiq.getName(), invLiq.getManufacturer(), invLiq.getDescription(), invLiq.getPrice(), desiredQuantity, invLiq.getDosage(), invLiq.getExpirationDate(), invLiq.getRequiresPrescription(), invLiq.getVolume());
                 } else if ("Injection".equals(type)) {
                    Injection invInj = (Injection) itemInInventory;
                    itemForCart = new Injection(invInj.getName(), invInj.getManufacturer(), invInj.getDescription(), invInj.getPrice(), desiredQuantity, invInj.getDosage(), invInj.getExpirationDate(), invInj.getRequiresPrescription(), invInj.getVolumePerDose(), invInj.getNeedleGauge());
                 } else if ("Gym Supplements".equals(type)) {
                    Gym_Supplements invGym = (Gym_Supplements) itemInInventory;
                    itemForCart = new Gym_Supplements(invGym.getName(), invGym.getManufacturer(), invGym.getDescription(), invGym.getPrice(), desiredQuantity, invGym.getDosage(), invGym.getExpirationDate(), invGym.getRequiresPrescription(), invGym.getserving(), invGym.getflavor());
                 } else if ("Bandages".equals(type)) {
                    Bandages invBand = (Bandages) itemInInventory;
                    itemForCart = new Bandages(invBand.getName(), invBand.getManufacturer(), invBand.getDescription(), invBand.getPrice(), desiredQuantity, invBand.getCategory(), invBand.getSize(), invBand.getMaterial(), invBand.getQuantityPerPack());
                 } else if ("Syringe".equals(type)) {
                    Syringe invSyr = (Syringe) itemInInventory;
                    itemForCart = new Syringe(invSyr.getName(), invSyr.getManufacturer(), invSyr.getDescription(), invSyr.getPrice(), desiredQuantity, invSyr.getCategory(), invSyr.getCapacity(), invSyr.getNeedleGauge());
                 }

                if (itemForCart != null) {
                    currentOrder.addItem(itemForCart);
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Item Added", desiredQuantity + " x '" + itemForCart.getName() + "' added to cart.");
                    refreshCustomerInventoryTable();
                    refreshCustomerCartTable();
                } else {
                     showAlert(Alert.AlertType.ERROR, "Error", "Item Copy Failed", "Could not create a copy of the item for the cart.");
                }
            } else {
                 showAlert(Alert.AlertType.ERROR, "Error", "Not Enough Stock", "Could not add item to cart. Not enough quantity available.");
            }
        } else {
            statusLabel.setText("Add to cart cancelled.");
        }
    }

    private void removeSelectedItemFromCart(PharmacyItem itemToRemove) {
         Optional<ButtonType> result = showAlertWithConfirmation("Confirm Removal", "Remove from Cart", "Are you sure you want to remove '" + itemToRemove.getName() + "' from your cart?");

        if (result.isPresent() && result.get() == ButtonType.OK) {
            List<PharmacyItem> cartList = currentOrder.getCart();
            int indexToRemove = -1;
            for (int i = 0; i < cartList.size(); i++) {
                if (cartList.get(i).getId() == itemToRemove.getId()) {
                    indexToRemove = i;
                    break;
                }
            }

            if (indexToRemove != -1) {
                PharmacyItem removedItem = cartList.remove(indexToRemove);
                System.out.println("Removed item from cart: " + removedItem.getName() + ". New cart size: " + cartList.size());

                PharmacyItem itemInInventory = null;
                for(PharmacyItem invItem : pharmacySystem.getInventory()){
                    if(invItem.getId() == removedItem.getId()){
                        itemInInventory = invItem;
                        break;
                    }
                }

                 if (itemInInventory != null) {
                    itemInInventory.setQuantity(itemInInventory.getQuantity() + removedItem.getQuantity());
                    System.out.println("Restored quantity for item in inventory: " + itemInInventory.getName() + ". New quantity: " + itemInInventory.getQuantity());
                 } else {
                      System.err.println("Warning: Item removed from cart but not found in inventory to restore quantity: " + removedItem.getName());
                 }

                showAlert(Alert.AlertType.INFORMATION, "Success", "Item Removed", "'" + removedItem.getName() + "' has been removed from your cart.");
                refreshCustomerCartTable();
                refreshCustomerInventoryTable();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Removal Failed", "Could not find '" + itemToRemove.getName() + "' in your cart list.");
            }
        }
    }

    private void showViewCartDialog() {
        refreshCustomerCartTable();
        statusLabel.setText("Cart display refreshed.");
    }

    private void showCheckoutDialog() {
        if (currentOrder.getCart().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cannot Checkout", "Cart Empty", "Please add items to your cart before checking out.");
            return;
        }

        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Checkout");
        dialog.setHeaderText("Complete your purchase");

        ButtonType checkoutButtonType = new ButtonType("Confirm Checkout", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(checkoutButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField customerNameField = new TextField(currentCustomer.getName());
        TextField customerAddressField = new TextField(currentCustomer.getAddress());
        TextField customerPhoneField = new TextField(currentCustomer.getPhone());
        TextField customerBalanceField = new TextField(String.valueOf(currentCustomer.getBalance()));
        customerBalanceField.setEditable(false);

        grid.add(new Label("Name:"), 0, 0); grid.add(customerNameField, 1, 0);
        grid.add(new Label("Address:"), 0, 1); grid.add(customerAddressField, 1, 1);
        grid.add(new Label("Phone (11 digits):"), 0, 2); grid.add(customerPhoneField, 1, 2);
        grid.add(new Label("Your Balance:"), 0, 3); grid.add(customerBalanceField, 1, 3);

        ComboBox<String> paymentMethodComboBox = new ComboBox<>();
        paymentMethodComboBox.getItems().addAll("Cash", "Credit");
        paymentMethodComboBox.setPromptText("Select Payment Method");
        grid.add(new Label("Payment Method:"), 0, 4); grid.add(paymentMethodComboBox, 1, 4);

        grid.add(new Label("Order Total:"), 0, 5);
        Label orderTotalDisplayLabel = new Label("$" + String.format("%.2f", currentOrder.calculateTotalAmount()));
        orderTotalDisplayLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        grid.add(orderTotalDisplayLabel, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == checkoutButtonType) {
                try {
                    String name = customerNameField.getText();
                    String address = customerAddressField.getText();
                    String phone = customerPhoneField.getText();
                    String paymentMethod = paymentMethodComboBox.getValue();

                     if (name.trim().isEmpty() || address.trim().isEmpty() || phone.trim().isEmpty()) {
                         throw new IllegalArgumentException("Name, Address, and Phone cannot be empty.");
                     }
                     if (phone.length() != 11 || !phone.matches("\\d+")) {
                         throw new IllegalArgumentException("Phone number must be exactly 11 digits and contain only digits.");
                     }
                    if (paymentMethod == null) {
                        throw new IllegalArgumentException("Please select a payment method.");
                    }

                    currentCustomer.setName(name);
                    currentCustomer.setAddress(address);
                    currentCustomer.setPhone(phone);

                    currentCustomer.getPayment().setPaymentMethod(paymentMethod);
                    currentCustomer.getPayment().setPaymentDate(new Date());

                    boolean success = currentCustomer.checkout(currentOrder);

                    if (success) {
                        currentCustomer.setBalance(currentCustomer.getBalance() - currentOrder.getTotalAmount());

                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        PrintStream ps = new PrintStream(baos);
                        PrintStream old = System.out;
                        System.setOut(ps);
                        currentCustomer.getPayment().generateReceipt(currentOrder);
                        System.out.flush();
                        System.setOut(old);
                        String receiptContent = baos.toString();

                        showReceiptDialog(receiptContent);

                        showAlert(Alert.AlertType.INFORMATION, "Checkout Success", "Items Purchased Successfully!", "Your balance is now: $" + String.format("%.2f", currentCustomer.getBalance()));

                        currentOrder = new Order();
                        refreshCustomerCartTable();
                        refreshCustomerInventoryTable();

                        return true;

                    } else {
                        showAlert(Alert.AlertType.WARNING, "Checkout Failed", "Insufficient Balance", "Your balance is not enough to cover the order total.");
                        return false;
                    }

                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Invalid Number Format", "Please ensure balance is a valid number.");
                    return false;
                } catch (IllegalArgumentException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Validation Failed", e.getMessage());
                    return false;
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Error", "An error occurred", "Failed to complete checkout: " + e.getMessage());
                    e.printStackTrace();
                    return false;
                }
            }
            return false;
        });

        dialog.showAndWait();
        statusLabel.setText("Checkout dialog closed.");
    }

    private void showReceiptDialog(String receiptContent) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Receipt");
        dialog.setHeaderText("Your Purchase Receipt");

        TextArea receiptArea = new TextArea(receiptContent);
        receiptArea.setEditable(false);
        receiptArea.setPrefSize(400, 300);

        dialog.getDialogPane().setContent(receiptArea);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        dialog.showAndWait();
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private Optional<ButtonType> showAlertWithConfirmation(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
