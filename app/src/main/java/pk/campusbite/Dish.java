package pk.campusbite;

import java.util.Locale;

/** Stable keys are stored in the bag. Never reuse a key for a different dish. */
final class Dish {
    final String key, name, group, description;
    final int price, image, minutes;

    Dish(String key, String name, String group, String description, int price, int minutes, int image) {
        this.key = key;
        this.name = name;
        this.group = group;
        this.description = description;
        this.price = price;
        this.minutes = minutes;
        this.image = image;
    }

    static final String[] GROUPS = {"All", "Meals", "Snacks", "Drinks", "Sweets"};
    static final Dish[] MENU = {
        new Dish("classic", "Classic Melt", "Meals", "Grilled beef, cheddar, lettuce and house sauce on a toasted bun.", 450, 15, R.drawable.burger),
        new Dish("wrap", "Chicken Wrap", "Meals", "Grilled chicken, crunchy greens and garlic mayo in a soft flatbread.", 320, 10, R.drawable.wrap),
        new Dish("iced", "Iced Latte", "Drinks", "A double shot of espresso over cold milk and ice.", 220, 5, R.drawable.iced),
        new Dish("fries", "Masala Fries", "Snacks", "Crisp potato fries tossed in a tangy spice mix.", 160, 8, R.drawable.fries),
        new Dish("pizza", "Margherita Pizza", "Meals", "Personal pizza with tomato, mozzarella and fresh basil.", 490, 18, R.drawable.pizza),
        new Dish("sandwich", "Cheese Toastie", "Snacks", "Golden grilled bread with a melted cheese centre and dipping sauce.", 190, 7, R.drawable.sandwich),
        new Dish("lemon", "Mint Lemonade", "Drinks", "Fresh lemon, crushed mint and ice with a touch of sugar.", 130, 4, R.drawable.lemon),
        new Dish("pasta", "Tomato Penne", "Meals", "Penne in a rich tomato sauce with garlic and black pepper.", 350, 12, R.drawable.pasta),
        new Dish("brownie", "Fudge Brownie", "Sweets", "A dark chocolate square with a soft centre.", 150, 3, R.drawable.brownie),
        new Dish("chicken", "Crispy Chicken", "Meals", "Crunchy chicken fillet, fresh slaw and chilli mayo on a bun.", 390, 14, R.drawable.chicken),
        new Dish("salad", "Garden Bowl", "Meals", "Chickpeas, greens and seasonal vegetables with a lemon dressing.", 280, 6, R.drawable.salad),
        new Dish("latte", "Hot Latte", "Drinks", "Espresso topped with steamed milk and velvety foam.", 200, 5, R.drawable.latte),
        new Dish("cookie", "Choc Chip Cookie", "Sweets", "A soft cookie loaded with chocolate chips.", 100, 2, R.drawable.cookies)
    };

    boolean matches(String category, String query) {
        String text = name + " " + description;
        return ("All".equals(category) || group.equals(category))
                 && text.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }

    static Dish find(String key) {
        for (Dish dish : MENU) if (dish.key.equals(key)) return dish;
        throw new IllegalArgumentException("Unknown dish");
    }
}
