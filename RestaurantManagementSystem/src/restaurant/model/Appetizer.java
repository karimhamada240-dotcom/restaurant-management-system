package restaurant.model;                                  // the model package: the restaurant's data classes

public class Appetizer extends MenuItem {                  // starter before the main course; made by MenuItemFactory (FACTORY)

    public Appetizer(String name, double price) {          // name = dish name, price = dish price in EGP
        super(name, price);                                // the parent MenuItem saves the name and price
    }

    @Override
    public String getCategory() {                          // returns the category name of this dish
        return "Appetizer";
    }

    @Override
    public int getPreparationMinutes() {                   // appetizers are quick: about 10 minutes in the kitchen
        return 10;
    }
}
