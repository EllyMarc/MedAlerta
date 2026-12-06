package com.example.medalerta;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NewAnalysisActivity extends AppCompatActivity {

    private static class DemoMedication {

        final String id;
        final String name;
        final String activeIngredient;

        DemoMedication(String id, String name, String activeIngredient) {
            this.id = id;
            this.name = name;
            this.activeIngredient = activeIngredient;
        }
    }

    // Catálogo exclusivamente demonstrativo
    private final List<DemoMedication> catalog = Arrays.asList(
        new DemoMedication("A", "Medicamento A", "Princípio ativo A"),
        new DemoMedication("B", "Medicamento B", "Princípio ativo B"),
        new DemoMedication("C", "Medicamento C", "Princípio ativo C")
    );

    private final Map<String, DemoMedication> selected =
            new LinkedHashMap<>();

    private EditText inputSearch;

    private LinearLayout resultsContainer;
    private LinearLayout selectedContainer;

    private TextView selectedCount;
    private TextView analysisHint;

    private MaterialButton analyzeButton;

    private View resultsSection;
    private View emptySelection;
    private View selectAbove;
    private View noResults;
    private View demoNotice;
    private View actionSpacing;
    private View instruction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_new_analysis);

        initializeViews();
        applyInsets();

        if (savedInstanceState != null) {
            restoreSelection(savedInstanceState);
        }

        configureEvents();
        render();
    }

    private void initializeViews() {

        inputSearch = findViewById(R.id.inputSearch);

        resultsContainer =
                findViewById(R.id.search_results_container);

        selectedContainer =
                findViewById(R.id.selected_container);

        selectedCount =
                findViewById(R.id.text_selected_count);

        analysisHint =
                findViewById(R.id.text_analysis_hint);

        analyzeButton =
                findViewById(R.id.button_analyze);

        resultsSection =
                findViewById(R.id.search_results_section);

        emptySelection =
                findViewById(R.id.empty_selection);

        selectAbove =
                findViewById(R.id.text_select_above);

        noResults =
                findViewById(R.id.text_no_results);

        demoNotice =
                findViewById(R.id.demo_notice);

        actionSpacing =
                findViewById(R.id.action_spacing);

        instruction =
                findViewById(R.id.text_instruction);

        inputSearch.setSaveEnabled(false);

        TextView noticeTitle =
                demoNotice.findViewById(R.id.textNoticeTitle);

        TextView noticeMessage =
                demoNotice.findViewById(R.id.textNoticeMessage);

        noticeTitle.setText("Dados de demonstração");
        noticeMessage.setText("Nomes e princípios ativos fictícios.");
    }

    private void configureEvents() {

        findViewById(R.id.button_back)
                .setOnClickListener(v -> requestExit());

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        requestExit();
                    }
                }
        );

        inputSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                render();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        analyzeButton.setOnClickListener(v -> {

            if (selected.size() < 2) {
                return;
            }

            ArrayList<String> ids = new ArrayList<>();

            for (DemoMedication medication : selected.values()) {
                ids.add(medication.id);
            }

            android.content.Intent intent =
                    new android.content.Intent(
                            this,
                            AnalysisActivity.class
                    );

            intent.putStringArrayListExtra(
                    AnalysisActivity.EXTRA_MEDICATIONS,
                    ids
            );

            startActivity(intent);
        });
    }

    private void render() {

        renderSearchResults();
        renderSelected();
        renderAnalysisState();
    }

    private void renderSearchResults() {

        String query = inputSearch.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        resultsContainer.removeAllViews();

        if (query.isEmpty()) {
            resultsSection.setVisibility(View.GONE);
            noResults.setVisibility(View.GONE);
            return;
        }

        resultsSection.setVisibility(View.VISIBLE);

        int matches = 0;

        for (DemoMedication medication : catalog) {

            String searchable =
                    medication.name + " " + medication.activeIngredient;

            if (searchable.toLowerCase(Locale.ROOT).contains(query)) {

                addMedicationRow(resultsContainer, medication, false);

                matches++;
            }
        }

        noResults.setVisibility(
                matches == 0 ? View.VISIBLE : View.GONE
        );
    }

    private void renderSelected() {

        selectedContainer.removeAllViews();

        boolean searching = !inputSearch.getText()
                .toString().trim().isEmpty();

        int count = selected.size();

        if (!searching && count == 0) {

            selectedCount.setText("Selecionados · 0");
            selectedCount.setTextSize(18);

            selectedCount.setTextColor(
                    ContextCompat.getColor(this, R.color.med_ink));

        } else {

            String label = "SELECIONADOS · " + count;

            if (count > 0) {
                label += count == 1
                        ? " MEDICAMENTO"
                        : " MEDICAMENTOS";
            }

            selectedCount.setText(label);
            selectedCount.setTextSize(12);

            selectedCount.setTextColor(
                    ContextCompat.getColor(this, R.color.med_teal));
        }

        emptySelection.setVisibility(
                count == 0 && !searching
                        ? View.VISIBLE : View.GONE
        );

        selectAbove.setVisibility(
                count == 0 && searching
                        ? View.VISIBLE : View.GONE
        );

        for (DemoMedication medication : selected.values()) {

            addMedicationRow(selectedContainer, medication, true);
        }
    }

    private void addMedicationRow(
            LinearLayout container,
            DemoMedication medication,
            boolean removalMode) {

        View row = getLayoutInflater().inflate(
                R.layout.component_medication_row,
                container,
                false
        );

        TextView name =
                row.findViewById(R.id.textMedicationName);

        TextView active =
                row.findViewById(R.id.textActiveIngredient);

        MaterialButton action =
                row.findViewById(R.id.buttonAddMedication);

        name.setText(medication.name);
        active.setText(medication.activeIngredient);

        boolean alreadySelected =
                selected.containsKey(medication.activeIngredient);

        if (removalMode) {

            action.setText("−");
            action.setContentDescription(
                    "Remover " + medication.name);

            action.setOnClickListener(v -> {

                selected.remove(medication.activeIngredient);
                render();
            });

        } else if (alreadySelected) {

            action.setText("✓");
            action.setContentDescription(
                    medication.name + " já selecionado");

            action.setOnClickListener(v ->
                    Toast.makeText(
                            this,
                            "Princípio ativo já selecionado.",
                            Toast.LENGTH_SHORT
                    ).show()
            );

        } else {

            action.setText("+");
            action.setContentDescription(
                    "Adicionar " + medication.name);

            action.setOnClickListener(v -> {

                selected.putIfAbsent(
                        medication.activeIngredient,
                        medication
                );

                render();
            });
        }

        container.addView(row);

        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams) row.getLayoutParams();

        params.topMargin = dp(12);
        row.setLayoutParams(params);
    }

    private void renderAnalysisState() {

        int count = selected.size();

        boolean searching = !inputSearch.getText()
                .toString().trim().isEmpty();

        analyzeButton.setEnabled(count >= 2);

        instruction.setVisibility(
                !searching && count == 0
                        ? View.VISIBLE : View.GONE
        );

        demoNotice.setVisibility(
                !searching && count > 0
                        ? View.VISIBLE : View.GONE
        );

        if (count >= 2) {

            analysisHint.setText(
                "A consulta compara os princípios ativos cadastrados."
            );

        } else {

            analysisHint.setText(
                "Selecione pelo menos dois princípios ativos distintos."
            );
        }

        ViewGroup.LayoutParams params =
                actionSpacing.getLayoutParams();

        params.height = dp(searching ? 0 : (count == 0 ? 175 : 80));

        actionSpacing.setLayoutParams(params);
    }

    private void requestExit() {

        if (selected.isEmpty()) {

            finish();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Descartar seleção?")
                .setMessage(
                    "Os medicamentos selecionados serão removidos."
                )
                .setNegativeButton("Continuar", null)
                .setPositiveButton("Descartar", (dialog, which) -> finish())
                .show();
    }

    private void restoreSelection(Bundle state) {

        ArrayList<String> ids =
                state.getStringArrayList("selected_ids");

        if (ids != null) {

            for (String id : ids) {
                for (DemoMedication medication : catalog) {

                    if (medication.id.equals(id)) {

                        selected.put(
                                medication.activeIngredient,
                                medication
                        );
                    }
                }
            }
        }

        inputSearch.setText(state.getString("query", ""));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        ArrayList<String> ids = new ArrayList<>();

        for (DemoMedication medication : selected.values()) {
            ids.add(medication.id);
        }

        outState.putStringArrayList("selected_ids", ids);

        outState.putString(
                "query",
                inputSearch.getText().toString()
        );

        super.onSaveInstanceState(outState);
    }

    private int dp(float value) {

        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
    }

    private void applyInsets() {

        View root = findViewById(android.R.id.content);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets insets = windowInsets.getInsets(
                        WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout()
                    );

                    view.setPadding(
                        insets.left,
                        insets.top,
                        insets.right,
                        insets.bottom
                    );

                    return windowInsets;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }
}
