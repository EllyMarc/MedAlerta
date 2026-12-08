package com.example.medalerta.data.demo;

import java.util.Collection;

/** Regras exclusivamente fictícias do protótipo. Não contém conhecimento clínico. */
public final class DemoAnalysisRules {
    private DemoAnalysisRules() {}

    public static boolean isSupportedMedication(String id) {
        return "A".equals(id) || "B".equals(id) || "C".equals(id);
    }

    /** A única interação cadastrada na amostra é A + B. */
    public static boolean hasRegisteredInteraction(Collection<String> ids) {
        return ids != null && ids.contains("A") && ids.contains("B");
    }
}
