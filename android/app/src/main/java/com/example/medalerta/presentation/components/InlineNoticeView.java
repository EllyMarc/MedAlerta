package com.example.medalerta.presentation.components;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.medalerta.R;

public class InlineNoticeView extends LinearLayout {
    private final TextView titleView;
    private final TextView messageView;

    public InlineNoticeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setMinimumHeight(dp(61));
        setBackgroundResource(R.drawable.med_bg_notice);
        setPaddingRelative(dp(16), dp(12), dp(16), dp(12));

        titleView = new TextView(context);
        titleView.setTypeface(ResourcesCompat.getFont(context, R.font.inter_semibold));
        titleView.setTextSize(14);
        titleView.setIncludeFontPadding(false);
        titleView.setTextColor(ContextCompat.getColor(context, R.color.med_primary));
        addView(titleView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        messageView = new TextView(context);
        messageView.setTypeface(ResourcesCompat.getFont(context, R.font.inter_regular));
        messageView.setTextSize(13);
        messageView.setIncludeFontPadding(false);
        messageView.setTextColor(ContextCompat.getColor(context, R.color.med_primary));
        LayoutParams messageParams = new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        messageParams.topMargin = dp(4);
        addView(messageView, messageParams);
    }

    public void setNotice(CharSequence title, CharSequence message) {
        titleView.setText(title);
        messageView.setText(message);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
