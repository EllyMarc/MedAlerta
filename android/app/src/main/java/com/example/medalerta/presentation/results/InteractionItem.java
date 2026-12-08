package com.example.medalerta.presentation.results;

import com.example.medalerta.R;

import java.io.Serializable;

public final class InteractionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Severity {
        MILD(R.string.med_severity_leve, R.color.med_leve, R.drawable.med_bg_leve),
        MODERATE(R.string.med_severity_moderada, R.color.med_moderada, R.drawable.med_bg_moderada),
        SEVERE(R.string.med_severity_grave, R.color.med_grave, R.drawable.med_bg_grave);

        public final int label;
        public final int color;
        public final int background;

        Severity(int label, int color, int background) {
            this.label = label;
            this.color = color;
            this.background = background;
        }
    }

    public final Severity severity;
    public final String firstMedication;
    public final String secondMedication;
    public final String ingredients;
    public final String description;
    public final String consequences;
    public final String recommendations;
    public final String source;

    public InteractionItem(Severity severity, String firstMedication, String secondMedication, String ingredients,
                           String description, String consequences, String recommendations,
                           String source) {
        this.severity = severity;
        this.firstMedication = firstMedication;
        this.secondMedication = secondMedication;
        this.ingredients = ingredients;
        this.description = description;
        this.consequences = consequences;
        this.recommendations = recommendations;
        this.source = source;
    }
}
