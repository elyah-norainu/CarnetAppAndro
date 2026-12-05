package com.example.carnet.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.carnet.data.TransactionType
import com.example.carnet.ui.theme.Ink
import com.example.carnet.ui.theme.Mist
import com.example.carnet.ui.theme.Muted
import com.example.carnet.ui.theme.Paper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    form: FormState,
    onDismiss: () -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onSave: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Nouvelle transaction", style = MaterialTheme.typography.headlineMedium)

            Text("Type", color = Muted, style = MaterialTheme.typography.bodyMedium)
            val types = listOf(TransactionType.INCOME to "Entrée", TransactionType.EXPENSE to "Dépense")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                types.forEachIndexed { index, (type, name) ->
                    SegmentedButton(
                        selected = form.type == type,
                        onClick = { onTypeChange(type) },
                        shape = SegmentedButtonDefaults.itemShape(index, types.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = Ink,
                            activeContentColor = Paper,
                            inactiveContainerColor = Paper,
                            inactiveContentColor = Ink
                        )
                    ) { Text(name) }
                }
            }

            OutlinedTextField(
                value = form.amount,
                onValueChange = onAmountChange,
                label = { Text("Montant") },
                suffix = { Text("Ar") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = ThousandsTransformation,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.label,
                onValueChange = onLabelChange,
                label = { Text("Libellé") },
                supportingText = { Text("La date et l'heure sont enregistrées automatiquement.") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                ) { Text("Annuler") }
                Button(
                    onClick = onSave,
                    enabled = form.isValid,
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Ink,
                        contentColor = Paper,
                        disabledContainerColor = Mist,
                        disabledContentColor = Muted
                    )
                ) { Text("Enregistrer") }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Ink,
    focusedLabelColor = Ink,
    cursorColor = Ink,
    unfocusedBorderColor = Color(0xFFD0D0D0)
)

/** Affiche « 12500 » sous la forme « 12 500 » pendant la saisie, sans changer la valeur stockée. */
object ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val out = StringBuilder()
        val originalToTransformed = IntArray(raw.length + 1)
        val transformedToOriginal = mutableListOf(0)

        raw.forEachIndexed { i, c ->
            if (i > 0 && (raw.length - i) % 3 == 0) {
                out.append('\u00A0')
                transformedToOriginal.add(i)
            }
            originalToTransformed[i] = out.length
            out.append(c)
            transformedToOriginal.add(i + 1)
        }
        originalToTransformed[raw.length] = out.length

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) =
                originalToTransformed[offset.coerceIn(0, raw.length)]

            override fun transformedToOriginal(offset: Int) =
                transformedToOriginal[offset.coerceIn(0, transformedToOriginal.lastIndex)]
        }
        return TransformedText(AnnotatedString(out.toString()), mapping)
    }
}
