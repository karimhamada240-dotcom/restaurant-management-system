package restaurant.model;                                  // the model package: the restaurant's data classes

public abstract class MenuItem {                           // base of every dish; abstract: no "general" dish, each has a category

    private final String name;                             // dish name on the menu, e.g. "Lentil Soup" (final: never changes)

    private final double price;                            // dish price in Egyptian pounds (EGP) (final: never changes)

    protected MenuItem(String name, double price) {        // protected: only sub classes call it; made by MenuItemFactory
        this.name = name;                                  // save the dish name
        this.price = price;                                // save the dish price
    }

    public String getName() {                              // returns the dish name
        return name;
    }

    public double getPrice() {                             // returns the dish price in EGP
        return price;
    }

    public abstract String getCategory();                  // each sub class returns "Appetizer", "Main Course" or "Dessert"

    public abstract int getPreparationMinutes();           // kitchen time in minutes; Order uses it for the ready time

    @Override
    public String toString() {                             // text in the GUI lists, e.g. "Lentil Soup [Appetizer] - 45.00 EGP"
        return name + " [" + getCategory() + "] - " + String.format("%.2f", price) + " EGP"; // name, category, price
    }
}
