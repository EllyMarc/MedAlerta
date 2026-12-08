package com.example.medalerta.presentation.components;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.medalerta.R;
import com.google.android.material.button.MaterialButton;

public class MedicationRowView extends LinearLayout {
    private final TextView nameView;
    private final TextView ingredientView;
    private final MaterialButton action;

    public MedicationRowView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setBackgroundColor(ContextCompat.getColor(context, R.color.med_white));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(71));
        row.setPaddingRelative(dp(12), dp(8), dp(23), dp(8));
        addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(VERTICAL);
        row.addView(labels, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));

        nameView = new TextView(context);
        nameView.setTypeface(ResourcesCompat.getFont(context, R.font.inter_semibold));
        nameView.setTextSize(16);
        nameView.setTextColor(ContextCompat.getColor(context, R.color.med_ink));
        labels.addView(nameView,
                new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        ingredientView = new TextView(context);
        ingredientView.setTypeface(ResourcesCompat.getFont(context, R.font.inter_regular));
        ingredientView.setTextSize(13);
        ingredientView.setTextColor(ContextCompat.getColor(context, R.color.med_muted));
        LayoutParams ingredientParams = new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        ingredientParams.topMargin = dp(4);
        labels.addView(ingredientView, ingredientParams);

        action = new MaterialButton(context, null, R.attr.medicationRowButtonStyle);
        LayoutParams actionParams = new LayoutParams(dp(48), dp(48));
        actionParams.setMarginStart(dp(12));
        row.addView(action, actionParams);

        View divider = new View(context);
        divider.setBackgroundColor(ContextCompat.getColor(context, R.color.med_line));
        divider.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(divider, new LayoutParams(LayoutParams.MATCH_PARENT, dp(1)));
    }

    public void setMedication(CharSequence name, CharSequence ingredient) {
        nameView.setText(name);
        ingredientView.setText(ingredient);
    }

    public void setAction(CharSequence label, CharSequence description, OnClickListener listener) {
        action.setText(label);
        action.setContentDescription(description);
        action.setOnClickListener(listener);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
