package com.example.bagfare;

import android.os.Bundle;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Rect;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.RelativeSizeSpan;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity {

    LinearLayout root, body;
    EditText weight, rate;
    RadioButton business;
    TextView result;

    static final String URL =
            "https://github.com/nurnajwa430/BagGo-ICT602";

    final int navy = 0xFF172B46;
    final int red = 0xFFB32636;
    final int beige = 0xFFF4E8D6;
    final int white = 0xFFFFFFFF;

    private final OnBackPressedCallback aboutBack =
            new OnBackPressedCallback(false) {
                @Override
                public void handleOnBackPressed() {
                    form();
                }
            };

    int dp(int n) {
        return Math.round(
                getResources().getDisplayMetrics().density * n);
    }

    GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    @Override
    public void onCreate(Bundle state) {

        super.onCreate(state);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(beige);
        setContentView(root);

        WindowCompat.getInsetsController(getWindow(), root)
                .setAppearanceLightStatusBars(true);

        WindowCompat.getInsetsController(getWindow(), root)
                .setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, i) -> {

            Insets b = i.getInsets(
                    WindowInsetsCompat.Type.systemBars());

            v.setPadding(b.left, b.top, b.right, b.bottom);
            return i;
        });

        Toolbar bar = new Toolbar(this);

        bar.setBackgroundColor(navy);
        bar.setTitleTextColor(white);
        bar.setTitle("BagGo");

        root.addView(bar);

        SpannableString shareTitle =
                new SpannableString("Share");

        shareTitle.setSpan(
                new ForegroundColorSpan(white),
                0, shareTitle.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        bar.getMenu().add(0, 1, 0, shareTitle)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        bar.getMenu().add(0, 2, 1, "About");

        if (bar.getOverflowIcon() != null) {
            bar.getOverflowIcon().setTint(white);
        }

        bar.setOnMenuItemClickListener(m -> {

            if (m.getItemId() == 1) {
                share();
            } else {
                about();
            }

            return true;
        });

        ScrollView scroll = new ScrollView(this);

        scroll.setFillViewport(true);
        scroll.setBackgroundColor(beige);

        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f));

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setBackgroundColor(beige);
        body.setPadding(dp(20), dp(16), dp(20), dp(40));

        scroll.addView(body);

        getOnBackPressedDispatcher()
                .addCallback(this, aboutBack);

        form();
    }

    void form() {

        aboutBack.setEnabled(false);
        body.removeAllViews();

        getLayoutInflater().inflate(
                R.layout.form_visit, body, true);

        weight = body.findViewById(R.id.weight);
        rate = body.findViewById(R.id.rate);
        business = body.findViewById(R.id.business);
        result = body.findViewById(R.id.result);

        Button calculateButton =
                body.findViewById(R.id.calculateFee);

        applyTheme(body);

        LinearLayout formLayout =
                (LinearLayout) body.getChildAt(0);

        boolean hasHeading = false;

        for (int i = 0; i < formLayout.getChildCount(); i++) {

            View child = formLayout.getChildAt(i);

            if (child instanceof TextView) {

                TextView text = (TextView) child;

                if ("Baggage Fee Calculator"
                        .equals(text.getText().toString())) {
                    hasHeading = true;
                    break;
                }
            }
        }

        if (!hasHeading) {

            TextView heading = new TextView(this);

            heading.setText("Baggage Fee Calculator");
            heading.setTextSize(24);
            heading.setTextColor(navy);
            heading.setTypeface(null, Typeface.BOLD);
            heading.setGravity(android.view.Gravity.CENTER);
            heading.setPadding(0, dp(4), 0, dp(8));

            formLayout.addView(heading, 0);
        }

        calculateButton.setMinHeight(dp(52));
        calculateButton.setTextSize(16);
        calculateButton.setText("Calculate Fee");
        calculateButton.setAllCaps(false);

        addSpacing(calculateButton, 10, 10);

        result.setBackground(rounded(navy, 14));
        result.setTextColor(white);
        result.setTextSize(16);
        result.setPadding(dp(16), dp(14), dp(16), dp(14));
        result.setLineSpacing(dp(2), 1f);

        addSpacing(result, 4, 16);

        result.setText("Your estimate will appear here.");

        calculateButton.setOnClickListener(
                view -> calculate());
    }

    void addSpacing(View view, int top, int bottom) {

        ViewGroup.LayoutParams params = view.getLayoutParams();

        if (params instanceof ViewGroup.MarginLayoutParams) {

            ViewGroup.MarginLayoutParams margin =
                    (ViewGroup.MarginLayoutParams) params;

            margin.topMargin =
                    Math.max(margin.topMargin, dp(top));

            margin.bottomMargin =
                    Math.max(margin.bottomMargin, dp(bottom));

            view.setLayoutParams(margin);
        }
    }

    void applyTheme(View view) {

        if (view instanceof ViewGroup) {

            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                applyTheme(group.getChildAt(i));
            }

        } else if (view instanceof RadioButton) {

            RadioButton radio = (RadioButton) view;

            radio.setTextColor(navy);
            radio.setTextSize(16);
            radio.setMinHeight(dp(48));

            radio.setButtonTintList(
                    new ColorStateList(
                            new int[][]{
                                    new int[]{
                                            android.R.attr.state_checked
                                    },
                                    new int[]{}
                            },
                            new int[]{red, navy}
                    )
            );

        } else if (view instanceof EditText) {

            EditText input = (EditText) view;

            input.setTextColor(navy);
            input.setHintTextColor(0xFF666666);
            input.setTextSize(16);
            input.setBackgroundTintList(null);

            GradientDrawable inputShape = rounded(white, 10);

            inputShape.setStroke(dp(1), 0xFFD7CCBA);

            input.setBackground(inputShape);
            input.setPadding(dp(14), dp(10), dp(14), dp(10));
            input.setMinHeight(dp(50));

            addSpacing(input, 4, 10);

        } else if (view instanceof Button) {

            Button btn = (Button) view;

            btn.setBackgroundTintList(
                    ColorStateList.valueOf(red));

            btn.setTextColor(white);

        } else if (view instanceof TextView) {

            TextView text = (TextView) view;

            text.setTextColor(navy);

            String content = text.getText().toString();

            if (content.equals("Checked baggage (kg)")
                    || content.equals("Ticket class")
                    || content.equals("Rate per kg (RM)")) {

                text.setTextSize(16);
                text.setTypeface(null, Typeface.BOLD);

                addSpacing(text, 6, 2);

            } else if (content.startsWith("Enter")) {

                text.setTextSize(14);
                text.setGravity(android.view.Gravity.CENTER);

                addSpacing(text, 4, 10);
            }
        }
    }

    TextView label(String text) {

        TextView v = new TextView(this);

        v.setText(text);
        v.setTextSize(16);
        v.setTextColor(navy);
        v.setPadding(0, dp(8), 0, dp(8));

        body.addView(v);

        return v;
    }

    void button(String title, Runnable task) {

        Button b = new Button(this);

        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(16);

        b.setBackgroundTintList(
                ColorStateList.valueOf(red));

        b.setTextColor(white);
        b.setMinHeight(dp(48));

        body.addView(b);

        addSpacing(b, 16, 8);

        b.setOnClickListener(v -> task.run());
    }

    BigDecimal read(EditText field) {

        try {

            BigDecimal n = new BigDecimal(
                    field.getText().toString().trim());

            if (n.signum() >= 0) {
                field.setError(null);
                return n;
            }

        } catch (NumberFormatException ignored) {
            // Invalid input
        }

        field.setError(
                "Enter zero or a positive number, e.g. 12.5");

        field.requestFocus();

        return null;
    }

    String money(BigDecimal value) {

        return value.setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    void calculate() {

        result.setText(
                "Enter valid details to calculate your fee.");

        BigDecimal kg = read(weight);

        if (kg == null) return;

        BigDecimal price = read(rate);

        if (price == null) return;

        BigDecimal limit = BigDecimal.valueOf(
                business.isChecked() ? 40 : 20);

        BigDecimal excess = kg.subtract(limit)
                .max(BigDecimal.ZERO);

        BigDecimal fee = excess.multiply(price);

        BigDecimal total = fee.multiply(
                new BigDecimal("1.08"));

        String totalAmount = "RM " + money(total);

        String output =
                "FEE SUMMARY\n\n"
                        + "Excess weight: "
                        + excess.stripTrailingZeros().toPlainString()
                        + " kg\n"
                        + "Excess charge: RM "
                        + money(fee)
                        + "\n"
                        + "Total payable (incl. 8% tax)\n"
                        + totalAmount;

        SpannableString styled =
                new SpannableString(output);

        styled.setSpan(
                new StyleSpan(Typeface.BOLD),
                0,
                "FEE SUMMARY".length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        styled.setSpan(
                new RelativeSizeSpan(1.15f),
                0,
                "FEE SUMMARY".length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        int amountStart =
                output.length() - totalAmount.length();

        styled.setSpan(
                new StyleSpan(Typeface.BOLD),
                amountStart,
                output.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        styled.setSpan(
                new RelativeSizeSpan(1.6f),
                amountStart,
                output.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        styled.setSpan(
                new ForegroundColorSpan(beige),
                amountStart,
                output.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        result.setText(styled);

        View focused = getCurrentFocus();

        if (focused != null) {

            InputMethodManager keyboard =
                    (InputMethodManager)
                            getSystemService(INPUT_METHOD_SERVICE);

            if (keyboard != null) {
                keyboard.hideSoftInputFromWindow(
                        focused.getWindowToken(), 0);
            }

            focused.clearFocus();
        }

        result.post(() ->
                result.requestRectangleOnScreen(
                        new Rect(
                                0,
                                0,
                                result.getWidth(),
                                result.getHeight() + dp(32)),
                        false));
    }

    void about() {

        aboutBack.setEnabled(true);

        body.removeAllViews();

        TextView heading = label("About BagGo");

        heading.setTextSize(26);
        heading.setTypeface(null, Typeface.BOLD);

        label("Excess Baggage Fee Calculator");

        label("A mobile application developed for ICT602.");

        label("Developer: NUR NAJWA AIMAN BINTI MOHAMMAD NOR");

        label("Group: D1CDCS240/5B");

        label("Student number: 2024672302");

        label("Programme code: CDCS240");

        label("Copyright 2026 NUR NAJWA AIMAN BINTI MOHAMMAD NOR");

        TextView link = label(URL);

        android.text.util.Linkify.addLinks(
                link,
                android.text.util.Linkify.WEB_URLS);

        link.setLinkTextColor(red);

        link.setMovementMethod(
                android.text.method.LinkMovementMethod
                        .getInstance());

        button("Back to calculator", this::form);
    }

    void share() {

        Intent send = new Intent(Intent.ACTION_SEND);

        send.setType("text/plain");

        send.putExtra(Intent.EXTRA_TEXT, URL);

        startActivity(
                Intent.createChooser(send, "Share BagGo"));
    }
}