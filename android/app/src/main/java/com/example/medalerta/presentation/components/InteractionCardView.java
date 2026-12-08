package com.example.medalerta.presentation.components;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.medalerta.R;
import com.example.medalerta.presentation.results.InteractionItem;

public final class InteractionCardView extends LinearLayout {
    private final TextView badge;
    private final TextView pair;
    private final TextView details;

    public InteractionCardView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setMinimumHeight(dp(110));
        setBackgroundResource(R.drawable.med_bg_interaction);
        setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        setFocusable(true);

        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            setForeground(ContextCompat.getDrawable(context, ripple.resourceId));
        }

        badge = textView(13);
        badge.setMinimumHeight(dp(32));
        badge.setGravity(Gravity.CENTER);
        badge.setPaddingRelative(dp(12), dp(8), dp(12), dp(8));
        addView(badge, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        pair = textView(16);
        pair.setTextColor(ContextCompat.getColor(context, R.color.med_ink));
        addLabel(pair, LayoutParams.MATCH_PARENT);

        details = textView(14);
        details.setText(R.string.med_interaction_details);
        addLabel(details, LayoutParams.WRAP_CONTENT);
    }

    public void bind(InteractionItem interaction, OnClickListener onOpen) {
        int color = ContextCompat.getColor(getContext(), interaction.severity.color);
        badge.setText(interaction.severity.label);
        badge.setTextColor(color);
        badge.setBackgroundResource(interaction.severity.background);
        pair.setText(getContext().getString(R.string.med_interaction_pair,
                interaction.firstMedication, interaction.secondMedication));
        details.setTextColor(color);
        setOnClickListener(onOpen);
    }

    private TextView textView(int size) {
        TextView view = new TextView(getContext());
        view.setTextSize(size);
        view.setTypeface(ResourcesCompat.getFont(getContext(), R.font.inter_semibold));
        view.setIncludeFontPadding(false);
        return view;
    }

    private void addLabel(TextView label, int width) {
        LayoutParams params = new LayoutParams(width, LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        addView(label, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
