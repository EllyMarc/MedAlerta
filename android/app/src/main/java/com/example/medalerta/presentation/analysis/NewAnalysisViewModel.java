package com.example.medalerta.presentation.analysis;

import androidx.lifecycle.ViewModel;
import java.util.*;
import org.json.JSONObject;

/** Estado da tela; sem referência a Views, Activity ou Context. */
public final class NewAnalysisViewModel extends ViewModel {
    boolean searchFailed;
    String nextAnalysisFailure = "";
    String duplicateMessage = "";
}
