package com.example.acerestaurant;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * MainActivity controls the Ace Restaurant mobile application.
 * The application allows users to browse categorized restaurant menu items
 * and track calories based on selected items. The interface is intentionally
 * simple and consistent to support usability, accessibility, and business needs.
 */
public class MainActivity extends AppCompatActivity {

    private final List<MenuItem> selectedItems = new ArrayList<>();

    private final List<MenuItem> menuItems = Arrays.asList(
            new MenuItem("Appetizers", "Mozzarella Sticks", "Fried mozzarella with marinara sauce.", 6.49, 420),
            new MenuItem("Appetizers", "Bruschetta", "Toasted bread with tomatoes, garlic, and basil.", 5.99, 250),
            new MenuItem("Appetizers", "Garlic Bread", "Warm bread with garlic butter.", 4.99, 180),
            new MenuItem("Appetizers", "Spinach Dip", "Creamy spinach dip served with chips.", 7.99, 460),
            new MenuItem("Appetizers", "Stuffed Mushrooms", "Mushrooms filled with seasoned cheese.", 6.99, 310),

            new MenuItem("Entrees", "Chicken Alfredo", "Chicken served over fettuccine Alfredo.", 13.99, 890),
            new MenuItem("Entrees", "Steak Dinner", "Sirloin steak served with potatoes.", 18.99, 1040),
            new MenuItem("Entrees", "Grilled Salmon", "Salmon served with rice and vegetables.", 16.99, 720),
            new MenuItem("Entrees", "Cheeseburger", "Beef burger with cheese, lettuce, and tomato.", 11.99, 850),
            new MenuItem("Entrees", "Veggie Pasta", "Pasta with seasonal vegetables.", 12.49, 640),

            new MenuItem("Desserts", "Chocolate Cake", "Rich chocolate layer cake.", 6.99, 530),
            new MenuItem("Desserts", "Cheesecake", "Classic cheesecake with strawberry topping.", 6.99, 490),
            new MenuItem("Desserts", "Apple Pie", "Warm apple pie with cinnamon.", 5.99, 410),
            new MenuItem("Desserts", "Ice Cream Sundae", "Vanilla ice cream with toppings.", 4.99, 360),
            new MenuItem("Desserts", "Brownie", "Chocolate brownie with fudge drizzle.", 4.99, 450),

            new MenuItem("Drinks", "Iced Tea", "Fresh brewed iced tea.", 2.49, 90),
            new MenuItem("Drinks", "Lemonade", "Sweet lemonade served cold.", 2.99, 120),
            new MenuItem("Drinks", "Soft Drink", "Choice of fountain soda.", 2.49, 150),
            new MenuItem("Drinks", "Coffee", "Fresh brewed hot coffee.", 1.99, 5),
            new MenuItem("Drinks", "Bottled Water", "Cold bottled water.", 1.49, 0)
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showEthicalNotice();
        showHomeScreen();
    }

    /**
     * Displays an ethical acknowledgement regarding calorie information.
     */
    private void showEthicalNotice() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.ethical_notice_title))
                .setMessage(getString(R.string.ethical_notice_message))
                .setPositiveButton(getString(R.string.understand_button), null)
                .show();
    }

    /**
     * Creates a consistent base layout for all screens.
     */
    private LinearLayout createBaseLayout(String title) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 30, 30, 30);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(26);
        titleView.setGravity(Gravity.CENTER);
        layout.addView(titleView);

        return layout;
    }

    /**
     * Displays the main welcome screen.
     */
    private void showHomeScreen() {
        LinearLayout layout = createBaseLayout(getString(R.string.home_title));

        TextView welcome = new TextView(this);
        welcome.setText(getString(R.string.welcome_message));
        welcome.setTextSize(18);
        welcome.setGravity(Gravity.CENTER);
        layout.addView(welcome);

        layout.addView(createButton(getString(R.string.view_menu), () -> showMenuScreen("Appetizers")));
        layout.addView(createButton(getString(R.string.calorie_counter), this::showCalorieCounter));

        setContentView(layout);
    }

    /**
     * Displays the categorized menu screen.
     */
    private void showMenuScreen(String category) {
        LinearLayout layout = createBaseLayout(getString(R.string.menu_title, category));

        LinearLayout categories = new LinearLayout(this);
        categories.setOrientation(LinearLayout.HORIZONTAL);

        for (String cat : Arrays.asList("Appetizers", "Entrees", "Desserts", "Drinks")) {
            categories.addView(createButton(cat, () -> showMenuScreen(cat)));
        }

        layout.addView(categories);

        /*
         * Navigation buttons placed near the top for easier access
         * and improved user experience.
         */
        layout.addView(createButton(
                getString(R.string.calorie_counter),
                this::showCalorieCounter));

        layout.addView(createButton(getString(R.string.home_button),
                this::showHomeScreen));

        ScrollView scrollView = new ScrollView(this);

        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);

        for (MenuItem item : menuItems) {
            if (item.category.equals(category)) {
                itemLayout.addView(createMenuItemView(item));
            }
        }

        scrollView.addView(itemLayout);
        layout.addView(scrollView);

        setContentView(layout);
    }

    /**
     * Creates a display section for a single menu item.
     */
    private LinearLayout createMenuItemView(MenuItem item) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(10, 20, 10, 20);

        TextView text = new TextView(this);
        text.setText(
                getString(
                        R.string.menu_item_display,
                        item.name,
                        item.description,
                        item.price,
                        item.calories
                )
        );
        text.setTextSize(16);
        layout.addView(text);

        layout.addView(createButton(getString(R.string.view_details_button),
                () -> showItemDetails(item)));

        layout.addView(createButton(getString(R.string.add_to_calories_button), () -> {
            selectedItems.add(item);
            Toast.makeText(this, getString(R.string.item_added_message, item.name),
                    Toast.LENGTH_SHORT).show();
        }));

        return layout;
    }

    /**
     * Displays item details and gives the user a chance to confirm adding the item.
     */
    private void showItemDetails(MenuItem item) {
        new AlertDialog.Builder(this)
                .setTitle(item.name)
                .setMessage(getString(R.string.item_details_message, item.description, item.price,
                        item.calories))
                .setPositiveButton(getString(R.string.add_item_button), (dialog,
                                                                         which) -> {
                    selectedItems.add(item);
                    Toast.makeText(this, getString(R.string.item_added_message, item.name),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.cancel_button), null)
                .show();
    }

    /**
     * Displays selected items and calculates the total calorie count.
     */
    private void showCalorieCounter() {
        LinearLayout layout = createBaseLayout("Calorie Counter");

        int totalCalories = 0;

        for (MenuItem item : selectedItems) {
            totalCalories += item.calories;
        }

        TextView totalText = new TextView(this);
        totalText.setText(getString(R.string.total_calories_display, totalCalories));
        totalText.setTextSize(22);
        totalText.setGravity(Gravity.CENTER);
        layout.addView(totalText);

        if (selectedItems.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText(getString(R.string.no_items_selected));
            emptyText.setGravity(Gravity.CENTER);
            layout.addView(emptyText);
        } else {
            for (MenuItem item : selectedItems) {
                TextView itemText = new TextView(this);
                itemText.setText(getString(R.string.selected_item_display, item.name, item.calories));
                itemText.setTextSize(16);
                layout.addView(itemText);
            }
        }

        layout.addView(createButton(getString(R.string.clear_all_button), () -> {
            selectedItems.clear();
            Toast.makeText(this, getString(R.string.counter_cleared_message),
                    Toast.LENGTH_SHORT).show();
            showCalorieCounter();
        }));

        layout.addView(createButton("Menu", () -> showMenuScreen("Appetizers")));
        layout.addView(createButton("Home", this::showHomeScreen));

        setContentView(layout);
    }

    /**
     * Creates a reusable button for consistent navigation and actions.
     */
    private Button createButton(String text, ButtonAction action) {
        Button button = new Button(this);
        button.setText(text);
        button.setOnClickListener(v -> action.run());
        return button;
    }

    /**
     * Simple interface used for button click actions.
     */
    private interface ButtonAction {
        void run();
    }

    /**
     * Represents one restaurant menu item.
     */
    private static class MenuItem {
        String category;
        String name;
        String description;
        double price;
        int calories;

        MenuItem(String category, String name, String description, double price, int calories) {
            this.category = category;
            this.name = name;
            this.description = description;
            this.price = price;
            this.calories = calories;
        }
    }
}