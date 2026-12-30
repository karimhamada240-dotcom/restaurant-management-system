package restaurant.factory;

import restaurant.model.Appetizer;
import restaurant.model.Dessert;
import restaurant.model.MainCourse;
import restaurant.model.MenuItem;

public class MenuItemFactory { // FACTORY pattern: the only place that creates menu items (Appetizer, MainCourse, Dessert)

    public static final String APPETIZER = "Appetizer"; // category name; the GUI combo box shows the same text
    public static final String MAIN_COURSE = "Main Course"; // category name for main dishes
    public static final String DESSERT = "Dessert"; // category name for desserts

    private MenuItemFactory() { // private: only static methods here, so nobody needs an object of it
    }

    public static String[] getCategories() { // all categories this factory can create, for the GUI combo box
        return new String[]{APPETIZER, MAIN_COURSE, DESSERT}; // same order the GUI shows
    }

    public static MenuItem createMenuItem(String category, String name, double price) { // GUI never writes new Appetizer(...)
        if (name == null || name.trim().isEmpty()) { // check 1 (written once for all categories): name is required
            throw new IllegalArgumentException("The dish name is required."); // stop: empty name
        }
        if (price <= 0) { // check 2: price must be above zero
            throw new IllegalArgumentException("The price must be more than 0."); // stop: bad price
        }

        switch (category) { // the factory picks the class from the category text
            case APPETIZER: // "Appetizer" chosen in the GUI
                return new Appetizer(name.trim(), price); // create an Appetizer
            case MAIN_COURSE: // "Main Course" chosen
                return new MainCourse(name.trim(), price); // create a MainCourse
            case DESSERT: // "Dessert" chosen
                return new Dessert(name.trim(), price); // create a Dessert
            default: // a new category (e.g. "Drink") would be added only here
                throw new IllegalArgumentException("Unknown category: " + category); // unknown text: refuse it
        }
    }
} // Used by: RealMenuService (starting menu) and MenuPanel (Admin adds a dish)
