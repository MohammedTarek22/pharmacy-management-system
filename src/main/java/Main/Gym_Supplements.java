package Main;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author DELL
 */
import java.util.Date;


public class Gym_Supplements  extends Medication {
    private int serving;
    private String flavor;

    public int getserving() {
        return serving;
    }

    public void setserving(int serving) {
        this.serving = serving;
    }

  

    public String getflavor() {
        return flavor;
    }

    public void setflavor(String flavor) {
        this.flavor = flavor;
    }

public Gym_Supplements(String name, String manufacturer, String description, double price, int quantity, double dosage, Date expirationDate, boolean requiresPrescription, int serving, String flavor) {
        super(name, manufacturer, description, price, quantity, dosage, expirationDate, requiresPrescription);
        this.serving = serving;
        this.flavor = flavor;
    }

    @Override
    public String getType() {
        return "gym_supplements";
    }

    public Gym_Supplements() {
        super();
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("serving: " + getserving());
        System.out.println("flavor: " + getflavor());
    }
    @Override
    public Gym_Supplements deepCopy() {
        // Create a new tablet with the same values
        // Important: create a new Date object for expirationDate to avoid sharing reference

        return new Gym_Supplements(
                getName(),
                getManufacturer(),
                getDescription(),
                getPrice(),
                getQuantity(),
                getDosage(),
                getExpirationDate(),
                getRequiresPrescription(),
                this.serving,
                this.flavor
        );
    }
}