package com.example.medalerta.presentation.history;
import com.example.medalerta.data.repository.DemoHistoryRepository;
import com.example.medalerta.R;
import com.example.medalerta.presentation.results.AnalysisActivity;
import com.example.medalerta.presentation.analysis.NewAnalysisActivity;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {
    private HistoryViewModel vm;


    public static final String EXTRA_HISTORY_ID =
            "history_analysis_id";

    private final List<JSONObject> records =
            new ArrayList<>();

    private EditText searchInput;

    private TextView filterAll;
    private TextView filterAlerts;
    private TextView sectionLabel;
    private TextView emptyMessage;

    private LinearLayout container;

    private View clearSearch;



    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat(
                    "dd MMM yyyy · HH:mm",
                    new Locale("pt", "BR")
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        vm = new androidx.lifecycle.ViewModelProvider(this).get(HistoryViewModel.class);

        WindowCompat.setDecorFitsSystemWindows(
                getWindow(), false
        );

        setContentView(R.layout.activity_history);

        initializeViews();
        configureEvents();
        applyInsets();

        if (savedInstanceState != null) {

            vm.alertsOnly = savedInstanceState.getBoolean(
                    "alerts_only"
            );

            searchInput.setText(
                    savedInstanceState.getString("query", "")
            );
        }
    }

    @Override
    protected void onResume() {

        super.onResume();

        loadRecords();
        render();
    }

    private void initializeViews() {

        searchInput =
                findViewById(R.id.inputSearch);

        searchInput.setHint(getString(R.string.med_java_buscar_por_medicamento_a032c15aec));

        searchInput.setSaveEnabled(false);

        filterAll =
                findViewById(R.id.filter_all);

        filterAlerts =
                findViewById(R.id.filter_alerts);

        sectionLabel =
                findViewById(R.id.history_section_label);

        emptyMessage =
                findViewById(R.id.history_empty);

        container =
                findViewById(R.id.history_container);

        clearSearch =
                findViewById(R.id.button_clear_search);

        View notice =
                findViewById(R.id.history_notice);

        TextView title =
                notice.findViewById(R.id.textNoticeTitle);

        TextView message =
                notice.findViewById(R.id.textNoticeMessage);

        title.setText(getString(R.string.med_java_amostra_ficticia_ca8992554c));

        message.setText(
                getString(R.string.med_java_resultados_demonstrativos_sem_signi_b7bc94bea7)
        );
    }

    private void configureEvents() {

        findViewById(R.id.history_back)
                .setOnClickListener(v -> finish());

        filterAll.setOnClickListener(v -> {

            vm.alertsOnly = false;
            render();
        });

        filterAlerts.setOnClickListener(v -> {

            vm.alertsOnly = true;
            render();
        });

        clearSearch.setOnClickListener(
                v -> searchInput.setText("")
        );

        findViewById(R.id.button_history_new_analysis)
                .setOnClickListener(v -> {

                    startActivity(new Intent(
                            this,
                            NewAnalysisActivity.class
                    ));
                });

        searchInput.addTextChangedListener(
                new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                render();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadRecords() {

        records.clear();

        DemoHistoryRepository.preferences(this).getAll().forEach((key, value) -> {

            if (!(value instanceof String)) {
                return;
            }

            try {

                JSONObject record =
                        new JSONObject((String) value);

                if (record.optBoolean("demonstration")
                        && key.equals(record.optString("id"))
                        && record.optJSONArray("medications") != null) {

                    records.add(record);
                }

            } catch (Exception error) {

                android.util.Log.w(
                        "MedAlerta",
                        "Registro demonstrativo inválido",
                        error
                );
            }
        });

        records.sort(
                Comparator.comparingLong(
                    (JSONObject record) ->
                        record.optLong("createdAt")
                ).reversed()
        );
    }

    private void render() {

        int alertCount = 0;

        for (JSONObject record : records) {

            if (interactionCount(record) > 0) {
                alertCount++;
            }
        }

        filterAll.setText(
                getString(R.string.med_java_todos_1_s_6248b5077e, String.valueOf(records.size()))
        );

        filterAlerts.setText(
                getString(R.string.med_java_com_alertas_1_s_68ceba06f9, String.valueOf(alertCount))
        );

        configureFilter(filterAll, !vm.alertsOnly);
        configureFilter(filterAlerts, vm.alertsOnly);

        String query = normalize(
                searchInput.getText().toString()
        );

        clearSearch.setVisibility(
                query.isEmpty() ? View.GONE : View.VISIBLE
        );

        container.removeAllViews();

        int visibleCount = 0;

        for (JSONObject record : records) {

            if (vm.alertsOnly && interactionCount(record) == 0) {
                continue;
            }

            if (!normalize(medicationNames(record))
                    .contains(query)) {
                continue;
            }

            addRecord(record);

            visibleCount++;
        }

        if (!query.isEmpty()) {

            sectionLabel.setText(
                    visibleCount + " RESULTADO(S) · BUSCA DEMONSTRATIVA"
            );

        } else if (vm.alertsOnly) {

            sectionLabel.setText(
                    visibleCount + " ANÁLISE(S) COM ALERTA"
            );

        } else {

            sectionLabel.setText(getString(R.string.med_ui_analises_recentes));
        }

        emptyMessage.setVisibility(
                visibleCount == 0 ? View.VISIBLE : View.GONE
        );

        emptyMessage.setText(
                records.isEmpty() ? getString(R.string.med_ui_nenhuma_analise_salva) : getString(R.string.med_java_nenhum_resultado_encontrado_0342b98287)
        );
    }

    private void addRecord(JSONObject record) {

        View card = getLayoutInflater().inflate(
                R.layout.component_history_item,
                container,
                false
        );

        TextView date =
                card.findViewById(R.id.history_date);

        TextView medications =
                card.findViewById(R.id.history_medications);

        TextView severity =
                card.findViewById(R.id.history_severity);

        TextView interactions =
                card.findViewById(R.id.history_interactions);

        date.setText(
                dateFormat.format(
                        new Date(record.optLong("createdAt"))
                )
        );

        medications.setText(medicationNames(record));

        int count = interactionCount(record);

        if (count == 0) {

            severity.setText(getString(R.string.med_java_sem_interacao_cadastrada_853105e1ab));

            severity.setBackgroundResource(
                    R.drawable.med_bg_notice
            );

            severity.setTextColor(
                    color(R.color.med_teal)
            );

            severity.setTextSize(12);

            interactions.setVisibility(View.GONE);

        } else {

            if (record.optInt("grave") > 0) {

                severity.setText(getString(R.string.med_severity_grave));

                severity.setBackgroundResource(
                        R.drawable.med_bg_grave
                );

                severity.setTextColor(
                        color(R.color.med_grave)
                );

            } else if (record.optInt("moderada") > 0) {

                severity.setText(getString(R.string.med_severity_moderada));

                severity.setBackgroundResource(
                        R.drawable.med_bg_moderada
                );

                severity.setTextColor(
                        color(R.color.med_moderada)
                );

            } else {

                severity.setText(getString(R.string.med_severity_leve));

                severity.setBackgroundResource(
                        R.drawable.med_bg_leve
                );

                severity.setTextColor(
                        color(R.color.med_leve)
                );
            }

            interactions.setText(
                    count == 1
                            ? "1 interação cadastrada"
                            : count + " interações cadastradas"
            );
        }

        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    AnalysisActivity.class
            );

            intent.putExtra(
                    EXTRA_HISTORY_ID,
                    record.optString("id")
            );

            startActivity(intent);
        });

        container.addView(card);

        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams)
                        card.getLayoutParams();

        params.topMargin = dp(12);

        card.setLayoutParams(params);
    }

    private void configureFilter(
            TextView view, boolean active) {

        GradientDrawable background =
                new GradientDrawable();

        background.setCornerRadius(dp(6));

        background.setColor(
                color(active
                        ? R.color.med_primary
                        : R.color.med_white)
        );

        view.setBackground(background);

        view.setTextColor(
                color(active
                        ? R.color.med_white
                        : R.color.med_muted)
        );

        view.setSelected(active);
    }

    private int interactionCount(JSONObject record) {

        return record.optInt("grave")
                + record.optInt("moderada")
                + record.optInt("leve");
    }

    private String medicationNames(JSONObject record) {

        JSONArray array =
                record.optJSONArray("medications");

        List<String> names = new ArrayList<>();

        if (array != null) {

            for (int i = 0; i < array.length(); i++) {

                names.add(
                        "Medicamento " + array.optString(i)
                );
            }
        }

        return String.join(" + ", names);
    }

    private String normalize(String value) {

        return Normalizer.normalize(
                    value.trim(),
                    Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    private int color(int resource) {

        return ContextCompat.getColor(this, resource);
    }

    private int dp(float value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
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

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putBoolean("alerts_only", vm.alertsOnly);

        outState.putString(
                "query",
                searchInput.getText().toString()
        );

        super.onSaveInstanceState(outState);
    }
}
