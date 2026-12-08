package com.example.medalerta.presentation.analysis;
import com.example.medalerta.R;
import com.example.medalerta.presentation.components.InlineNoticeView;
import com.example.medalerta.presentation.results.AnalysisActivity;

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
    private NewAnalysisViewModel vm;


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

    // MEDALERTA_STATES_V1
    private final android.os.Handler searchHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private boolean searchPending;



    private View confirmation;
    private final Runnable completeSearch = () -> {
        searchPending = false;
        render();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        vm = new androidx.lifecycle.ViewModelProvider(this).get(NewAnalysisViewModel.class);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_new_analysis);

        initializeViews();
        applyInsets();

        if (savedInstanceState != null) {
            restoreSelection(savedInstanceState);
        }

        configureEvents();
        if (savedInstanceState != null) {
            vm.searchFailed = savedInstanceState.getBoolean("search_failed");
            vm.nextAnalysisFailure = savedInstanceState.getString("next_failure", "");
            vm.duplicateMessage = savedInstanceState.getString("duplicate_message", "");
        }
        render();
        if (savedInstanceState != null && savedInstanceState.getBoolean("confirming")) {
            requestExit();
        }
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

        noticeTitle.setText(getString(R.string.med_java_dados_de_demonstracao_13e24eae78));
        noticeMessage.setText(getString(R.string.med_java_nomes_e_principios_ativos_ficticios_f94aaab1c1));
        setInlineNotice(R.id.search_error_notice,
                "Não foi possível pesquisar",
                "Verifique a conexão e tente novamente. A pesquisa não foi concluída.");
        findViewById(R.id.button_retry_search).setOnClickListener(v -> scheduleSearch());
        if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            findViewById(R.id.selection_title).setOnLongClickListener(v -> {
                showDebugMenu();
                return true;
            });
        }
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

                scheduleSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        analyzeButton.setOnClickListener(v -> {

            if (selected.size() < 2 || searchPending || vm.searchFailed) {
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

            if (!vm.nextAnalysisFailure.isEmpty()) {
                intent.putExtra(AnalysisActivity.EXTRA_DEMO_FAILURE, vm.nextAnalysisFailure);
                vm.nextAnalysisFailure = "";
            }
            startActivity(intent);
        });
    }

    private void render() {

        renderSearchResults();
        renderSelected();
        renderAnalysisState();
    }

    private void setInlineNotice(int id, String title, String message) {
        InlineNoticeView notice = findViewById(id);
        notice.setNotice(title, message);
    }

    private void scheduleSearch() {
        searchHandler.removeCallbacks(completeSearch);
        vm.searchFailed = false;
        vm.duplicateMessage = "";
        searchPending = !inputSearch.getText().toString().trim().isEmpty();
        render();
        if (searchPending) searchHandler.postDelayed(completeSearch, 450);
    }

    private void showDebugMenu() {
        String[] options = {"Erro na pesquisa", "Falha de conexão na análise",
                "Serviço indisponível na análise", "Resposta inválida na análise",
                "Cancelar simulação"};
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.med_java_testes_somente_debug_68c7256f66))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        if (inputSearch.getText().toString().trim().isEmpty()) {
                            inputSearch.setText(getString(R.string.med_java_medicamento_04e6c81452));
                        }
                        searchHandler.removeCallbacks(completeSearch);
                        searchPending = false;
                        vm.searchFailed = true;
                        vm.duplicateMessage = "";
                        render();
                    } else if (which == 4) {
                        vm.nextAnalysisFailure = "";
                        scheduleSearch();
                    } else {
                        vm.nextAnalysisFailure = new String[]{"", "connection", "service", "invalid"}[which];
                        Toast.makeText(this, getString(R.string.med_java_proxima_analise_falha_simulada_26050c8104), Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void renderSearchResults() {

        String query = inputSearch.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        resultsContainer.removeAllViews();
        View loading = findViewById(R.id.search_loading);
        View error = findViewById(R.id.search_error);
        View label = findViewById(R.id.search_results_label);
        View warning = findViewById(R.id.duplicate_warning);
        loading.setVisibility(View.GONE);
        error.setVisibility(View.GONE);
        label.setVisibility(View.GONE);
        warning.setVisibility(View.GONE);
        noResults.setVisibility(View.GONE);

        if (query.isEmpty()) {
            resultsSection.setVisibility(View.GONE);
            noResults.setVisibility(View.GONE);
            return;
        }

        resultsSection.setVisibility(View.VISIBLE);
        if (searchPending || vm.searchFailed) {
            (searchPending ? loading : error).setVisibility(View.VISIBLE);
            return;
        }
        int matches = 0;

        for (DemoMedication medication : catalog) {

            String searchable =
                    medication.name + " " + medication.activeIngredient;

            if (searchable.toLowerCase(Locale.ROOT).contains(query)) {

                addMedicationRow(resultsContainer, medication, false);

                matches++;
            }
        }

        // A2 é uma amostra de duplicidade, oferecida depois da seleção de A.
        if (selected.containsKey("Princípio ativo A") && !query.isEmpty()
                && "medicamento a2 princípio ativo a".contains(query)) {
            addMedicationRow(resultsContainer,
                    new DemoMedication("A2", "Medicamento A2", "Princípio ativo A"), false);
            matches++;
        }
        label.setVisibility(matches > 0 ? View.VISIBLE : View.GONE);
        noResults.setVisibility(matches == 0 ? View.VISIBLE : View.GONE);
        if (!vm.duplicateMessage.isEmpty()) {
            setInlineNotice(R.id.duplicate_notice, "Princípio ativo já selecionado", vm.duplicateMessage);
            warning.setVisibility(View.VISIBLE);
        }
    }

    private void renderSelected() {

        selectedContainer.removeAllViews();

        boolean searching = !inputSearch.getText()
                .toString().trim().isEmpty();

        int count = selected.size();

        if (!searching && count == 0) {

            selectedCount.setText(getString(R.string.med_ui_selecionados_0));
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
                count == 0 && searching && !searchPending && !vm.searchFailed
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
                    getString(R.string.med_java_remover_1_s_6e37403703, String.valueOf(medication.name)));

            action.setOnClickListener(v -> {

                selected.remove(medication.activeIngredient);
                vm.duplicateMessage = "";
                render();
            });

        } else if ("A2".equals(medication.id)) {
            action.setText("+");
            action.setContentDescription(getString(R.string.med_java_adicionar_medicamento_a2_d33e6460bc));
            action.setOnClickListener(v -> {
                vm.duplicateMessage = "O medicamento A2 contém o mesmo princípio ativo A. Selecione um princípio ativo distinto.";
                render();
            });
        } else if (alreadySelected) {

            action.setText("✓");
            action.setContentDescription(
                    medication.name + " já selecionado");

            action.setOnClickListener(v ->
                    Toast.makeText(
                            this,
                            getString(R.string.med_java_principio_ativo_ja_selecionado_009f5743e7),
                            Toast.LENGTH_SHORT
                    ).show()
            );

        } else {

            action.setText("+");
            action.setContentDescription(
                    getString(R.string.med_java_adicionar_1_s_e2d524ea4f, String.valueOf(medication.name)));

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

        analyzeButton.setEnabled(count >= 2 && !searchPending && !vm.searchFailed);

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
                getString(R.string.med_java_a_consulta_compara_os_principios_at_92891154e5)
            );

        } else {

            analysisHint.setText(
                getString(R.string.med_java_selecione_pelo_menos_dois_principio_046dbeb190)
            );
        }

        // MEDALERTA_ADAPTIVE_SPACING_V1
        android.widget.LinearLayout.LayoutParams params =
                (android.widget.LinearLayout.LayoutParams) actionSpacing.getLayoutParams();
        params.height = dp(searching ? 0 : 24);
        params.weight = searching ? 0f : 1f;
        actionSpacing.setLayoutParams(params);
    }

    private void requestExit() {
        if (confirmation != null) {
            closeConfirmation();
            return;
        }
        if (selected.isEmpty()) {
            finish();
            return;
        }
        android.view.inputmethod.InputMethodManager keyboard =
                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(inputSearch.getWindowToken(), 0);
        android.widget.FrameLayout content = findViewById(android.R.id.content);
        View selectionScreen = content.getChildAt(0);
        confirmation = getLayoutInflater().inflate(R.layout.activity_discard_selection, content, false);
        selectionScreen.setVisibility(View.GONE);
        content.addView(confirmation, new android.widget.FrameLayout.LayoutParams(-1, -1));
        confirmation.findViewById(R.id.discard_back).setOnClickListener(v -> closeConfirmation());
        confirmation.findViewById(R.id.button_continue_selection).setOnClickListener(v -> closeConfirmation());
        confirmation.findViewById(R.id.button_confirm_discard).setOnClickListener(v -> finish());
    }

    private void closeConfirmation() {
        if (confirmation == null) return;
        android.widget.FrameLayout content = findViewById(android.R.id.content);
        content.removeView(confirmation);
        confirmation = null;
        content.getChildAt(0).setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        searchHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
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

        outState.putBoolean("search_failed", vm.searchFailed);
        outState.putString("next_failure", vm.nextAnalysisFailure);
        outState.putString("duplicate_message", vm.duplicateMessage);
        outState.putBoolean("confirming", confirmation != null);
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
