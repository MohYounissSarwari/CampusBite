package pk.campusbite;

import static org.junit.Assert.*;

import android.content.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CanteenTest {
    private Context context;
    private Canteen db;
    private final Dish wrap = Dish.find("wrap");
    private final Dish coffee = Dish.find("iced");

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        db = new Canteen(context);
    }

    @After public void tearDown() {
        db.close();
        context.deleteDatabase("canteen.db");
    }

    @Test public void searchCombinesTextAndCategory() {
        assertTrue(coffee.matches("Drinks", "  LATTE "));
        assertTrue(wrap.matches("All", "garlic"));
        assertFalse(wrap.matches("Drinks", ""));
        assertFalse(wrap.matches("Meals", "brownie"));
    }

    @Test public void rejectsUnusableNames() {
        assertTrue(Canteen.validAlias("Ali R."));
        assertTrue(Canteen.validAlias("علی"));
        assertFalse(Canteen.validAlias("  "));
        assertFalse(Canteen.validAlias("0000"));
        assertFalse(Canteen.validAlias("A"));
        assertFalse(Canteen.validAlias("1234567890123456789012345a"));
    }

    @Test public void quantitiesAreBoundedAndPersistent() {
        db.quantity(wrap, 2);
        db.quantity(coffee, 1);
        db.close();
        db = new Canteen(context);
        assertEquals(860, db.bag().total);
        assertEquals(3, db.bag().count);
        assertThrows(IllegalArgumentException.class, () -> db.quantity(wrap, 11));
        assertThrows(IllegalArgumentException.class, () -> db.quantity(wrap, -1));
        db.quantity(wrap, 0);
        assertEquals(220, db.bag().total);
    }

    @Test public void invalidOrdersLeaveBagIntact() {
        assertThrows(IllegalStateException.class, () -> db.place("Ali", "", 0));
        db.quantity(wrap, 1);
        assertThrows(IllegalArgumentException.class, () -> db.place(" ", "", 0));
        assertThrows(IllegalArgumentException.class, () -> db.place("Ali", "", -5));
        assertThrows(IllegalArgumentException.class, () -> db.place("Ali", new String(new char[101]), 0));
        db.setSold(wrap, true);
        assertTrue(db.bag().blocked);
        assertThrows(IllegalStateException.class, () -> db.place("Ali", "", 0));
        assertEquals(1, db.bag().count);
        assertTrue(db.tickets(false).isEmpty());
        db.setSold(wrap, false);
        assertFalse(db.bag().blocked);
    }

    @Test public void failedInsertRollsBackCheckout() {
        db.quantity(coffee, 2);
        db.getWritableDatabase().execSQL("CREATE TRIGGER fail BEFORE INSERT ON tickets "
                + "BEGIN SELECT RAISE(ABORT, 'Test failure'); END");
        assertThrows(android.database.SQLException.class, () -> db.place("Ayesha", "", 0));
        assertEquals(440, db.bag().total);
        assertTrue(db.tickets(false).isEmpty());
    }

    @Test public void ticketSurvivesReopenAndCannotSkipStages() {
        db.quantity(wrap, 2);
        db.quantity(coffee, 1);
        long id = db.place("Ali", "No mayo", 30);
        assertEquals(0, db.bag().count);
        db.close();
        db = new Canteen(context);
        Canteen.Ticket first = db.ticket(id);
        assertEquals(860, first.total);
        assertEquals("No mayo", first.note);
        assertEquals(1800000L, first.pickup - first.placed);
        assertTrue(first.summary.contains("2 × Chicken Wrap"));
        assertTrue(db.advance(first, false));
        assertFalse(db.advance(first, false));
        assertFalse(db.advance(db.ticket(id), true));
        assertEquals("Preparing", db.ticket(id).status());
        assertTrue(db.advance(db.ticket(id), false));
        assertEquals("Ready", db.ticket(id).status());
        assertTrue(db.advance(db.ticket(id), false));
        assertFalse(db.advance(db.ticket(id), false));
        assertEquals("Collected", db.ticket(id).status());
        assertTrue(db.tickets(true).isEmpty());
    }

    @Test public void earliestPickupComesFirstAndCancellationIsFinal() {
        db.quantity(wrap, 1);
        long later = db.place("Yasir", "", 60);
        db.quantity(coffee, 1);
        long soon = db.place("Imran", "", 0);
        assertEquals(soon, db.tickets(true).get(0).id);
        assertTrue(db.advance(db.ticket(soon), true));
        assertFalse(db.advance(db.ticket(soon), false));
        assertEquals(later, db.tickets(true).get(0).id);
        assertEquals("Cancelled", db.ticket(soon).status());
        assertEquals(2, db.tickets(false).size());
    }

    @Test public void staffLockVerifiesTheConfiguredPin() {
        StaffPin pin = new StaffPin(context);
        assertFalse(pin.configured());
        pin.save("261904");
        assertTrue(new StaffPin(context).accepts("261904"));
        assertFalse(pin.accepts("190462"));
    }
}
