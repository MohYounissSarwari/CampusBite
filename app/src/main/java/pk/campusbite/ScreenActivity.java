package pk.campusbite;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.Editable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.imageview.ShapeableImageView;
import java.util.function.Consumer;

/** Small view factories keep typography, touch sizes and spacing consistent across screens. */
abstract class ScreenActivity extends AppCompatActivity {
    static final int INK = 0xff142f26, GREEN = 0xff075a43, MUTED = 0xff50665b, MINT = 0xffd8f5e3,
            LIME = 0xffd5f882, PAPER = 0xfff8f9f4, WHITE = Color.WHITE, ALERT = 0xffa53421, SOFT = 0xffedf1eb;
    static final int FULL = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    LinearLayout page;
    ScrollView scroll;
    int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    void gap(LinearLayout parent, int height) {
        parent.addView(new Space(this), lp(FULL, dp(height)));
    }

    void pad(View v, int x, int y) {
        v.setPadding(dp(x), dp(y), dp(x), dp(y));
    }

    void flex(View view) {
        view.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1));
    }

    GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    void action(View view, int color, int radius, Runnable click) {
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x25075a43), round(color, radius), round(WHITE, radius)));
        view.setOnClickListener(v -> click.run());
        view.setFocusable(true);
    }

    LinearLayout box(LinearLayout parent, boolean row) {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if (row) v.setGravity(Gravity.CENTER_VERTICAL);
        if (parent != null) parent.addView(v, lp(FULL, WRAP));
        return v;
    }

    LinearLayout card(LinearLayout parent) {
        LinearLayout v = box(parent, false);
        v.setBackground(round(WHITE, 22));
        pad(v, 16, 16);
        return v;
    }

    TextView label(LinearLayout parent, String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setIncludeFontPadding(false);
        v.setTypeface(Typeface.create("sans-serif", bold?Typeface.BOLD:Typeface.NORMAL));
        if (size >= 24) v.setLetterSpacing(-0.035f);
        parent.addView(v, lp(WRAP, WRAP));
        return v;
    }

    void eyebrow(LinearLayout parent, String text) {
        TextView v = label(parent, text, 12, GREEN, true);
        v.setLetterSpacing(.11f);
    }

    void body(LinearLayout parent, String text) {
        gap(parent, 6);
        label(parent, text, 15, MUTED, false).setLineSpacing(dp(3), 1);
    }

    void heading(String title, String subtitle) {
        label(page, title, 30, INK, true);
        if (!subtitle.isEmpty()) body(page, subtitle);
        gap(page, 20);
    }

    void back(String text, Runnable click) {
        LinearLayout bar = box(page, true);
        icon(bar, R.drawable.ic_back, "Go back", SOFT, click);
        TextView v = label(bar, text, 17, INK, true);
        pad(v, 12, 0);
        gap(page, 18);
    }

    MaterialButton button(LinearLayout parent, String text, boolean primary, Runnable click) {
        MaterialButton b = new MaterialButton(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setMinHeight(dp(60));
        b.setTextSize(16);
        b.setCornerRadius(dp(28));
        b.setTextColor(primary?WHITE:GREEN);
        b.setBackgroundTintList(ColorStateList.valueOf(primary?GREEN:MINT));
        b.setOnClickListener(v -> click.run());
        parent.addView(b, lp(FULL, WRAP));
        return b;
    }

    ImageButton icon(LinearLayout parent, int image, String alt, int color, Runnable click) {
        ImageButton b = new ImageButton(this);
        b.setImageResource(image);
        b.setContentDescription(alt);
        b.setImageTintList(ColorStateList.valueOf(GREEN));
        action(b, color, 24, click);
        parent.addView(b, lp(dp(48), dp(48)));
        return b;
    }

    ShapeableImageView photo(LinearLayout parent, Dish d, int width, int height, int radius) {
        ShapeableImageView image = new ShapeableImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImageResource(d.image);
        image.setShapeAppearanceModel(image.getShapeAppearanceModel().toBuilder().setAllCornerSizes(dp(radius)).build());
        parent.addView(image, lp(width == FULL?FULL:dp(width), dp(height)));
        return image;
    }

    TextInputEditText field(LinearLayout parent, String hint, String value, int type, int max, Consumer<String> update) {
        TextInputLayout frame = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        frame.setHint(hint);
        int r = dp(16);
        frame.setBoxCornerRadii(r, r, r, r);
        TextInputEditText edit = new TextInputEditText(frame.getContext());
        edit.setInputType(type);
        edit.setSingleLine(true);
        edit.setFilters(new InputFilter[]{
            new InputFilter.LengthFilter(max)
        });
        edit.setText(value);
        edit.setTag(hint);
        edit.setSaveEnabled(false);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            edit.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        }
        edit.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                update.accept(s.toString());
            }
        });
        frame.addView(edit, lp(FULL, WRAP));
        if (type == InputType.TYPE_CLASS_TEXT) {
            frame.setStartIconDrawable(R.drawable.ic_search);
            frame.setEndIconMode(TextInputLayout.END_ICON_CLEAR_TEXT);
        }
        parent.addView(frame, lp(FULL, WRAP));
        return edit;
    }

    void choices(LinearLayout parent, String[] names, String selected, Consumer<String> change) {
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        LinearLayout row = box(null, true);
        strip.addView(row);
        parent.addView(strip, lp(FULL, WRAP));
        for (String name:names) {
            boolean active = name.equals(selected);
            TextView t = label(row, name, 14, active?WHITE:INK, true);
            t.setGravity(Gravity.CENTER);
            t.setSelected(active);
            t.setMinHeight(dp(48));
            action(t, active?GREEN:SOFT, 25, () -> change.accept(name));
            pad(t, names.length > 3 ? 12 : 17, 10);
            ((LinearLayout.LayoutParams) t.getLayoutParams()).setMarginEnd(dp(7));
            if (active) strip.post(() -> strip.scrollTo(Math.max(0, t.getRight()-strip.getWidth() + dp(12)), 0));
        }
    }

    void amount(LinearLayout parent, String name, int cost) {
        LinearLayout line = box(parent, true);
        flex(label(line, name, 17, INK, true));
        label(line, "Rs " + cost, 19, GREEN, true);
    }

    void empty(String title, String message) {
        LinearLayout c = card(page);
        label(c, title, 20, INK, true);
        body(c, message);
    }

    void notifyUser(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
