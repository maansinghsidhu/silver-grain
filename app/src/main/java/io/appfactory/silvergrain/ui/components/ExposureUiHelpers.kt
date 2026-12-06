package io.appfactory.silvergrain.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.domain.ReciprocityFormulaKind
import io.appfactory.silvergrain.domain.ReciprocityResult

@Composable
fun localizedReciprocityFormula(reciprocity: ReciprocityResult): String =
    when (reciprocity.formulaKind) {
        ReciprocityFormulaKind.LINEAR ->
            stringResource(R.string.reciprocity_formula_linear, reciprocity.formulaArg)
        ReciprocityFormulaKind.POWER_LAW ->
            stringResource(R.string.reciprocity_formula_power, reciprocity.formulaArg)
        ReciprocityFormulaKind.ACROS_FLAT ->
            stringResource(R.string.reciprocity_formula_acros_flat)
        ReciprocityFormulaKind.ACROS_HALF_STOP ->
            stringResource(R.string.reciprocity_formula_acros_half)
        ReciprocityFormulaKind.ACROS_EXTENDED ->
            stringResource(R.string.reciprocity_formula_acros_ext)
    }
