package com.example.medalerta.presentation.analysis;

import java.io.Serializable;

public final class MedicationOption implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;
    public final String name;
    public final String ingredientId;
    public final String ingredient;

    public MedicationOption(String id, String name, String ingredientId, String ingredient) {
        this.id = id;
        this.name = name;
        this.ingredientId = ingredientId;
        this.ingredient = ingredient;
    }
}
