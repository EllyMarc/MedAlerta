package com.example.medalerta.data.repository;

import com.example.medalerta.data.demo.DemoAnalysisRules;
import java.util.Collection;

/** Fonte exclusivamente demonstrativa. Não representa evidência clínica. */
public final class DemoAnalysisRepository {
    private DemoAnalysisRepository() {}
    public static boolean hasRegisteredInteraction(Collection<String> ids) {
        return DemoAnalysisRules.hasRegisteredInteraction(ids);
    }
    public static boolean isSupportedMedication(String id) {
        return DemoAnalysisRules.isSupportedMedication(id);
    }
}
