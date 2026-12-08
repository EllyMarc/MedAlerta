package com.example.medalerta.data.demo;

import android.content.Context;

import com.example.medalerta.R;
import com.example.medalerta.presentation.analysis.MedicationOption;
import com.example.medalerta.presentation.results.InteractionItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class DemoData {
    private final Context context;

    public DemoData(Context context) {
        this.context = context;
    }

    public List<MedicationOption> search(String query, Collection<MedicationOption> selected) {
        List<MedicationOption> catalog = new ArrayList<>(Arrays.asList(
                medication("A", "A"), medication("B", "B"), medication("C", "C")));
        // A2 só aparece depois de A para demonstrar a duplicidade de princípio ativo.
        for (MedicationOption medication : selected) {
            if ("A".equals(medication.id)) {
                catalog.add(medication("A2", "A"));
                break;
            }
        }

        List<MedicationOption> matches = new ArrayList<>();
        String term = query.toLowerCase(Locale.ROOT);
        for (MedicationOption medication : catalog) {
            String combined = medication.name + " " + medication.ingredient;
            if (combined.toLowerCase(Locale.ROOT).contains(term)) {
                matches.add(medication);
            }
        }
        return matches;
    }

    public List<InteractionItem> analyze(Collection<String> medicationIds) {
        for (String id : medicationIds) {
            if (!DemoAnalysisRules.isSupportedMedication(id)) {
                throw new IllegalArgumentException("Medicamento fora do catálogo de demonstração");
            }
        }
        if (!DemoAnalysisRules.hasRegisteredInteraction(medicationIds)) {
            return Collections.emptyList();
        }
        return Collections.singletonList(new InteractionItem(
                InteractionItem.Severity.SEVERE,
                context.getString(R.string.med_demo_medication_name, "A"),
                context.getString(R.string.med_demo_medication_name, "B"),
                context.getString(R.string.med_ui_principio_ativo_a_principio_ativo_b),
                context.getString(R.string.med_ui_exemplo_ficticio_a_descricao_real_sera_fornec),
                context.getString(R.string.med_ui_nao_disponiveis_no_exemplo),
                context.getString(R.string.med_ui_nenhuma_recomendacao_clinica_fornecida),
                context.getString(R.string.med_ui_dados_ficticios_sem_fonte_clinica)));
    }

    private MedicationOption medication(String id, String ingredientId) {
        return new MedicationOption(id, context.getString(R.string.med_demo_medication_name, id),
                ingredientId, context.getString(R.string.med_demo_active_ingredient, ingredientId));
    }
}
