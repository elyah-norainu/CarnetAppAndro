package com.example.carnet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carnet.data.TransactionEntity
import com.example.carnet.data.TransactionRepository
import com.example.carnet.data.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Données affichées par le tableau de bord et la liste. */
data class HomeUiState(
    val balance: Long = 0,
    val income: Long = 0,
    val expense: Long = 0,
    val transactions: List<TransactionEntity> = emptyList()
)

/** État du formulaire : conservé par le ViewModel, donc survit à la rotation. */
data class FormState(
    val visible: Boolean = false,
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val label: String = ""
) {
    val isValid: Boolean
        get() = (amount.toLongOrNull() ?: 0L) > 0L && label.isNotBlank()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    // Le solde est calculé ici, pas dans l'écran.
    val uiState: StateFlow<HomeUiState> = combine(
        repository.totalIncome,
        repository.totalExpense,
        repository.latest
    ) { income, expense, latest ->
        HomeUiState(
            balance = income - expense,
            income = income,
            expense = expense,
            transactions = latest
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private val _form = MutableStateFlow(FormState())
    val form: StateFlow<FormState> = _form

    fun openForm() = _form.update { it.copy(visible = true) }

    fun closeForm() { _form.value = FormState() }

    fun onTypeChange(type: TransactionType) = _form.update { it.copy(type = type) }

    fun onAmountChange(text: String) =
        _form.update { it.copy(amount = text.filter(Char::isDigit).take(12).trimStart('0')) }

    fun onLabelChange(text: String) = _form.update { it.copy(label = text.take(60)) }

    fun save() {
        val current = _form.value
        if (!current.isValid) return
        viewModelScope.launch {
            repository.add(current.type, current.amount.toLong(), current.label)
            closeForm()
        }
    }
}
