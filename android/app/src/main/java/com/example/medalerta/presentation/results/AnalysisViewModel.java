package com.example.medalerta.presentation.results;

import androidx.lifecycle.ViewModel;
import java.util.*;
import org.json.JSONObject;

/** Estado da tela; sem referência a Views, Activity ou Context. */
public final class AnalysisViewModel extends ViewModel {
    String screen = "loading";
    String failure = "";
    boolean hasInteraction;
    String analysisId;
    boolean historyMode = false;
    long savedAt = 0;
}
