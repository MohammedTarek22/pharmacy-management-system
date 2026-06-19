package Main;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        // Create a future expiration date
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, 6); // 6 months from now
        Date futureDate = cal.getTime();

        // Dummy Liquid
        Liquid dummyLiquid = new Liquid(
                "Cough Syrup",             // name
                "HealthCorp",              // manufacturer
                "Relief for cough",        // description
                9.99,                      // price
                10,                        // quantity
                5.0,                       // dosage (ml per use)
                futureDate,                // expirationDate
                false,                     // requiresPrescription
                100.0                      // volume in ml
        );

        // Dummy Tablet
        Tablet dummyTablet = new Tablet(
                "PainKiller",              // name
                "PharmaMax",               // manufacturer
                "Pain relief tablet",      // description
                5.49,                      // price
                20,                        // quantity
                500.0,                     // dosage in mg
                futureDate,                // expirationDate
                true,                      // requiresPrescription
                500,                       // concentration in mg
                30                         // count in pack
        );

        // Dummy Bandages
        Bandages dummyBandages = new Bandages(
                "Elastic Bandage",         // name
                "MediWrap",                // manufacturer
                "Stretchable bandage",     // description
                3.99,                      // price
                15,                        // quantity
                "Wound Care",              // category
                "Medium",                  // size-
                "Cotton",                  // material
                10                         // quantityPerPack
        );

        // Dummy Gym Supplements (NEW)
        Gym_Supplements dummyGymSupplements = new Gym_Supplements(
                "Whey Protein",            // name
                "MuscleFuel Inc.",         // manufacturer
                "High quality protein powder", // description
                29.99,                     // price
                50,                        // quantity
                30.0,                      // dosage (grams per scoop)
                futureDate,                // expirationDate
                false,                     // requiresPrescription
                25,                        // serving size (grams)
                "Vanilla"                  // flavor
        );


        PharmacyManagementSystem p = new PharmacyManagementSystem();
        Customer customer = new Customer();

        p.addItem(dummyLiquid);
        p.addItem(dummyTablet);
        p.addItem(dummyBandages);
        p.addItem(dummyGymSupplements); // Add the new dummy item

        while (true) {
            int userInput;
            System.out.println("Welcome to our Pharmacy");//HOME PAGE
            Scanner scanner = new Scanner(System.in); // Creates a new Scanner in a loop - better to reuse
            userInput = takeInputInt("Please specify your role", "Admin", "Customer");

            //Admin Page
            if (userInput == 1) {
                while (true) {
                    //Admin Page Actions Menu
                    // Added "Gym Supplements" as an option for adding items
                    userInput = takeInputInt("Please specify the action you would like to perform", "Add Item", "Remove Item", "Update Item", "View Item by Name", "View Inventory");
                    if (userInput == 1) {
                        // Added "Gym Supplements" as a type to add
                        userInput = takeInputInt("Specify the type of Item:", "Tablet", "Liquid", "Injection", "Bandages", "Syringe", "Gym Supplements");
                        if (userInput == 1) {
                            Tablet tablet = new Tablet();
                            takeInputTablet(tablet);
                            p.addItem(tablet);
                            p.viewInventory();
                        } else if (userInput == 2) {
                            Liquid liquid = new Liquid();
                            takeInputLiquid(liquid);
                            p.addItem(liquid);
                            p.viewInventory();
                        } else if (userInput == 3) {
                            Injection injection = new Injection();
                            takeInputInjection(injection);
                            p.addItem(injection);
                            p.viewInventory();
                        } else if (userInput == 4) {
                            Bandages bandages = new Bandages();
                            takeInputBandages(bandages);
                            p.addItem(bandages);
                            p.viewInventory();
                        } else if (userInput == 5) {
                            Syringe syringe = new Syringe();
                            takeInputSyringe(syringe);
                            p.addItem(syringe);
                            p.viewInventory();
                        } else if (userInput == 6) { // Handle Gym Supplements
                            Gym_Supplements gymSupplements = new Gym_Supplements();
                            takeInputGymSupplements(gymSupplements); // Call the new helper method
                            p.addItem(gymSupplements);
                            p.viewInventory();
                        }
                    }
                    //Remove item by name
                    else if (userInput == 2) {
                        System.out.println("Please enter item name to be removed: ");
                        // Scanner needs to consume the newline character left by nextInt() from takeInputInt
                         scanner.nextLine(); // Consume the newline

                        while (true) {
                            try {
                                String name = scanner.nextLine();
                                PharmacyItem itemToRemove = p.getItemByName(name); // Get the item object
                                if (itemToRemove == null) {
                                    throw new NullPointerException(); // Item not found
                                }
                                p.removeItem(itemToRemove); // Remove the item
                                System.out.println("Item '" + name + "' removed successfully.");
                                break; // Exit loop on success

                            } catch (NullPointerException e) {
                                System.out.println("Item doesn't exist. Please enter a valid name.");
                            } catch (Exception e) { // Catch any other potential issues during removal
                                System.out.println("An error occurred while removing the item: " + e.getMessage());
                            }
                        }
                    }
                    //Update item
                    else if (userInput == 3) {
                        System.out.println("Please enter item name to be updated:");
                        // Scanner needs to consume the newline character left by nextInt() from takeInputInt
                        scanner.nextLine(); // Consume the newline

                        String nname;
                        PharmacyItem itemToUpdate = null; // Hold the item found

                        while (true) {
                            try {
                                String name = scanner.nextLine();
                                itemToUpdate = p.getItemByName(name); // Find the item
                                nname = name; // Store the valid name

                                if (itemToUpdate == null) {
                                    throw new NullPointerException(); // Item not found
                                }
                                System.out.println("Current Info:");
                                itemToUpdate.displayInfo(); // Display current info
                                break; // Exit loop on success

                            } catch (NullPointerException e) {
                                System.out.println("Item doesn't exist. Please enter a valid name.");
                            } catch (Exception e) { // Catch any other potential issues
                                System.out.println("An error occurred: " + e.getMessage());
                            }
                        }

                        // Determine the actual type and call appropriate update helpers
                        if (itemToUpdate != null) { // Ensure item was found
                            String Type = itemToUpdate.getClass().getSimpleName();

                            if (Type.equals("Tablet")) { // Use .equals() for String comparison
                                Tablet pi = (Tablet) itemToUpdate;
                                while (true) {
                                    userInput = takeInputInt("Please specify the property you would like to Update", "Name", "Manufacturer", "Description", "Quantity", "Price", "Dosage", "Expiration Date", "Requires Prescription", "Concentration", "Count");
                                    switch (userInput) {
                                        case 1: takeName(pi); break;
                                        case 2: takeManufacturer(pi); break;
                                        case 3: takeDescription(pi); break;
                                        case 4: takeQuantity(pi); break;
                                        case 5: takePrice(pi); break;
                                        case 6: takeDosage(pi); break;
                                        case 7: takeDate(pi); break;
                                        case 8: takeRequiresPrescription(pi); break;
                                        case 9: takeConcentration(pi); break;
                                        case 10: takeCount(pi); break;
                                        case 11: break; // Back option
                                    }
                                    if (userInput == 11) break;
                                }
                            } else if (Type.equals("Liquid")) { // Use .equals()
                                Liquid pi = (Liquid) itemToUpdate;
                                while (true) {
                                    userInput = takeInputInt("Please specify the property you would like to Update", "Name", "Manufacturer", "Description", "Quantity", "Price", "Dosage", "Expiration Date", "Requires Prescription", "Volume");
                                    switch (userInput) {
                                        case 1: takeName(pi); break;
                                        case 2: takeManufacturer(pi); break;
                                        case 3: takeDescription(pi); break;
                                        case 4: takeQuantity(pi); break;
                                        case 5: takePrice(pi); break;
                                        case 6: takeDosage(pi); break;
                                        case 7: takeDate(pi); break;
                                        case 8: takeRequiresPrescription(pi); break;
                                        case 9: takeVolume(pi); break;
                                        case 10: break; // Back option
                                    }
                                    if (userInput == 10) break;
                                }
                            } else if (Type.equals("Injection")) { // Use .equals()
                                Injection pi = (Injection) itemToUpdate;
                                while (true) {
                                    userInput = takeInputInt("Please specify the property you would like to Update", "Name", "Manufacturer", "Description", "Quantity", "Price", "Dosage", "Expiration Date", "Requires Prescription", "Volume per Dosage", "Needle Gauge");
                                    switch (userInput) {
                                        case 1: takeName(pi); break;
                                        case 2: takeManufacturer(pi); break;
                                        case 3: takeDescription(pi); break;
                                        case 4: takeQuantity(pi); break;
                                        case 5: takePrice(pi); break;
                                        case 6: takeDosage(pi); break;
                                        case 7: takeDate(pi); break;
                                        case 8: takeRequiresPrescription(pi); break;
                                        case 9: takeVolumePerDose(pi); break;
                                        case 10: takeNeedleGauge(pi); break;
                                        case 11: break; // Back option
                                    }
                                    if (userInput == 11) break;
                                }
                            } else if (Type.equals("Bandages")) { // Use .equals()
                                Bandages pi = (Bandages) itemToUpdate;
                                while (true) {
                                    userInput = takeInputInt("Please specify the property you would like to Update", "Name", "Manufacturer", "Description", "Quantity", "Price", "Category", "Size", "Material", "Quantity per Pack");
                                    switch (userInput) {
                                        case 1: takeName(pi); break;
                                        case 2: takeManufacturer(pi); break;
                                        case 3: takeDescription(pi); break;
                                        case 4: takeQuantity(pi); break;
                                        case 5: takePrice(pi); break;
                                        case 6: takeCategory(pi); break;
                                        case 7: takeSize(pi); break;
                                        case 8: takeMaterial(pi); break; // Corrected call
                                        case 9: takeQuantityPerPack(pi); break;
                                        case 10: break; // Back option
                                    }
                                    if (userInput == 10) break;
                                }
                            } else if (Type.equals("Syringe")) { // Use .equals()
                                Syringe pi = (Syringe) itemToUpdate;
                                while (true) {
                                    userInput = takeInputInt("Please specify the property you would like to Update", "Name", "Manufacturer", "Description", "Quantity", "Price", "Category", "Needle Gauge", "Capacity");
                                    switch (userInput) {
                                        case 1: takeName(pi); break;
                                        case 2: takeManufacturer(pi); break;
                                        case 3: takeDescription(pi); break;
                                        case 4: takeQuantity(pi); break;
                                        case 5: takePrice(pi); break;
                                        case 6: takeCategory(pi); break;
                                        case 7: takeNeedleGauge(pi); break; // Corrected call
                                        case 8: takeCapacity(pi); break; // Corrected call
                                        case 9: break; // Back option
                                    }
                                    if (userInput == 9) break;
                                }
                            } else if (Type.equals("Gym_Supplements")) { // Handle Gym Supplements update (NEW)
                                Gym_Supplements pi = (Gym_Supplements) itemToUpdate;
                                while (true) {
                                    userInput = takeInputInt("Please specify the property you would like to Update", "Name", "Manufacturer", "Description", "Quantity", "Price", "Dosage", "Expiration Date", "Requires Prescription", "Serving", "Flavor"); // Added Serving and Flavor
                                    switch (userInput) {
                                        case 1: takeName(pi); break;
                                        case 2: takeManufacturer(pi); break;
                                        case 3: takeDescription(pi); break;
                                        case 4: takeQuantity(pi); break;
                                        case 5: takePrice(pi); break;
                                        case 6: takeDosage(pi); break;
                                        case 7: takeDate(pi); break;
                                        case 8: takeRequiresPrescription(pi); break;
                                        case 9: takeServing(pi); break; // Call new helper
                                        case 10: takeFlavor(pi); break; // Call new helper
                                        case 11: break; // Back option
                                    }
                                    if (userInput == 11) break;
                                }
                            }
                             // Note: The p.updateItem(itemToUpdate) call is not needed here
                             // because we are modifying the object reference already in the list.
                             // If you used the alternative updateItem method (finding by ID and replacing),
                             // you would call p.updateItem(itemToUpdate) here.
                        }
                    }
                    //View Item by name
                    else if (userInput == 4) {
                        System.out.println("Please enter item name to be viewed: ");
                        // Scanner needs to consume the newline character left by nextInt() from takeInputInt
                        scanner.nextLine(); // Consume the newline

                        while (true) {
                            try {
                                String name = scanner.nextLine();
                                PharmacyItem itemToView = p.getItemByName(name); // Get the item object
                                if (itemToView == null) {
                                    throw new NullPointerException(); // Item not found
                                }
                                itemToView.displayInfo(); // Display info
                                break; // Exit loop on success

                            } catch (NullPointerException e) {
                                System.out.println("Item doesn't exist. Please enter a valid name.");
                            } catch (Exception e) { // Catch any other potential issues
                                System.out.println("An error occurred: " + e.getMessage());
                            }
                        }

                    }
                    //View Inventory
                    else if (userInput == 5) {
                        if (p.getInventory().isEmpty())
                            System.out.println("There are no items in your inventory.");
                        else
                            p.viewInventory();
                    }
                    //Exit - to Home Page
                    else if (userInput == 6) {
                        break;
                    }
                }
            }
            //Customer Page
            else if (userInput == 2) {
                System.out.println("Customer Page ");
                Order order = new Order(); // Create a new Order for this customer session
                while (true) {
                    p.viewInventory();
                    userInput = takeInputInt("Please Specify the Action", "Add to Cart", "Remove from Cart", "View Cart", "Checkout");

                    //Add to Cart
                    if(userInput == 1){
                        System.out.println("Please enter item name to be purchased: ");
                        // Scanner needs to consume the newline character left by nextInt() from takeInputInt
                        scanner.nextLine(); // Consume the newline

                        String nname;
                        PharmacyItem itemFromInventory = null; // Hold the item found in inventory

                        while (true) {
                            try {
                                String name = scanner.nextLine();
                                itemFromInventory = p.getItemByName(name); // Find the item in inventory
                                nname = name;

                                if (itemFromInventory == null) {
                                    throw new NullPointerException(); // Item not found
                                }
                                System.out.println("Item Info:");
                                itemFromInventory.displayInfo(); // Display item info
                                break; // Exit loop on success

                            } catch (NullPointerException e) {
                                System.out.println("Item doesn't exist in inventory. Please enter a valid name.");
                            } catch (Exception e) { // Catch any other potential issues
                                System.out.println("An error occurred: " + e.getMessage());
                            }
                        }

                        System.out.println("Please enter quantity: ");
                        int qquantity = 0; // Initialize quantity

                        while (true) {
                            try {
                                qquantity = scanner.nextInt(); // Read quantity
                                // Check if quantity is positive and available
                                if (qquantity > 0 && itemFromInventory.checkAvailibility() && itemFromInventory.getQuantity() >= qquantity)
                                    break;
                                else
                                    throw new IllegalArgumentException("Invalid quantity or not enough stock.");

                            } catch (InputMismatchException e) {
                                System.out.println("Invalid input. Please enter a valid number for quantity.");
                                scanner.next(); // Consume the invalid input
                            } catch (IllegalArgumentException e) {
                                System.out.println("Invalid quantity: " + e.getMessage() + " Only " + itemFromInventory.getQuantity() + " in stock.");
                            }
                        }
                         // Consume the newline character left by nextInt()
                         scanner.nextLine();

                        // Handle Prescription requirement and add to cart
                        // Check the type of the item retrieved from inventory
                        String itemType = itemFromInventory.getClass().getSimpleName();

                        if (itemFromInventory instanceof Medication) { // Check if it's a Medication or subclass
                            Medication medicationItem = (Medication) itemFromInventory; // Cast to Medication

                            if (medicationItem.getRequiresPrescription()) {
                                Prescription pres = new Prescription();
                                takePrescription(pres); // Get prescription details
                                if (pres.isExpired()) {
                                    System.out.println("Prescription is Expired. Cannot add to cart.");
                                } else {
                                    // Decrease inventory quantity
                                    medicationItem.setQuantity(medicationItem.getQuantity() - qquantity);
                                    // Create a deep copy for the cart item
                                    PharmacyItem itemForCart = medicationItem.deepCopy(); // Use deepCopy from Medication or its subclasses
                                    itemForCart.setQuantity(qquantity); // Set quantity for the item in the cart
                                    order.addItem(itemForCart); // Add to the customer's order
                                    System.out.println("Item added to cart.");
                                }
                            } else { // No prescription required
                                // Decrease inventory quantity
                                medicationItem.setQuantity(medicationItem.getQuantity() - qquantity);
                                // Create a deep copy for the cart item
                                PharmacyItem itemForCart = medicationItem.deepCopy(); // Use deepCopy
                                itemForCart.setQuantity(qquantity); // Set quantity for the item in the cart
                                order.addItem(itemForCart); // Add to the customer's order
                                System.out.println("Item added to cart.");
                            }
                        } else if (itemFromInventory instanceof MedicalSupply) { // Check if it's a MedicalSupply or subclass
                             MedicalSupply medicalSupplyItem = (MedicalSupply) itemFromInventory; // Cast to MedicalSupply
                             // Decrease inventory quantity
                             medicalSupplyItem.setQuantity(medicalSupplyItem.getQuantity() - qquantity);
                             // Create a deep copy for the cart item
                             PharmacyItem itemForCart = medicalSupplyItem.deepCopy(); // Use deepCopy
                             itemForCart.setQuantity(qquantity); // Set quantity for the item in the cart
                             order.addItem(itemForCart); // Add to the customer's order
                             System.out.println("Item added to cart.");
                        } else {
                            System.out.println("Unknown item type. Cannot add to cart.");
                        }
                    }
                    //Remove from Cart
                    else if (userInput == 2) {
                        if (order.getCart().isEmpty())
                            System.out.println("There are no items in your cart.");
                        else {
                            System.out.println("Cart:");
                            order.viewCart();
                            System.out.println("Please enter item name to be removed:");
                            // Scanner needs to consume the newline character left by nextInt() from takeInputInt
                            scanner.nextLine(); // Consume the newline

                            while (true) {
                                try {
                                    String name = scanner.nextLine();
                                    PharmacyItem itemInCart = order.getItemByName(name); // Find item in cart
                                    if (itemInCart == null) {
                                        throw new NullPointerException(); // Item not found in cart
                                    }

                                    // Find the corresponding item in the inventory to update its quantity
                                    PharmacyItem itemInInventory = p.getItemByName(name);
                                    if (itemInInventory != null) {
                                         // Add the quantity back to inventory
                                        itemInInventory.setQuantity(itemInInventory.getQuantity() + itemInCart.getQuantity());
                                    } else {
                                        // This case should ideally not happen if items are added from inventory,
                                        // but handles potential inconsistencies.
                                        System.out.println("Warning: Corresponding item not found in inventory to restore quantity.");
                                    }

                                    order.removeItem(itemInCart); // Remove from cart
                                    System.out.println("Item '" + name + "' removed from cart.");
                                    break; // Exit loop on success

                                } catch (NullPointerException e) {
                                    System.out.println("Item doesn't exist in your cart. Please enter a valid name.");
                                } catch (Exception e) { // Catch any other potential issues
                                    System.out.println("An error occurred while removing the item from cart: " + e.getMessage());
                                }
                            }
                        }
                    }
                    //View Cart
                    else if (userInput == 3) {
                        if(order.getCart().isEmpty())
                            System.out.println("There are no items in your cart.");
                        else {
                            System.out.println("Cart: ");
                            order.viewCart();
                            System.out.println("Cart Total: " + order.calculateTotalAmount()); // Display cart total
                        }
                    }
                    //Proceed to checkout
                    else if (userInput == 4) {
                        if (order.getCart().isEmpty()) {
                            System.out.println("Your cart is empty. Cannot checkout.");
                            continue; // Go back to customer menu
                        }
                        takeCustomerName(customer);
                        takeCustomerPhone(customer);
                        takeCustomerAddress(customer);
                        takeCustomerBalance(customer);
                        takePaymentMethod(customer);
                        customer.getPayment().setPaymentDate(new Date()); // Set payment date to now

                        // Recalculate total amount just before checkout to be sure
                        order.calculateTotalAmount();

                        if(customer.checkout(order)) {
                            System.out.println("INVOICE:");
                            customer.getPayment().generateReceipt(order);
                            System.out.println("Items Purchased successfully.");
                            customer.setBalance(customer.getBalance()-order.getTotalAmount());
                            System.out.println("Current Balance: " + customer.getBalance());

                            // Add the order to the customer's order history (Optional, requires customer to have a List<Order>)
                            // customer.addOrder(order); // Assuming you add this method to Customer

                        } else {
                            System.out.println("Not enough balance. Checkout failed.");
                             // If checkout fails, you might want to restore item quantities in inventory
                             // This would require iterating through the order's cart and adding quantities back.
                             // For simplicity in this example, we'll leave them deducted, assuming a real system
                             // would handle transactions/rollbacks more robustly.
                        }
                        userInput=takeInputInt("Thanks for your visit","Homepage");
                        if(userInput == 1) break; // Go back to Homepage
                        else {
                            System.out.println("Thanks for using our Application!");
                            return; // Exit program
                        }
                    }
                    //Exit Customer Menu
                    else if (userInput == 5) {
                        break; // Exit Customer actions loop
                    }
                }
            }
            //Exit App
            else if (userInput == 3) {
                break; // Exit the main application loop
            }
        }
        System.out.println("Thanks for using our Application!");
    }

    // --- Helper Input Methods ---

    // Reused Scanner - create one instance and pass it around or use a static instance
    // For simplicity in this example, we'll keep creating them, but be aware this is inefficient.
    // A better approach is: static Scanner scanner = new Scanner(System.in);
    // and pass 'scanner' to methods or use the static instance directly.

    static void takeCustomerName(Customer c) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter your name: ");
        while (true) {
            try {
                String name = scanner.nextLine();
                if (name == null || name.trim().isEmpty()) { // Basic validation for empty name
                    throw new IllegalArgumentException("Name cannot be empty.");
                }
                c.setName(name);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) { // Catch other potential issues
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeCustomerAddress(Customer c) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter your address : ");
        while (true) {
            try {
                String address = scanner.nextLine();
                 if (address == null || address.trim().isEmpty()) { // Basic validation for empty address
                    throw new IllegalArgumentException("Address cannot be empty.");
                }
                c.setAddress(address);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeCustomerPhone(Customer c) {
        Scanner scanner = new Scanner(System.in);
        String phoneNumber;
        while (true) {
            try {
                System.out.print("Please enter your phone number (11 digits): ");
                phoneNumber = scanner.nextLine(); // Read as line to handle potential extra characters

                // Basic validation: check length and if all characters are digits
                if (phoneNumber.length() != 11) {
                    throw new IllegalArgumentException("Phone number must be exactly 11 digits.");
                }
                for (char ch : phoneNumber.toCharArray()) {
                    if (!Character.isDigit(ch)) {
                        throw new IllegalArgumentException("Phone number must contain only digits.");
                    }
                }

                c.setPhone(phoneNumber);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid phone number: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeCustomerBalance(Customer c) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter your balance: ");
        while (true) {
            try {
                double balance = scanner.nextDouble();
                 if (balance < 0) { // Balance should not be negative
                     throw new IllegalArgumentException("Balance cannot be negative.");
                 }
                c.setBalance(balance);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for balance.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid balance: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takePaymentMethod(Customer c) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter your payment method (cash or credit): ");
        while (true) {
            try {
                String method = scanner.nextLine();
                if (method.equalsIgnoreCase("cash") || method.equalsIgnoreCase("credit")) { // Use equalsIgnoreCase
                    c.getPayment().setPaymentMethod(method);
                    break;
                } else {
                    throw new IllegalArgumentException("Payment method must be 'cash' or 'credit'.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeName(PharmacyItem item) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter item name: ");
        while (true) {
            try {
                String name = scanner.nextLine();
                 if (name == null || name.trim().isEmpty()) {
                     throw new IllegalArgumentException("Name cannot be empty.");
                 }
                item.setName(name);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeManufacturer(PharmacyItem item) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter manufacturer: ");
        while (true) {
            try {
                String manufacturer = scanner.nextLine();
                 if (manufacturer == null || manufacturer.trim().isEmpty()) {
                     throw new IllegalArgumentException("Manufacturer cannot be empty.");
                 }
                item.setManufacturer(manufacturer);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeDescription(PharmacyItem item) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter Description: ");
        while (true) {
            try {
                String description = scanner.nextLine();
                 if (description == null || description.trim().isEmpty()) {
                     throw new IllegalArgumentException("Description cannot be empty.");
                 }
                item.setDescription(description);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takePrice(PharmacyItem item) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter price: ");
        while (true) {
            try {
                double price = scanner.nextDouble();
                 if (price < 0) { // Price should not be negative
                     throw new IllegalArgumentException("Price cannot be negative.");
                 }
                item.setPrice(price);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for price.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid price: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeQuantity(PharmacyItem item) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter quantity: ");
        while (true) {
            try {
                int quantity = scanner.nextInt();
                 if (quantity < 0) { // Quantity should not be negative
                     throw new IllegalArgumentException("Quantity cannot be negative.");
                 }
                item.setQuantity(quantity);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer for quantity.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid quantity: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for basic PharmacyItem properties
    static void takePharmacyItem(PharmacyItem item){
        takeName(item);
        takeManufacturer(item);
        takeDescription(item);
        takePrice(item);
        takeQuantity(item);
    }

    // --- Medication Specific Input Methods ---

    static void takeDosage(Medication m) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter dosage: ");
        while (true) {
            try {
                double dosage = scanner.nextDouble();
                 if (dosage <= 0) { // Dosage should be positive
                     throw new IllegalArgumentException("Dosage must be positive.");
                 }
                m.setDosage(dosage);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for dosage.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid dosage: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeDate(Medication m) {
        Scanner scanner = new Scanner(System.in);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yy"); // Define the expected date format
        dateFormat.setLenient(false); // Make date parsing strict

        System.out.println("Please enter Expiration Date (DD/MM/YY): ");
        while (true) {
            try {
                String dateString = scanner.nextLine(); // Read the date as a String
                Date expirationDate = dateFormat.parse(dateString); // Parse the String to a Date object

                // Optional: Add check if expiration date is in the past
                // if (expirationDate.before(new Date())) {
                //     throw new IllegalArgumentException("Expiration date cannot be in the past.");
                // }

                m.setExpirationDate(expirationDate);
                break;
            } catch (ParseException e) {
                System.out.println("Invalid date format. Please enter the date in DD/MM/YY format.");
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid date: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeRequiresPrescription(Medication m) {
        Scanner scanner = new Scanner(System.in);
        // Corrected prompt to match boolean input expectation
        System.out.println("Does this medication require a prescription? (true/false): ");
        while (true) {
            try {
                boolean req = scanner.nextBoolean();
                m.setRequiresPrescription(req);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter 'true' or 'false'.");
                scanner.next(); // Consume the invalid input
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for Medication properties
    static void takeMedication(Medication m) {
        takePharmacyItem(m);
        takeDosage(m);
        takeDate(m);
        takeRequiresPrescription(m);
    }

    // --- Specific Medication Subclass Input Methods ---

    static void takeConcentration(Tablet t) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter concentration: ");
        while (true) {
            try {
                int conc = scanner.nextInt();
                 if (conc <= 0) { // Concentration should be positive
                     throw new IllegalArgumentException("Concentration must be positive.");
                 }
                t.setConcentration(conc);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer for concentration.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid concentration: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeCount(Tablet t) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter count (tablets per pack): ");
        while (true) {
            try {
                int count = scanner.nextInt();
                 if (count <= 0) { // Count should be positive
                     throw new IllegalArgumentException("Count must be positive.");
                 }
                t.setCount(count);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer for count.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid count: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for Tablet properties
    static void takeInputTablet(Tablet t) {
        takeMedication(t);
        takeConcentration(t);
        takeCount(t);
    }

    static void takeVolumePerDose(Injection i) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter Volume per Dose: ");
        while (true) {
            try {
                double vol = scanner.nextDouble();
                 if (vol <= 0) { // Volume per dose should be positive
                     throw new IllegalArgumentException("Volume per dose must be positive.");
                 }
                i.setVolumePerDose(vol);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for volume.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid volume: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeNeedleGauge(Injection i) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter Needle Gauge: ");
        while (true) {
            try {
                double needle = scanner.nextDouble();
                 if (needle <= 0) { // Needle gauge should be positive
                     throw new IllegalArgumentException("Needle gauge must be positive.");
                 }
                i.setNeedleGauge(needle);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for Needle Gauge.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid needle gauge: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for Injection properties
    static void takeInputInjection(Injection i) {
        takeMedication(i);
        takeVolumePerDose(i);
        takeNeedleGauge(i);
    }


    static void takeVolume(Liquid l) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter Volume: ");
        while (true) {
            try {
                double vol = scanner.nextDouble();
                 if (vol <= 0) { // Volume should be positive
                     throw new IllegalArgumentException("Volume must be positive.");
                 }
                l.setVolume(vol);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for volume.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid volume: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for Liquid properties
    static void takeInputLiquid(Liquid l) {
        takeMedication(l);
        takeVolume(l);
    }

    // --- Gym Supplements Specific Input Methods (NEW) ---

    static void takeServing(Gym_Supplements gs) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter serving size (grams): ");
        while (true) {
            try {
                int serving = scanner.nextInt();
                 if (serving <= 0) { // Serving size should be positive
                     throw new IllegalArgumentException("Serving size must be positive.");
                 }
                gs.setserving(serving); // Note: Method name has lowercase 's'
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer for serving size.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid serving size: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeFlavor(Gym_Supplements gs) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter flavor: ");
        while (true) {
            try {
                String flavor = scanner.nextLine();
                 if (flavor == null || flavor.trim().isEmpty()) {
                     throw new IllegalArgumentException("Flavor cannot be empty.");
                 }
                gs.setflavor(flavor); // Note: Method name has lowercase 'f'
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for Gym Supplements properties (NEW)
    static void takeInputGymSupplements(Gym_Supplements gs) {
        takeMedication(gs); // Gym Supplements extends Medication
        takeServing(gs);
        takeFlavor(gs);
    }


    // --- Medical Supply Specific Input Methods ---

    static void takeCategory(MedicalSupply m) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter category: ");
        while (true) {
            try {
                String cat = scanner.nextLine();
                 if (cat == null || cat.trim().isEmpty()) {
                     throw new IllegalArgumentException("Category cannot be empty.");
                 }
                m.setCategory(cat);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for MedicalSupply properties
    static void takeMedicalSupply(MedicalSupply m) {
        takePharmacyItem(m);
        takeCategory(m);
    }

    // --- Specific MedicalSupply Subclass Input Methods ---

    static void takeSize(Bandages b) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter size: ");
        while (true) {
            try {
                String size = scanner.nextLine();
                 if (size == null || size.trim().isEmpty()) {
                     throw new IllegalArgumentException("Size cannot be empty.");
                 }
                b.setSize(size);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeMaterial(Bandages b) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter material: ");
        while (true) {
            try {
                String mat = scanner.nextLine();
                 if (mat == null || mat.trim().isEmpty()) {
                     throw new IllegalArgumentException("Material cannot be empty.");
                 }
                b.setMaterial(mat); // Corrected from b.setSize(mat)
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    static void takeQuantityPerPack(Bandages b) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter Quantity per Pack: ");
        while (true) {
            try {
                int q = scanner.nextInt();
                 if (q <= 0) { // Quantity per pack should be positive
                     throw new IllegalArgumentException("Quantity per pack must be positive.");
                 }
                b.setQuantityPerPack(q);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer for Quantity.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid quantity per pack: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for Bandages properties
    static void takeInputBandages(Bandages b) {
        takeMedicalSupply(b);
        takeSize(b);
        takeMaterial(b);
        takeQuantityPerPack(b);
    }

    static void takeCapacity(Syringe s) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter capacity: ");
        while (true) {
            try {
                double cap = scanner.nextDouble();
                 if (cap <= 0) { // Capacity should be positive
                     throw new IllegalArgumentException("Capacity must be positive.");
                 }
                s.setCapacity(cap);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for capacity.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid capacity: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Note: Overloaded method name with takeNeedleGauge(Injection i)
    static void takeNeedleGauge(Syringe s) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter Needle Gauge: ");
        while (true) {
            try {
                double needle = scanner.nextDouble();
                 if (needle <= 0) { // Needle gauge should be positive
                     throw new IllegalArgumentException("Needle gauge must be positive.");
                 }
                s.setNeedleGauge(needle);
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number for Needle Gauge.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid needle gauge: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // Composite helper for Syringe properties
    static void takeInputSyringe(Syringe s) {
        takeMedicalSupply(s);
        takeCapacity(s);
        takeNeedleGauge(s); // Calls the Syringe specific takeNeedleGauge
    }

    // --- Prescription Input Method ---

    static void takePrescription(Prescription p) {
        Scanner scanner = new Scanner(System.in);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yy"); // Define the expected date format
        dateFormat.setLenient(false); // Make date parsing strict

        System.out.println("Please enter Prescription Date (DD/MM/YY): ");
        while (true) {
            try {
                String dateString = scanner.nextLine(); // Read the date as a String
                Date d = dateFormat.parse(dateString); // Parse the String to a Date object

                // Optional: Add check if prescription date is too old based on isExpired logic (20 days)
                Calendar twentyDaysAgo = Calendar.getInstance();
                twentyDaysAgo.add(Calendar.DAY_OF_YEAR, -21); // Check if date is more than 20 days ago

                if (d.before(twentyDaysAgo.getTime())) {
                     throw new IllegalArgumentException("Prescription date is too old (more than 20 days).");
                }


                p.setDate(d);
                break;

            } catch (ParseException e) {
                System.out.println("Invalid date format. Please enter the date in DD/MM/YY format.");
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid date: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }

        System.out.println("Please Enter Doctor Name:");
        while (true) {
            try {
                String docName = scanner.nextLine();
                 if (docName == null || docName.trim().isEmpty()) {
                     throw new IllegalArgumentException("Doctor name cannot be empty.");
                 }
                p.setDoctorName(docName);
                break;
            } catch (IllegalArgumentException e) {
                 System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                 System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    // --- Menu Input Methods (Overloaded) ---

    // Handles 2 options + Exit
    static int takeInputInt(String arg1, String arg2) {
        int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2.Exit");
            try {
                userInput = scanner.nextInt();
                if (userInput >= 1 && userInput <= 2) {
                    System.out.println("You entered: " + userInput);
                    return userInput; // Return valid input and exit method
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter 1 or 2.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next(); // Consume the invalid input
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // Handles 3 options + Exit
    static int takeInputInt(String arg1, String arg2, String arg3) {
        int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2." + arg3
                    + "\n3.Exit");
            try {
                userInput = scanner.nextInt();
                 if (userInput >= 1 && userInput <= 3) {
                    System.out.println("You entered: " + userInput);
                    return userInput;
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter 1, 2, or 3.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // Handles 4 options + Back
    static int takeInputInt(String arg1, String arg2, String arg3, String arg4, String arg5) {
         int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2." + arg3
                    + "\n3." + arg4
                    + "\n4." + arg5
                    + "\n5.Back"); // Option 5 is Back
            try {
                userInput = scanner.nextInt();
                 if (userInput >= 1 && userInput <= 5) {
                    System.out.println("You entered: " + userInput);
                    return userInput;
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter a number from 1 to 5.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }


    // Handles 5 options + Back (Used for Admin Main Menu)
    static int takeInputInt(String arg1, String arg2, String arg3, String arg4, String arg5, String arg6) {
        int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2." + arg3
                    + "\n3." + arg4
                    + "\n4." + arg5
                    + "\n5." + arg6
                    + "\n6.Back"); // Option 6 is Back
            try {
                userInput = scanner.nextInt();
                if (userInput >= 1 && userInput <= 6) {
                    System.out.println("You entered: " + userInput);
                    return userInput;
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter a number from 1 to 6.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // Handles 6 options + Back (Used for Add Item type menu - now includes Gym Supplements)
     static int takeInputInt(String arg1, String arg2, String arg3, String arg4, String arg5, String arg6, String arg7) {
        int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2." + arg3
                    + "\n3." + arg4
                    + "\n4." + arg5
                    + "\n5." + arg6
                    + "\n6." + arg7
                    + "\n7.Back"); // Option 7 is Back
            try {
                userInput = scanner.nextInt();
                if (userInput >= 1 && userInput <= 7) {
                    System.out.println("You entered: " + userInput);
                    return userInput;
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter a number from 1 to 7.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }


    // Handles 8 options + Back (Used for Syringe Update Menu)
    static int takeInputInt(String arg1, String arg2, String arg3, String arg4, String arg5, String arg6,String arg7, String arg8, String arg9) {
        int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2." + arg3
                    + "\n3." + arg4
                    + "\n4." + arg5
                    + "\n5." + arg6
                    + "\n6." + arg7
                    + "\n7." + arg8
                    + "\n8." + arg9
                    + "\n9.Back"); // Option 9 is Back
            try {
                userInput = scanner.nextInt();
                if (userInput >= 1 && userInput <= 9) {
                    System.out.println("You entered: " + userInput);
                    return userInput;
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter a number from 1 to 9.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // Handles 9 options + Back (Used for Liquid and Bandages Update Menus)
    static int takeInputInt(String arg1, String arg2, String arg3, String arg4, String arg5, String arg6,String arg7, String arg8, String arg9, String arg10) {
        int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2." + arg3
                    + "\n3." + arg4
                    + "\n4." + arg5
                    + "\n5." + arg6
                    + "\n6." + arg7
                    + "\n7." + arg8
                    + "\n8." + arg9
                    + "\n9." + arg10
                    + "\n10.Back"); // Option 10 is Back
            try {
                userInput = scanner.nextInt();
                if (userInput >= 1 && userInput <= 10) {
                    System.out.println("You entered: " + userInput);
                    return userInput;
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter a number from 1 to 10.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // Handles 10 options + Back (Used for Tablet, Injection, and Gym Supplements Update Menus)
    static int takeInputInt(String arg1, String arg2, String arg3, String arg4, String arg5, String arg6,String arg7, String arg8, String arg9, String arg10,String arg11) {
        int userInput;
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(arg1);
            System.out.println("1." + arg2
                    + "\n2." + arg3
                    + "\n3." + arg4
                    + "\n4." + arg5
                    + "\n5." + arg6
                    + "\n6." + arg7
                    + "\n7." + arg8
                    + "\n8." + arg9
                    + "\n9." + arg10
                    + "\n10." + arg11
                    + "\n11.Back"); // Option 11 is Back
            try {
                userInput = scanner.nextInt();
                if (userInput >= 1 && userInput <= 11) {
                    System.out.println("You entered: " + userInput);
                    return userInput;
                } else {
                    throw new IllegalArgumentException("Invalid input. Please enter a number from 1 to 11.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

}
