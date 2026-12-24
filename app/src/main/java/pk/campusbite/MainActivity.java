package pk.campusbite;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

import androidx.activity.OnBackPressedCallback;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends ScreenActivity {
    enum Screen {MENU, ITEM, BAG, CHECKOUT, RECEIPT, ORDERS, STAFF, QUEUE, STOCK }
    private Screen screen = Screen.MENU;
    private BottomNavigationView nav;
    private Canteen db;
    private Dish selected = Dish.MENU[0];
    private String category = "All", query = "", alias = "", note = "";
    private int quantity = 1, delay;
    private long ticketId;
    private boolean unlocked;
    private final Runnable endIntro = () -> show(Screen.MENU);

    @Override protected void onCreate(Bundle saved) {
        // Switch from the platform launch theme before AppCompat creates its views.
        setTheme(R.style.Theme_CampusBite);
        super.onCreate(saved);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);
        db = new Canteen(this);
        page = findViewById(R.id.content);
        scroll = findViewById(R.id.scroll);
        nav = findViewById(R.id.nav);
        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets edges = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(edges.left, edges.top, edges.right, edges.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            show(id == R.id.menu ? Screen.MENU : id == R.id.bag ? Screen.BAG :
                    id == R.id.orders ? Screen.ORDERS : Screen.STAFF);
            return true;
        });
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                switch (screen) {
                    case MENU:
                        if (!query.isEmpty() || !"All".equals(category)) {
                            query = "";
                            category = "All";
                            show(Screen.MENU);
                        } else finish();
                        break;
                    case CHECKOUT: show(Screen.BAG); break;
                    case RECEIPT: show(Screen.ORDERS); break;
                    case STOCK: show(Screen.QUEUE); break;
                    default: show(Screen.MENU);
                }
            }
        });
        if (saved == null) intro();
        else {
            selected = Dish.find(saved.getString("dish", "classic"));
            quantity = saved.getInt("quantity", 1);
            ticketId = saved.getLong("ticket");
            alias = saved.getString("alias", "");
            note = saved.getString("note", "");
            delay = saved.getInt("delay");
            query = saved.getString("query", "");
            category = saved.getString("category", "All");
            show(Screen.valueOf(saved.getString("screen", "MENU")));
            scroll.post(() -> scroll.scrollTo(0, saved.getInt("scrollY")));
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("screen", screen.name());
        state.putString("dish", selected.key);
        state.putInt("quantity", quantity);
        state.putLong("ticket", ticketId);
        state.putString("alias", alias);
        state.putString("note", note);
        state.putInt("delay", delay);
        state.putString("query", query);
        state.putString("category", category);
        state.putInt("scrollY", scroll.getScrollY());
    }

    @Override protected void onStop() {
        super.onStop();
        if (unlocked && !isFinishing()) show(Screen.STAFF);
    }

    @Override protected void onDestroy() {
        page.removeCallbacks(endIntro);
        db.close();
        super.onDestroy();
    }

    private void intro() {
        nav.setVisibility(View.GONE);
        page.setGravity(Gravity.CENTER);
        page.setBackgroundColor(GREEN);
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.logo);
        page.addView(mark, lp(dp(132), dp(132)));
        label(page, "CampusBite", 38, WHITE, true);
        gap(page, 10);
        label(page, "Order here. Pick up at the counter.", 16, LIME, false);
        mark.setScaleX(.72f);
        mark.setScaleY(.72f);
        mark.animate().scaleX(1).scaleY(1).setDuration(500).start();
        page.setOnClickListener(v -> show(Screen.MENU));
        page.postDelayed(endIntro, 1100);
    }

    private void show(Screen next) {
        page.removeCallbacks(endIntro);
        if ((next == Screen.QUEUE || next == Screen.STOCK) && !unlocked) next = Screen.STAFF;
        if (next != Screen.QUEUE && next != Screen.STOCK) unlocked = false;
        screen = next;
        View focused = getCurrentFocus();
        if (focused != null) getSystemService(InputMethodManager.class)
                .hideSoftInputFromWindow(focused.getWindowToken(), 0);
        page.setOnClickListener(null);
        page.setClickable(false);
        page.removeAllViews();
        page.setGravity(Gravity.TOP);
        page.setBackgroundColor(PAPER);
        pad(page, Math.max(18, (getResources().getConfiguration().screenWidthDp-580)/2), 20);
        page.requestFocus();
        scroll.scrollTo(0, 0);
        nav.setVisibility(View.VISIBLE);
        int tab;
        switch (screen) {
            case BAG: case CHECKOUT: tab = R.id.bag; break;
            case ORDERS: case RECEIPT: tab = R.id.orders; break;
            case STAFF: case QUEUE: case STOCK: tab = R.id.staff; break;
            default:tab = R.id.menu;
        }
        nav.getMenu().findItem(tab).setChecked(true);
        badge();
        switch (screen) {
            case MENU: menu(); break;
            case ITEM: detail(); break;
            case BAG: bag(); break;
            case CHECKOUT: checkout(); break;
            case ORDERS: orders(); break;
            case RECEIPT: receipt(); break;
            case STAFF: staff(); break;
            case QUEUE: kitchen(); break;
            case STOCK: stock(); break;
        }
    }

    private void badge() {
        int n = db.bag().count;
        if (n > 0) nav.getOrCreateBadge(R.id.bag).setNumber(n);
        else nav.removeBadge(R.id.bag);
    }

    private void menu() {
        LinearLayout bar = box(page, true);
        LinearLayout title = box(bar, false);
        flex(title);
        eyebrow(title, "MAIN CANTEEN   /   PICKUP");
        gap(title, 4);
        label(title, "CampusBite", 31, INK, true);
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.logo);
        bar.addView(mark, lp(dp(54), dp(54)));
        gap(page, 14);
        LinearLayout results = box(null, false);
        field(page, "Search the menu", query, InputType.TYPE_CLASS_TEXT, 40, s -> {
            query = s;
            list(results);
        });
        page.addView(results, lp(FULL, WRAP));
        list(results);
    }

    private void list(LinearLayout results) {
        results.removeAllViews();
        gap(results, 16);
        boolean featured = query.trim().isEmpty() && "All".equals(category) && !db.sold(Dish.MENU[0]);
        if (featured) hero(results, Dish.MENU[0]);
        choices(results, Dish.GROUPS, category, s -> {
            category = s;
            list(results);
        });
        gap(results, 20);
        label(results, query.trim().isEmpty() ? ("All".equals(category)?"Explore the menu":category)
                :"Search results", 21, INK, true);
        int count = 0;
        for (Dish dish : Dish.MENU) {
            if (!dish.matches(category, query) || (featured && dish == Dish.MENU[0])) continue;
            count++;
            gap(results, 10);
            boolean sold = db.sold(dish);
            LinearLayout row = box(results, true);
            action(row, WHITE, 20, () -> openDish(dish));
            pad(row, 10, 10);
            photo(row, dish, 76, 80, 14);
            LinearLayout mid = box(row, false);
            flex(mid);
            pad(mid, 12, 0);
            label(mid, dish.name, 16, INK, true);
            gap(mid, 4);
            label(mid, dish.group + "  ·  " + dish.minutes + " min", 13, MUTED, false);
            gap(mid, 5);
            label(mid, "Rs " + dish.price, 15, GREEN, true);
            if (sold) label(row, "Sold out", 12, ALERT, true);
            else icon(row, R.drawable.ic_plus, "Add " + dish.name, MINT, () -> add(dish, 1, false));
        }
        if (count == 0) {
            body(results, "Try another dish or clear your filters.");
            button(results, "Show all dishes", false, () -> {
                query = "";
                category = "All";
                show(Screen.MENU);
            });
        }
    }

    private void hero(LinearLayout parent, Dish dish) {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(round(INK, 24));
        frame.setClipToOutline(true);
        ImageView photo = new ImageView(this);
        photo.setImageResource(dish.image);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(photo, new FrameLayout.LayoutParams(FULL, dp(182)));
        LinearLayout copy = box(null, false);
        copy.setMinimumHeight(dp(182));
        copy.setGravity(Gravity.CENTER_VERTICAL);
        copy.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{ 0xf3092018, 0xa5102118, 0x15000000 }));
        pad(copy, 20, 20);
        TextView tag = label(copy, "CANTEEN PICK", 11, INK, true);
        tag.setLetterSpacing(.08f);
        tag.setBackground(round(LIME, 20));
        pad(tag, 10, 5);
        gap(copy, 30);
        label(copy, dish.name, 27, WHITE, true);
        gap(copy, 6);
        label(copy, "Rs " + dish.price + "   ·   " + dish.minutes + " min     →", 16, WHITE, true);
        frame.addView(copy, new FrameLayout.LayoutParams(FULL, WRAP));
        frame.setOnClickListener(v -> openDish(dish));
        frame.setFocusable(true);
        parent.addView(frame, lp(FULL, WRAP));
        gap(parent, 16);
    }

    private void openDish(Dish dish) {
        selected = dish;
        quantity = 1;
        show(Screen.ITEM);
    }

    private void add(Dish dish, int qty, boolean goToBag) {
        if (db.sold(dish)) { notifyUser("This item is sold out."); return; }
        int total = db.bag().qty(dish) + qty;
        if (total>Canteen.LIMIT) { notifyUser("Limit is 10 of each dish. Check your bag."); return; }
        db.quantity(dish, total);
        badge();
        if (goToBag) show(Screen.BAG);
        else notifyUser(dish.name + " added to bag");
    }

    private void detail() {
        Dish d = selected;
        back("Menu", () -> show(Screen.MENU));
        photo(page, d, FULL, 238, 24);
        gap(page, 20);
        eyebrow(page, d.group.toUpperCase(Locale.ROOT) + "   /   " + d.minutes + " MIN");
        gap(page, 8);
        heading(d.name, d.description);
        LinearLayout c = card(page);
        amount(c, "Unit price", d.price);
        if (db.sold(d)) { body(c, "Sold out. Please choose another item."); return; }
        gap(c, 16);
        LinearLayout row = box(c, true);
        flex(label(row, "Quantity", 16, INK, true));
        stepper(row, quantity, () -> changePortions(-1), () -> changePortions(1));
        gap(page, 14);
        button(page, "Add to bag   ·   Rs " + (quantity*d.price), true, () -> add(d, quantity, true));
        body(page, "Pay at the counter. Ask staff about allergens before ordering.");
    }

    private void changePortions(int delta) {
        int next = quantity + delta;
        if (next < 1) return;
        if (next + db.bag().qty(selected) > Canteen.LIMIT) {
            notifyUser("Limit is 10 per dish, including items in your bag.");
            return;
        }
        int y = scroll.getScrollY();
        quantity = next;
        show(Screen.ITEM);
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void stepper(LinearLayout row, int n, Runnable less, Runnable more) {
        icon(row, R.drawable.ic_minus, "Decrease quantity", SOFT, less);
        TextView qty = label(row, String.valueOf(n), 16, INK, true);
        pad(qty, 13, 0);
        icon(row, R.drawable.ic_plus, "Increase quantity", MINT, more);
    }

    private void bag() {
        Canteen.Bag b = db.bag();
        heading("Your bag", b.count == 0?"":b.count + " item" + (b.count == 1?"":"s") + "  ·  Main canteen pickup");
        if (b.count == 0) {
            empty("Nothing here yet", "Choose a meal or a quick snack to get started.");
            gap(page, 12);
            button(page, "Browse menu", true, () -> show(Screen.MENU));
            return;
        }
        for (Dish d : b.lines.keySet()) {
            int n = b.qty(d);
            LinearLayout c = card(page), row = box(c, true);
            photo(row, d, 66, 66, 14);
            LinearLayout mid = box(row, false);
            flex(mid);
            pad(mid, 12, 0);
            label(mid, d.name, 17, INK, true);
            gap(mid, 4);
            label(mid, db.sold(d)?"Sold out":"Rs " + d.price + " each", 14, db.sold(d)?ALERT:MUTED, false);
            gap(c, 12);
            LinearLayout controls = box(c, true);
            flex(label(controls, "Rs " + (n*d.price), 17, GREEN, true));
            stepper(controls, n, () -> setQty(d, n-1), () -> setQty(d, n + 1));
            gap(page, 12);
        }
        LinearLayout total = card(page);
        amount(total, "Total due", b.total);
        body(total, "Cash at pickup   ·   No extra fees");
        gap(page, 10);
        if (b.blocked) label(page, "Remove sold-out items to continue.", 15, ALERT, true);
        else button(page, "Checkout", true, () -> show(Screen.CHECKOUT));
        button(page, "Add more items", false, () -> show(Screen.MENU));
    }

    private void setQty(Dish d, int n) {
        if (n > Canteen.LIMIT) { notifyUser("Limit is 10 per item."); return; }
        if (db.sold(d) && n>db.bag().qty(d)) {
            notifyUser("Sold out");
            return;
        }
        int y = scroll.getScrollY();
        db.quantity(d, n);
        show(Screen.BAG);
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void checkout() {
        Canteen.Bag b = db.bag();
        if (b.count == 0 || b.blocked) {
            show(Screen.BAG);
            return;
        }
        back("Your bag", () -> show(Screen.BAG));
        heading("Checkout", "Use a nickname. Tickets are visible on this shared device.");
        TextInputEditText name = field(page, "Pickup name", alias, InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS, 24, s -> alias = s);
        gap(page, 12);
        field(page, "Kitchen note (optional)", note, InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 100, s -> note = s);
        gap(page, 22);
        label(page, "Pickup time", 18, INK, true);
        gap(page, 10);
        choices(page, new String[]{"ASAP", "30 min", "60 min"}, delay == 0?"ASAP":delay + " min", s -> {
            delay = s.equals("ASAP")?0:Integer.parseInt(s.substring(0, 2));
            show(Screen.CHECKOUT);
        });
        body(page, "Estimated wait: " + Math.max(delay, b.minutes) + " minutes. Pay cash when collecting.");
        gap(page, 16);
        LinearLayout c = card(page);
        for (Dish d : b.lines.keySet()) {
            LinearLayout line = box(c, true);
            flex(label(line, b.qty(d) + " × " + d.name, 15, MUTED, false));
            label(line, "Rs " + b.qty(d)*d.price, 15, INK, false);
            gap(c, 10);
        }
        gap(c, 6);
        amount(c, "Total due", b.total);
        gap(page, 12);
        button(page, "Place order", true, () -> {
            if (!Canteen.validAlias(alias)) {
                name.setError("Use 2–24 characters, including at least one letter.");
                name.requestFocus();
                return;
            }
            try {
                ticketId = db.place(alias, note, delay);
                alias = "";
                note = "";
                delay = 0;
                query = "";
                category = "All";
                show(Screen.RECEIPT);
            } catch (IllegalStateException ex) {
                notifyUser(ex.getMessage());
                show(Screen.BAG);
            }
        });
    }

    private String time(long at) {
        return new SimpleDateFormat("d MMM  ·  h:mm a", Locale.US).format(new Date(at));
    }

    private void status(LinearLayout parent, Canteen.Ticket ticket) {
        TextView v = label(parent, ticket.status(), 13, ticket.state == 4?ALERT:GREEN, true);
        v.setBackground(round(ticket.state == 4?0xffffe9df:ticket.state == 2?LIME:MINT, 16));
        pad(v, 12, 7);
    }

    private void lines(LinearLayout parent, Canteen.Ticket ticket) {
        label(parent, ticket.summary, 16, INK, false).setLineSpacing(dp(5), 1);
        if (!ticket.note.isEmpty()) body(parent, "Note: " + ticket.note);
        gap(parent, 16);
        amount(parent, ticket.state == 4?"Cancelled total":ticket.state == 3?"Order total":"Due at pickup", ticket.total);
    }

    private void receipt() {
        Canteen.Ticket ticket = db.ticket(ticketId);
        back("Orders", () -> show(Screen.ORDERS));
        LinearLayout banner = box(page, false);
        banner.setBackground(round(GREEN, 24));
        pad(banner, 22, 22);
        label(banner, "PICKUP TICKET", 13, LIME, true).setLetterSpacing(.1f);
        gap(banner, 10);
        LinearLayout row = box(banner, true);
        flex(label(row, ticket.number(), 40, WHITE, true));
        status(row, ticket);
        gap(banner, 8);
        label(banner, ticket.alias + "   ·   Main canteen", 17, WHITE, true);
        gap(banner, 6);
        label(banner, "Pickup estimate  " + time(ticket.pickup), 14, WHITE, false);
        gap(page, 14);
        String[] messages = {"Order received. Keep your ticket number for pickup.",
                "Your food is being prepared.", "Your order is ready at the counter.",
                "Collected. Enjoy your meal!", "This order was cancelled. No payment is due."};
        label(page, messages[ticket.state], 16, INK, true);
        gap(page, 16);
        LinearLayout card = card(page);
        lines(card, ticket);
        body(card, "Ordered " + time(ticket.placed));
        gap(page, 14); button(page, "Share ticket", true, () -> {
            Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "CampusBite " + ticket.number() + " • " + ticket.status()
                             + "\nMain canteen • " + time(ticket.pickup) + "\n" + ticket.summary + "\nOrder total Rs " + ticket.total);
            startActivity(Intent.createChooser(share, "Share ticket"));
        });
        button(page, "Back to menu", false, () -> show(Screen.MENU));
    }

    private void orders() {
        heading("Pickup tickets", "The latest 40 orders on this device. Tap a ticket for details.");
        List<Canteen.Ticket> tickets = db.tickets(false);
        if (tickets.isEmpty()) {
            empty("No orders yet", "Your ticket will appear here after checkout.");
            gap(page, 12);
            button(page, "Browse menu", true, () -> show(Screen.MENU));
        }
        for (Canteen.Ticket t:tickets) {
            LinearLayout c = card(page);
            action(c, WHITE, 22, () -> {
                ticketId = t.id;
                show(Screen.RECEIPT);
            });
            pad(c, 16, 16);
            LinearLayout row = box(c, true);
            flex(label(row, t.number() + "   " + t.alias, 18, INK, true));
            status(row, t);
            body(c, time(t.pickup) + "   •   Rs " + t.total);
            gap(page, 12);
        }
    }

    private void staff() {
        StaffPin pin = new StaffPin(this);
        boolean create = !pin.configured();
        heading(create?"Set up staff access":"Staff sign-in",
                create?"Canteen operator only. Choose a six-digit PIN before making this device available to students."
                        :"Enter the staff PIN to manage tickets and menu availability.");
        LinearLayout c = card(page);
        int type = InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        EditText input = field(c, "Staff PIN", "", type, 6, s -> {  });
        EditText confirm;
        if (create) {
            gap(c, 12);
            confirm = field(c, "Repeat PIN", "", type, 6, s -> {  });
        } else confirm = null;
        gap(c, 14);
        button(c, create?"Save PIN and open queue":"Open queue", true, () -> {
            String value = input.getText().toString();
            if (!value.matches("[0-9]{6}")) {
                input.setError("Enter six digits.");
                return;
            }
            if (create && !value.equals(confirm.getText().toString())) {
                confirm.setError("PINs do not match.");
                return;
            }
            if (create) pin.save(value);
            else if (!pin.accepts(value)) {
                input.setText("");
                input.setError("Incorrect PIN.");
                return;
            }
            unlocked = true;
            show(Screen.QUEUE);
        });
        gap(page, 12);
        body(page, "Staff access locks when you switch tabs or leave the app.");
    }

    private void kitchen() {
        List<Canteen.Ticket> waiting = db.tickets(true);
        LinearLayout bar = box(page, true);
        flex(label(bar, "Kitchen", 30, INK, true));
        TextView lock = label(bar, "Lock", 15, GREEN, true);
        action(lock, MINT, 26, () -> show(Screen.STAFF));
        pad(lock, 20, 15);
        body(page, waiting.size() + " active   ·   Earliest pickup first");
        gap(page, 12);
        button(page, "Manage availability", false, () -> show(Screen.STOCK));
        gap(page, 14);
        if (waiting.isEmpty()) empty("All caught up", "New tickets will appear here after checkout.");
        for (Canteen.Ticket t:waiting) {
            LinearLayout c = card(page), row = box(c, true);
            flex(label(row, t.number() + "   " + t.alias, 20, INK, true));
            status(row, t);
            body(c, "Pickup  " + time(t.pickup));
            gap(c, 16);
            lines(c, t);
            gap(c, 12);
            String[] next = {"Start preparing", "Mark ready", "Confirm cash and collection"};
            button(c, next[t.state], true, () -> {
                if (t.state == 2) confirmChange(t, false);
                else { db.advance(t, false); show(Screen.QUEUE); }
            });
            if (t.state == 0) button(c, "Cancel ticket", false, () -> confirmChange(t, true));
            gap(page, 12);
        }
    }

    private void confirmChange(Canteen.Ticket t, boolean cancel) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(cancel?"Cancel " + t.number() + "?":"Collect Rs " + t.total + "?")
                .setMessage(cancel?"The ticket will leave the kitchen queue.":"Confirm cash received and food handed over for " + t.number() + ".")
                .setNegativeButton("Go back", null)
                .setPositiveButton(cancel?"Cancel ticket":"Confirm", (dialog, which) -> {
                    if (unlocked) {
                        db.advance(t, cancel);
                        show(Screen.QUEUE);
                    }
                }).show();
    }

    private void stock() {
        back("Kitchen", () -> show(Screen.QUEUE));
        heading("Availability", "Turn off a dish to mark it sold out.");
        for (Dish d : Dish.MENU) {
            LinearLayout c = box(page, true);
            c.setBackground(round(WHITE, 20));
            pad(c, 10, 10);
            photo(c, d, 52, 52, 12);
            TextView name = label(c, d.name, 16, INK, true);
            flex(name);
            pad(name, 10, 0);
            com.google.android.material.materialswitch.MaterialSwitch toggle =
                    new com.google.android.material.materialswitch.MaterialSwitch(this);
            toggle.setContentDescription(d.name + " available");
            toggle.setChecked(!db.sold(d));
            toggle.setOnCheckedChangeListener((v, checked) -> db.setSold(d, !checked));
            c.addView(toggle, lp(WRAP, dp(48)));
            gap(page, 8);
        }
    }
}
