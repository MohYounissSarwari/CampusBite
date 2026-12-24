package pk.campusbite;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLooper;

import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.TimeUnit;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w393dp-h852dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class OrderingFlowTest {
    private MainActivity activity;
    private final ShadowLooper main = org.robolectric.Shadows.shadowOf(Looper.getMainLooper());

    private View find(View v, String text) {
        if (text.contentEquals(String.valueOf(v.getContentDescription()))) return v;
        if (v instanceof TextView && text.contentEquals(((TextView)v).getText())) return v;
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)v;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private View visible(String text) {
        View result = find(activity.findViewById(R.id.content), text);
        assertNotNull("Missing " + text, result);
        return result;
    }

    private void tap(String text) {
        View view = visible(text);
        while (!view.isClickable()) view = (View)view.getParent();
        assertTrue(view.performClick());
    }

    private EditText field(String hint) {
        return activity.findViewById(R.id.content).findViewWithTag(hint);
    }

    private void tab(int id) {
        activity.findViewById(id).performClick();
    }

    /** Optionally export the actual activity content without simulator chrome. */
    private void capture(String file) throws Exception {
        String dir = System.getProperty("captureDir", "");
        if (dir.isEmpty()) return;
        main.idleFor(320, TimeUnit.MILLISECONDS);
        View root = activity.findViewById(R.id.root);
        int w = root.getWidth(), h = root.getHeight();
        assertTrue(w > 0 && h > 0);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(ScreenActivity.PAPER);
        root.draw(canvas);
        File folder = new File(dir);
        folder.mkdirs();
        try (FileOutputStream out = new FileOutputStream(new File(folder, file + ".png"))) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        bitmap.recycle();
    }

    @Test
    @Config(sdk = 34, qualifiers = "w320dp-h568dp-xhdpi")
    public void compactCheckoutSurvivesRecreationAndBack() {
        try (ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            activity = controller.get();
            main.idleFor(1400, TimeUnit.MILLISECONDS);
            tap("Add Chicken Wrap");
            tab(R.id.bag);
            tap("Checkout");
            field("Pickup name").setText("Sana");
            field("Kitchen note (optional)").setText("Extra sauce");
            tap("60 min");
            controller.recreate();
            activity = controller.get();
            assertEquals("Sana", field("Pickup name").getText().toString());
            assertEquals("Extra sauce", field("Kitchen note (optional)").getText().toString());
            assertTrue(visible("60 min").isSelected());
            activity.getOnBackPressedDispatcher().onBackPressed();
            visible("Your bag");
            tap("Decrease quantity");
            visible("Nothing here yet");
        }
    }

    @Test public void studentAndOperatorUseTheSameTicket() throws Exception {
        try (ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            activity = controller.get();
            capture("01-splash");
            main.idleFor(1400, TimeUnit.MILLISECONDS);
            visible("Explore the menu");
            capture("02-menu");
            tap("Drinks");
            field("Search the menu").setText("iced");
            visible("Iced Latte");
            capture("03-search");
            tap("Add Iced Latte");
            field("Search the menu").setText("");
            tap("All");
            tap("Chicken Wrap");
            capture("04-details");
            tap("Add to bag   ·   Rs 320");
            visible("Rs 540");
            capture("05-bag");
            tap("Checkout");
            tap("Place order");
            assertNotNull(field("Pickup name").getError());
            field("Pickup name").setText("Ayesha");
            field("Kitchen note (optional)").setText("No mayo, please");
            tap("30 min");
            capture("06-checkout");
            tap("Place order");
            visible("Queued");
            capture("07-ticket");
            tab(R.id.orders);
            visible("Pickup tickets");
            capture("08-orders");
            tab(R.id.staff);
            field("Staff PIN").setText("483201");
            field("Repeat PIN").setText("483201");
            tap("Save PIN and open queue");
            visible("Start preparing");
            capture("09-kitchen");
            tap("Start preparing");
            tap("Mark ready");
            tap("Manage availability");
            android.widget.CompoundButton available =
                    (android.widget.CompoundButton) visible("Chicken Wrap available");
            assertTrue(available.isChecked());
            available.performClick();
            assertFalse(available.isChecked());
            capture("10-stock");
            tab(R.id.menu);
            visible("Sold out");
            tab(R.id.staff);
            visible("Staff sign-in");
            tab(R.id.orders);
            visible("Ready");
            tap("Ready");
            visible("Your order is ready at the counter.");
            capture("11-ready");
        }
    }
}
