package com.example.carnet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.carnet.data.TransactionEntity
import com.example.carnet.data.TransactionType
import com.example.carnet.ui.theme.ExpenseRed
import com.example.carnet.ui.theme.ExpenseRedOnDark
import com.example.carnet.ui.theme.IncomeGreen
import com.example.carnet.ui.theme.Ink
import com.example.carnet.ui.theme.Mist
import com.example.carnet.ui.theme.Muted
import com.example.carnet.ui.theme.Paper
import com.example.carnet.util.formatAr
import com.example.carnet.util.formatDate

@Composable
fun HomeRoute(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()

    HomeScreen(state = state, onAddClick = viewModel::openForm)

    if (form.visible) {
        AddTransactionSheet(
            form = form,
            onDismiss = viewModel::closeForm,
            onTypeChange = viewModel::onTypeChange,
            onAmountChange = viewModel::onAmountChange,
            onLabelChange = viewModel::onLabelChange,
            onSave = viewModel::save
        )
    }
}

@Composable
fun HomeScreen(state: HomeUiState, onAddClick: () -> Unit) {
    Scaffold(
        containerColor = Paper,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Ink,
                contentColor = Paper,
                shape = RoundedCornerShape(22.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Nouvelle transaction") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding(),
            // grand espace en bas : le bouton « + » ne cache jamais la dernière ligne
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp)
        ) {
            item {
                Text("Mon budget", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(20.dp))
                BalanceCard(state.balance)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("↙", "Entrées", formatAr(state.income), Modifier.weight(1f))
                    SummaryCard("↗", "Dépenses", formatAr(state.expense), Modifier.weight(1f))
                }
                Spacer(Modifier.height(28.dp))
                Text("Dernières transactions", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
            }

            if (state.transactions.isEmpty()) {
                item { EmptyState() }
            } else {
                items(state.transactions, key = { it.id }) { tx ->
                    TransactionRow(tx)
                    HorizontalDivider(color = Mist)
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Long) {
    Surface(
        color = Ink,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 22.dp)) {
            Text("Solde", color = Color(0xFFBDBDBD), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatAr(balance),
                style = MaterialTheme.typography.displaySmall,
                color = if (balance < 0) ExpenseRedOnDark else Paper
            )
            Spacer(Modifier.height(4.dp))
            Text("Entrées – dépenses", color = Color(0xFFBDBDBD), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SummaryCard(arrow: String, title: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = Mist, shape = RoundedCornerShape(24.dp), modifier = modifier) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text("$arrow  $title", color = Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun TransactionRow(tx: TransactionEntity) {
    val isIncome = tx.type == TransactionType.INCOME
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Mist, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(if (isIncome) "↙" else "↗", color = Ink) }

        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(tx.label, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(formatDate(tx.createdAt), color = Muted, style = MaterialTheme.typography.bodyMedium)
        }

        Text(
            text = (if (isIncome) "+ " else "− ") + formatAr(tx.amount),
            color = if (isIncome) IncomeGreen else ExpenseRed,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(64.dp).background(Mist, CircleShape), contentAlignment = Alignment.Center) {
            Text("Ar", color = Muted, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(16.dp))
        Text("Aucune transaction pour l'instant", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "Appuyez sur + pour noter votre première entrée ou dépense.",
            color = Muted,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
