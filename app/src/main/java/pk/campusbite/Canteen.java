package pk.campusbite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/** Single-terminal store. Prices are whole Pakistani rupees throughout. */
final class Canteen extends SQLiteOpenHelper {
    static final String[] STATES = {"Queued", "Preparing", "Ready", "Collected", "Cancelled"};
    static final int LIMIT = 10;
    Canteen(Context context) {
        super(context, "canteen.db", null, 1);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bag (dish TEXT PRIMARY KEY, qty INTEGER NOT NULL CHECK(qty BETWEEN 1 AND 10))");
        db.execSQL("CREATE TABLE sold (dish TEXT PRIMARY KEY)");
        db.execSQL("CREATE TABLE tickets (id INTEGER PRIMARY KEY AUTOINCREMENT, alias TEXT NOT NULL, "
                 + "note TEXT NOT NULL, placed INTEGER NOT NULL, pickup INTEGER NOT NULL, "
                 + "total INTEGER NOT NULL, summary TEXT NOT NULL, state INTEGER DEFAULT 0)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Missing database migration");
    }

    void setSold(Dish dish, boolean sold) {
        if (sold) getWritableDatabase().execSQL("INSERT OR IGNORE INTO sold VALUES (?)", new Object[]{
            dish.key
        });
        else getWritableDatabase().delete("sold", "dish=?", new String[]{dish.key});
    }

    boolean sold(Dish dish) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT 1 FROM sold WHERE dish=?", new String[]{dish.key})) {
            return c.moveToFirst();
        }
    }

    void quantity(Dish dish, int value) {
        if (value < 0 || value > LIMIT) throw new IllegalArgumentException("Limit is 10 per item.");
        SQLiteDatabase db = getWritableDatabase();
        String[] keys = {dish.key};
        if (value == 0) {
            db.delete("bag", "dish=?", keys);
            return;
        }
        // Keep the insertion order stable while the user edits the bag.
        ContentValues change = new ContentValues();
        change.put("qty", value);
        if (db.update("bag", change, "dish=?", keys) == 0) {
            change.put("dish", dish.key);
            db.insertOrThrow("bag", null, change);
        }
    }

    static final class Bag {
        final Map<Dish, Integer> lines = new LinkedHashMap<>();
        int count, total, minutes;
        boolean blocked;
        int qty(Dish dish) { return lines.getOrDefault(dish, 0); }
    }

    Bag bag() {
        Bag b = new Bag();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT b.dish,b.qty,s.dish FROM bag b LEFT JOIN sold s ON s.dish=b.dish ORDER BY b.rowid", null)) {
            while (c.moveToNext()) {
                Dish d = Dish.find(c.getString(0));
                int qty = c.getInt(1);
                b.lines.put(d, qty);
                b.count += qty;
                b.total += qty * d.price;
                b.minutes = Math.max(b.minutes, d.minutes);
                b.blocked |= !c.isNull(2);
            }
        }
        return b;
    }

    static boolean validAlias(String alias) {
        return alias != null && alias.trim().matches("(?=.*[\\p{L}])[\\p{L}\\p{M}0-9 .'-]{2,24}");
    }

    long place(String alias, String note, int delay) {
        if (!validAlias(alias)) throw new IllegalArgumentException("Enter a name with 2–24 characters and at least one letter.");
        if (note.length() > 100) throw new IllegalArgumentException("Use 100 characters or fewer.");
        if (delay != 0 && delay != 30 && delay != 60) throw new IllegalArgumentException("Choose a pickup time.");
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Bag b = bag();
            if (b.count == 0) throw new IllegalStateException("Your bag is empty.");
            if (b.blocked) throw new IllegalStateException("Remove sold-out items before ordering.");
            StringBuilder lines = new StringBuilder();
            for (Dish d : b.lines.keySet()) {
                lines.append(b.qty(d)).append(" × ").append(d.name).append("   ·   Rs ")
                        .append(b.qty(d) * d.price).append("\n");
            }
            long now = System.currentTimeMillis();
            ContentValues ticket = new ContentValues();
            ticket.put("alias", alias.trim());
            ticket.put("note", note.trim());
            ticket.put("placed", now);
            ticket.put("pickup", now + 60000L * Math.max(delay, b.minutes));
            ticket.put("total", b.total);
            ticket.put("summary", lines.toString().trim());
            long id = db.insertOrThrow("tickets", null, ticket);
            db.delete("bag", null, null);
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    static final class Ticket {
        final long id, placed, pickup;
        final String alias, note, summary;
        final int total, state;
        Ticket(Cursor c) {
            id = c.getLong(0);
            alias = c.getString(1);
            note = c.getString(2);
            placed = c.getLong(3);
            pickup = c.getLong(4);
            total = c.getInt(5);
            summary = c.getString(6);
            state = c.getInt(7);
        }
        String number() {
            return String.format(Locale.US, "#%03d", id);
        }
        String status() { return STATES[state]; }
    }

    private static final String SELECT = "SELECT id,alias,note,placed,pickup,total,summary,state FROM tickets ";
    Ticket ticket(long id) {
        try (Cursor c = getReadableDatabase().rawQuery(SELECT + "WHERE id=?", new String[]{String.valueOf(id)})) {
            if (!c.moveToFirst()) throw new IllegalArgumentException("Unknown ticket");
            return new Ticket(c);
        }
    }

    List<Ticket> tickets(boolean kitchen) {
        List<Ticket> result = new ArrayList<>();
        String order = kitchen ? "WHERE state<3 ORDER BY pickup,id" : "ORDER BY id DESC LIMIT 40";
        try (Cursor c = getReadableDatabase().rawQuery(SELECT + order, null)) {
            while (c.moveToNext()) result.add(new Ticket(c));
        }
        return result;
    }

    // A stale button cannot skip a stage or reopen a completed ticket.
    boolean advance(Ticket ticket, boolean cancel) {
        if (ticket.state >= 3 || (cancel && ticket.state != 0)) return false;
        ContentValues values = new ContentValues();
        values.put("state", cancel ? 4 : ticket.state + 1);
        return getWritableDatabase().update("tickets", values, "id=? AND state=?",
                new String[]{String.valueOf(ticket.id), String.valueOf(ticket.state)}) == 1;
    }
}
