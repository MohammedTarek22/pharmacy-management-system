/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

/**
 *
 * @author DELL
 */
public class Syringe extends MedicalSupply{
    private double capacity;
    private double needleGauge;


    public Syringe() {
        super();
    }
    public Syringe(String name, String manufacturer, String description, double price, int quantity, String category, double capacity, double needleGauge) {
        super(name, manufacturer, description, price, quantity, category);
        this.capacity = capacity;
        this.needleGauge = needleGauge;
    }

    public double getCapacity() {
        return capacity;
    }

    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }

    public double getNeedleGauge() {
        return needleGauge;
    }

    public void setNeedleGauge(double needleGauge) {
        this.needleGauge = needleGauge;
    }
    @Override
    public String getType(){
        return "Syringe";
    }

    @Override
    public void displayInfo(){
        super.displayInfo();
        System.out.println("Syringe Capacity : " + getCapacity());
        System.out.println("Needle Gauge: " + getNeedleGauge());
    }
    @Override
    public Syringe deepCopy() {
        // Create a new tablet with the same values
        // Important: create a new Date object for expirationDate to avoid sharing reference
        return new Syringe(
                getName(),
                getManufacturer(),
                getDescription(),
                getPrice(),
                getQuantity(),
                getCategory(),
                this.capacity,
                this.needleGauge
        );
    }
}
