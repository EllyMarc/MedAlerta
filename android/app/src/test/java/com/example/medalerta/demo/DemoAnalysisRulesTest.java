package com.example.medalerta.demo;
import com.example.medalerta.data.demo.DemoAnalysisRules;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

public class DemoAnalysisRulesTest {

    @Test
    public void supportedMedicationIdsAreRecognized() {
        assertTrue(DemoAnalysisRules.isSupportedMedication("A"));
        assertTrue(DemoAnalysisRules.isSupportedMedication("B"));
        assertTrue(DemoAnalysisRules.isSupportedMedication("C"));
    }

    @Test
    public void invalidMedicationIdsAreRejected() {
        assertFalse(DemoAnalysisRules.isSupportedMedication("X"));
        assertFalse(DemoAnalysisRules.isSupportedMedication("A2"));
        assertFalse(DemoAnalysisRules.isSupportedMedication(""));
        assertFalse(DemoAnalysisRules.isSupportedMedication(null));
    }

    @Test
    public void medicationAAndBHaveRegisteredInteraction() {
        assertTrue(DemoAnalysisRules.hasRegisteredInteraction(
                Arrays.asList("A", "B")
        ));
    }

    @Test
    public void medicationOrderDoesNotChangeResult() {
        assertTrue(DemoAnalysisRules.hasRegisteredInteraction(
                Arrays.asList("B", "A")
        ));
    }

    @Test
    public void medicationAAndCHaveNoRegisteredInteraction() {
        assertFalse(DemoAnalysisRules.hasRegisteredInteraction(
                Arrays.asList("A", "C")
        ));
    }

    @Test
    public void medicationBAndCHaveNoRegisteredInteraction() {
        assertFalse(DemoAnalysisRules.hasRegisteredInteraction(
                Arrays.asList("B", "C")
        ));
    }

    @Test
    public void threeMedicationsIncludeRegisteredInteraction() {
        assertTrue(DemoAnalysisRules.hasRegisteredInteraction(
                Arrays.asList("A", "B", "C")
        ));
    }

    @Test
    public void singleMedicationHasNoRegisteredPair() {
        assertFalse(DemoAnalysisRules.hasRegisteredInteraction(
                Collections.singletonList("A")
        ));
    }

    @Test
    public void emptySelectionHasNoRegisteredInteraction() {
        assertFalse(DemoAnalysisRules.hasRegisteredInteraction(
                Collections.emptyList()
        ));
    }

    @Test
    public void nullSelectionIsHandledSafely() {
        assertFalse(DemoAnalysisRules.hasRegisteredInteraction(null));
    }

    @Test
    public void repeatedMedicationADoesNotCreateInteraction() {
        assertFalse(DemoAnalysisRules.hasRegisteredInteraction(
                Arrays.asList("A", "A")
        ));
    }

    @Test
    public void repeatedMedicationBDoesNotCreateInteraction() {
        assertFalse(DemoAnalysisRules.hasRegisteredInteraction(
                Arrays.asList("B", "B")
        ));
    }
}
