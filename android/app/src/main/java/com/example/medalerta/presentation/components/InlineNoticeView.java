package com.example.medalerta.presentation.components;
import com.example.medalerta.R;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

/** A reusable inline notice whose children are private to this instance. */
public class InlineNoticeView extends FrameLayout {
    private final TextView titleView;
    private final TextView messageView;

    public InlineNoticeView(Context context) {
        this(context, null);
    }

    public InlineNoticeView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public InlineNoticeView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        View content = LayoutInflater.from(context).inflate(
                R.layout.component_notice_inline, this, false);
        addView(content);
        titleView = content.findViewById(R.id.textNoticeTitle);
        messageView = content.findViewById(R.id.textNoticeMessage);
        // These TextViews are updated through instance references, not global IDs.
        titleView.setId(View.NO_ID);
        messageView.setId(View.NO_ID);
    }

    public void setNotice(CharSequence title, CharSequence message) {
        titleView.setText(title);
        messageView.setText(message);
    }
}
