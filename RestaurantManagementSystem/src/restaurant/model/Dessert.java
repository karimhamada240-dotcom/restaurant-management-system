package restaurant.model;                                  // the model package: the restaurant's data classes

public class Dessert extends MenuItem {                    // sweet dish at the end of the meal; made by MenuItemFactory (FACTORY)

    public Dessert(String name, double price) {            // name = dish name, price = dish price in EGP
        super(name, price);                                // the parent MenuItem saves the name and price
    }

    @Override
    public String getCategory() {                          // returns the category name of this dish
        return "Dessert";
    }

    @Override
    public int getPreparationMinutes() {                   // desserts are mostly ready: about 5 minutes to serve
        return 5;
    }
}
