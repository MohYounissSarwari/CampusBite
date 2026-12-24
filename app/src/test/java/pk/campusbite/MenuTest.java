package pk.campusbite;

import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

/** Fast tests with the same JUnit dependency as the reference project. */
public class MenuTest {
    @Test public void catalogKeysAreUniqueAndPricesArePositive() {
        Set<String> keys = new HashSet<>();
        assertEquals(13, Dish.MENU.length);
        for (Dish dish : Dish.MENU) {
            assertTrue(keys.add(dish.key));
            assertTrue(dish.price > 0 && dish.minutes > 0);
            assertSame(dish, Dish.find(dish.key));
        }
    }

    @Test public void ingredientSearchRespectsCategory() {
        Dish wrap = Dish.find("wrap");
        assertTrue(wrap.matches("All", " GARLIC "));
        assertFalse(wrap.matches("Drinks", "garlic"));
        assertTrue(Dish.find("iced").matches("Drinks", "Iced"));
    }

    @Test public void mealAndDrinkUseTheMenuPrices() {
        assertEquals(540, Dish.find("wrap").price + Dish.find("iced").price);
        assertEquals(860, 2 * Dish.find("wrap").price + Dish.find("iced").price);
    }
}
