package restaurant.model;                                  // the model package: the restaurant's data classes

public class MainCourse extends MenuItem {                 // main dish (grills, pasta, rice); made by MenuItemFactory (FACTORY)

    public MainCourse(String name, double price) {         // name = dish name, price = dish price in EGP
        super(name, price);                                // the parent MenuItem saves the name and price
    }

    @Override
    public String getCategory() {                          // returns the category name of this dish
        return "Main Course";
    }

    @Override
    public int getPreparationMinutes() {                   // main courses take the longest: about 25 minutes in the kitchen
        return 25;
    }
}
