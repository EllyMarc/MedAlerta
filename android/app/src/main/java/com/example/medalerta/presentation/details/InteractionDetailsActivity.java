package com.example.medalerta.presentation.details;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;

import com.example.medalerta.R;
import com.example.medalerta.databinding.ActivityInteractionDetailsBinding;
import com.example.medalerta.presentation.ScreenInsets;
import com.example.medalerta.presentation.results.InteractionItem;

public class InteractionDetailsActivity extends AppCompatActivity {
    private static final String EXTRA_INTERACTION = "interaction";
    private static final String EXTRA_DEMONSTRATION = "demonstration";

    public static void open(Activity activity, InteractionItem interaction, boolean demonstration) {
        Intent intent = new Intent(activity, InteractionDetailsActivity.class);
        intent.putExtra(EXTRA_INTERACTION, interaction);
        intent.putExtra(EXTRA_DEMONSTRATION, demonstration);
        activity.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InteractionItem interaction = IntentCompat.getSerializableExtra(
                getIntent(), EXTRA_INTERACTION, InteractionItem.class);
        if (interaction == null) {
            finish();
            return;
        }

        ActivityInteractionDetailsBinding binding =
                ActivityInteractionDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, false);

        boolean demonstration = getIntent().getBooleanExtra(EXTRA_DEMONSTRATION, true);
        binding.tvDetailStage.setText(demonstration
                ? R.string.med_ui_interacao_demonstracao : R.string.med_detail_stage);
        binding.tvSeverity.setText(interaction.severity.label);
        binding.tvSeverity.setTextColor(ContextCompat.getColor(this, interaction.severity.color));
        binding.tvSeverity.setBackgroundResource(interaction.severity.background);
        binding.tvInteractionPair.setText(getString(R.string.med_interaction_pair_detail,
                interaction.firstMedication, interaction.secondMedication));
        binding.tvDetailIngredients.setText(interaction.ingredients);
        binding.tvDetailDescription.setText(interaction.description);
        binding.tvDetailConsequences.setText(interaction.consequences);
        binding.tvDetailRecommendations.setText(interaction.recommendations);
        binding.tvDetailSource.setText(interaction.source);

        binding.noticeDetails.setNotice(
                getText(R.string.med_details_notice_title),
                getText(R.string.med_details_notice_message));
        binding.tvBack.setOnClickListener(v -> finish());
        binding.btnReturnResults.setOnClickListener(v -> finish());
    }
}
