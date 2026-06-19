/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

/**
 *
 * @author DELL
 */
public class MedicalSupply extends PharmacyItem{
    private String category;

    public MedicalSupply() {
    }
    public MedicalSupply(String name, String manufacturer, String description, double price, int quantity, String category) {
        super(name, manufacturer, description, price, quantity);
        this.category = category;
    }
    @Override
    public String getType(){
        return "MedicalSupply";
    }
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    @Override
    public void displayInfo(){
        super.displayInfo();
        System.out.println("Category: " + getCategory());
    }

    public MedicalSupply deepCopy() {
        // Create a new tablet with the same values
        // Important: create a new Date object for expirationDate to avoid sharing reference

        return new MedicalSupply(
                getName(),
                getManufacturer(),
                getDescription(),
                getPrice(),
                getQuantity(),
                getCategory()
        );
    }
}
