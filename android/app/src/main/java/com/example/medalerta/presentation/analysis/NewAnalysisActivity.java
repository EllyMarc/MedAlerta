package com.example.medalerta.presentation.analysis;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.os.BundleCompat;

import com.example.medalerta.R;
import com.example.medalerta.data.remote.RetrofitCliente;
import com.example.medalerta.data.remote.dto.MedicamentosDto;
import com.example.medalerta.databinding.ActivityNewAnalysisBinding;
import com.example.medalerta.model.PrincipioAtivo;
import com.example.medalerta.presentation.ScreenInsets;
import com.example.medalerta.presentation.components.MedicationRowView;
import com.example.medalerta.presentation.results.AnalysisResultsActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewAnalysisActivity extends AppCompatActivity {
    private ActivityNewAnalysisBinding binding;

    private final List<MedicationOption> catalog = new ArrayList<>();
    private List<MedicationOption> matches = Collections.emptyList();

    private final Map<String, MedicationOption> selected = new LinkedHashMap<>();
    private final Handler searchHandler = new Handler(Looper.getMainLooper());

    private boolean catalogLoading;
    private boolean catalogFailed;
    private boolean searchPending;
    private boolean searchFailed;

    private String duplicateMessage = "";
    private String nextAnalysisFailure = "";

    private AlertDialog discardDialog;
    private Call<List<MedicamentosDto>> catalogCall;

    private final Runnable completeSearch = () -> requestSearch(query());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNewAnalysisBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, true);

        binding.etSearch.setSaveEnabled(false);

        if (savedInstanceState != null) {
            restoreSelection(savedInstanceState);
        }

        configureNotices();
        configureActions();

        render();
        loadCatalog();

        if (searchPending) {
            searchHandler.postDelayed(completeSearch, 450);
        }

        if (savedInstanceState != null && savedInstanceState.getBoolean("confirming")) {
            requestExit();
        }
    }

    private void configureNotices() {
        binding.noticeDemo.setNotice(
                getText(R.string.med_demo_catalog_title),
                getText(R.string.med_demo_catalog_message));

        binding.noticeSearchError.setNotice(
                getText(R.string.med_search_error_title),
                getText(R.string.med_search_error_message));
    }

    private void configureActions() {
        binding.tvBack.setOnClickListener(v -> requestExit());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                requestExit();
            }
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                scheduleSearch();
            }

            @Override
            public void afterTextChanged(Editable text) {}
        });

        binding.btnRetry.setOnClickListener(v -> {
            if (catalogFailed) {
                loadCatalog();
            } else {
                scheduleSearch();
            }
        });

        binding.btnAnalyze.setOnClickListener(v -> openResults());

        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            binding.tvSelectionTitle.setOnLongClickListener(v -> {
                showDebugMenu();
                return true;
            });
        }
    }

    private void loadCatalog() {
        if (catalogLoading) {
            return;
        }

        catalogLoading = true;
        catalogFailed = false;

        catalogCall = RetrofitCliente.getApiService().getMedicamentos();

        catalogCall.enqueue(new Callback<List<MedicamentosDto>>() {
            @Override
            public void onResponse(
                    Call<List<MedicamentosDto>> call,
                    Response<List<MedicamentosDto>> response) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                catalogLoading = false;

                if (response.isSuccessful() && response.body() != null) {
                    catalog.clear();

                    for (MedicamentosDto dto : response.body()) {
                        if (dto == null || dto.getPrincipioAtivo() == null) {
                            continue;
                        }

                        PrincipioAtivo principio = dto.getPrincipioAtivo();

                        MedicationOption option = new MedicationOption(
                                String.valueOf(dto.getMedId()),
                                dto.getNome(),
                                String.valueOf(principio.getId()),
                                principio.getNome()
                        );

                        catalog.add(option);
                    }

                    catalogFailed = false;

                    if (!query().isEmpty()) {
                        requestSearch(query());
                    } else {
                        searchPending = false;
                        render();
                    }

                } else {
                    handleCatalogError();
                }
            }

            @Override
            public void onFailure(Call<List<MedicamentosDto>> call, Throwable throwable) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                catalogLoading = false;
                handleCatalogError();
            }
        });
    }

    private void handleCatalogError() {
        catalogFailed = true;
        matches = Collections.emptyList();

        if (!query().isEmpty()) {
            showSearchError(query());
        } else {
            searchPending = false;
            searchFailed = false;
            render();
        }
    }

    private void openResults() {
        if (selected.size() < 2 || searchPending || searchFailed) {
            return;
        }

        ArrayList<String> ids = selectedIds();

        Intent intent = new Intent(this, AnalysisResultsActivity.class);
        intent.putStringArrayListExtra(AnalysisResultsActivity.EXTRA_MEDICATIONS, ids);

        if (!nextAnalysisFailure.isEmpty()) {
            intent.putExtra(AnalysisResultsActivity.EXTRA_DEMO_FAILURE, nextAnalysisFailure);
            nextAnalysisFailure = "";
        }

        startActivity(intent);
    }

    private ArrayList<String> selectedIds() {
        ArrayList<String> ids = new ArrayList<>();

        for (MedicationOption medication : selected.values()) {
            ids.add(medication.id);
        }

        return ids;
    }

    private void scheduleSearch() {
        searchHandler.removeCallbacks(completeSearch);

        searchFailed = false;
        matches = Collections.emptyList();
        duplicateMessage = "";

        searchPending = !query().isEmpty();

        render();

        if (searchPending) {
            searchHandler.postDelayed(completeSearch, 450);
        }
    }

    private void requestSearch(String term) {
        if (!term.equals(query())) {
            return;
        }

        if (catalogLoading) {
            searchPending = true;
            render();
            return;
        }

        if (catalogFailed) {
            showSearchError(term);
            return;
        }

        String searchTerm = term.toLowerCase(Locale.ROOT);
        List<MedicationOption> results = new ArrayList<>();

        for (MedicationOption medication : catalog) {
            boolean matchesName = medication.name != null
                    && medication.name.toLowerCase(Locale.ROOT).contains(searchTerm);

            boolean matchesIngredient = medication.ingredient != null
                    && medication.ingredient.toLowerCase(Locale.ROOT).contains(searchTerm);

            if (matchesName || matchesIngredient) {
                results.add(medication);
            }
        }

        showSearchResults(term, results);
    }

    private void showSearchResults(String term, List<MedicationOption> medications) {
        if (!term.equals(query())) {
            return;
        }

        matches = medications;
        searchPending = false;
        searchFailed = false;

        render();
    }

    private void showSearchError(String term) {
        if (!term.equals(query())) {
            return;
        }

        matches = Collections.emptyList();
        searchPending = false;
        searchFailed = true;
        duplicateMessage = "";

        render();
    }

    private void updateSelection() {
        duplicateMessage = "";

        if (!query().isEmpty() && !searchPending && !searchFailed) {
            requestSearch(query());
        } else {
            render();
        }
    }

    private String query() {
        return binding.etSearch.getText().toString().trim();
    }

    private void render() {
        String query = query();
        boolean searching = !query.isEmpty();
        int count = selected.size();

        renderSearchResults(query);
        renderSelected(searching, count);

        binding.btnAnalyze.setEnabled(
                count >= 2 && !searchPending && !searchFailed);

        binding.tvInstruction.setVisibility(
                !searching && count == 0 ? View.VISIBLE : View.GONE);

        // O catálogo agora vem da API, não é mais uma demonstração.
        binding.noticeDemo.setVisibility(View.GONE);

        binding.tvAnalysisHint.setText(count >= 2
                ? R.string.med_compare_ingredients
                : R.string.med_minimum_ingredients);

        LinearLayout.LayoutParams spacing =
                (LinearLayout.LayoutParams) binding.viewActionSpacer.getLayoutParams();

        spacing.height = searching ? 0 : dp(24);
        spacing.weight = searching ? 0 : 1;

        binding.viewActionSpacer.setLayoutParams(spacing);
    }

    private void renderSearchResults(String query) {
        boolean searching = !query.isEmpty();

        binding.llSearchResults.setVisibility(
                searching ? View.VISIBLE : View.GONE);

        binding.llSearchMatches.removeAllViews();

        binding.llSearchLoading.setVisibility(
                searchPending ? View.VISIBLE : View.GONE);

        binding.llSearchError.setVisibility(
                searchFailed ? View.VISIBLE : View.GONE);

        if (!searching || searchPending || searchFailed) {
            binding.tvSearchResults.setVisibility(View.GONE);
            binding.llNoResults.setVisibility(View.GONE);
            binding.llDuplicateWarning.setVisibility(View.GONE);
            return;
        }

        for (MedicationOption medication : matches) {
            addMedicationRow(binding.llSearchMatches, medication, false);
        }

        boolean hasMatches = !matches.isEmpty();

        binding.tvSearchResults.setVisibility(
                hasMatches ? View.VISIBLE : View.GONE);

        binding.llNoResults.setVisibility(
                hasMatches ? View.GONE : View.VISIBLE);

        binding.llDuplicateWarning.setVisibility(
                duplicateMessage.isEmpty() ? View.GONE : View.VISIBLE);

        if (!duplicateMessage.isEmpty()) {
            binding.noticeDuplicate.setNotice(
                    getText(R.string.med_duplicate_medication_title),
                    duplicateMessage);
        }
    }

    private void renderSelected(boolean searching, int count) {
        boolean empty = count == 0;

        binding.llEmptySelection.setVisibility(
                empty && !searching ? View.VISIBLE : View.GONE);

        binding.tvSelectAbove.setVisibility(
                empty && searching && !searchPending && !searchFailed
                        ? View.VISIBLE : View.GONE);

        if (!searching && empty) {
            binding.tvSelectedCount.setText(R.string.med_ui_selecionados_0);
            binding.tvSelectedCount.setTextSize(18);
            binding.tvSelectedCount.setTextColor(
                    ContextCompat.getColor(this, R.color.med_ink));
        } else {
            binding.tvSelectedCount.setText(empty
                    ? getText(R.string.med_selected_count_empty)
                    : getResources().getQuantityString(
                            R.plurals.med_selected_count, count, count));

            binding.tvSelectedCount.setTextSize(12);
            binding.tvSelectedCount.setTextColor(
                    ContextCompat.getColor(this, R.color.med_teal));
        }

        binding.llSelectedMedications.removeAllViews();

        for (MedicationOption medication : selected.values()) {
            addMedicationRow(binding.llSelectedMedications, medication, true);
        }
    }

    private void addMedicationRow(
            LinearLayout container,
            MedicationOption medication,
            boolean removal) {

        MedicationRowView row = new MedicationRowView(this);

        row.setMedication(medication.name, medication.ingredient);

        MedicationOption existing = selected.get(medication.ingredientId);

        if (removal) {
            row.setAction(
                    "−",
                    getString(R.string.med_remove_medication, medication.name),
                    v -> {
                        selected.remove(medication.ingredientId);
                        updateSelection();
                    });

        } else if (existing != null && existing.id.equals(medication.id)) {
            row.setAction(
                    "✓",
                    getString(R.string.med_medication_already_selected, medication.name),
                    v -> Toast.makeText(
                            this,
                            R.string.med_ingredient_already_selected,
                            Toast.LENGTH_SHORT
                    ).show());

        } else {
            row.setAction(
                    "+",
                    getString(R.string.med_add_medication, medication.name),
                    v -> {
                        if (selected.putIfAbsent(
                                medication.ingredientId, medication) != null) {

                            duplicateMessage = getString(
                                    R.string.med_duplicate_medication_message,
                                    medication.name,
                                    medication.ingredient);

                            render();

                        } else {
                            updateSelection();
                        }
                    });
        }

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);

        rowParams.topMargin = dp(12);

        container.addView(row, rowParams);
    }

    private void showDebugMenu() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.med_debug_title)
                .setItems(R.array.med_debug_options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            simulateSearchError();
                            break;

                        case 1:
                            simulateAnalysisError("connection");
                            break;

                        case 2:
                            simulateAnalysisError("service");
                            break;

                        case 3:
                            simulateAnalysisError("invalid");
                            break;

                        case 4:
                            nextAnalysisFailure = "";
                            scheduleSearch();
                            break;

                        default:
                            break;
                    }
                })
                .show();
    }

    private void simulateSearchError() {
        if (query().isEmpty()) {
            binding.etSearch.setText(R.string.med_debug_search_query);
        }

        searchHandler.removeCallbacks(completeSearch);
        showSearchError(query());
    }

    private void simulateAnalysisError(String failure) {
        nextAnalysisFailure = failure;

        Toast.makeText(
                this,
                R.string.med_debug_next_analysis_failure,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void requestExit() {
        if (selected.isEmpty()) {
            finish();
            return;
        }

        InputMethodManager keyboard =
                getSystemService(InputMethodManager.class);

        if (keyboard != null) {
            keyboard.hideSoftInputFromWindow(
                    binding.etSearch.getWindowToken(), 0);
        }

        discardDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.med_ui_descartar_selecao)
                .setMessage(R.string.med_ui_os_medicamentos_desta_consulta_serao_removido)
                .setNegativeButton(
                        R.string.med_ui_continuar_selecao, null)
                .setPositiveButton(
                        R.string.med_ui_descartar_selecao_4a22546b3b,
                        (dialog, which) -> finish())
                .setOnDismissListener(dialog -> discardDialog = null)
                .show();
    }

    private void restoreSelection(Bundle state) {
        MedicationOption[] medications = BundleCompat.getSerializable(
                state,
                "selected_medications",
                MedicationOption[].class);

        if (medications != null) {
            for (MedicationOption medication : medications) {
                selected.put(medication.ingredientId, medication);
            }
        }

        binding.etSearch.setText(state.getString("query", ""));

        MedicationOption[] restoredMatches = BundleCompat.getSerializable(
                state,
                "search_matches",
                MedicationOption[].class);

        if (restoredMatches != null) {
            matches = Arrays.asList(restoredMatches);
        }

        searchPending = state.getBoolean("search_pending");
        searchFailed = state.getBoolean("search_failed");
        duplicateMessage = state.getString("duplicate_message", "");
        nextAnalysisFailure = state.getString("next_failure", "");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putSerializable(
                "selected_medications",
                selected.values().toArray(new MedicationOption[0]));

        outState.putSerializable(
                "search_matches",
                matches.toArray(new MedicationOption[0]));

        outState.putString(
                "query",
                binding.etSearch.getText().toString());

        outState.putBoolean("search_pending", searchPending);
        outState.putBoolean("search_failed", searchFailed);
        outState.putString("duplicate_message", duplicateMessage);
        outState.putString("next_failure", nextAnalysisFailure);
        outState.putBoolean("confirming", discardDialog != null);

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        searchHandler.removeCallbacks(completeSearch);

        if (catalogCall != null) {
            catalogCall.cancel();
        }

        if (discardDialog != null) {
            discardDialog.dismiss();
        }

        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density);
    }
}