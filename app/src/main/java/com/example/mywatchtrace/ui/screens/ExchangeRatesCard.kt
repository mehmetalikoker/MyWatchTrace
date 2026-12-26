package com.example.mywatchtrace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mywatchtrace.ui.WatchViewModel
import com.example.mywatchtrace.utils.parseRate
import com.example.mywatchtrace.utils.rateToInput
import com.example.mywatchtrace.ui.theme.cardBorder
import com.example.mywatchtrace.ui.theme.cardContainerColor

@Composable
fun ExchangeRatesCard(viewModel: WatchViewModel) {
    val rates by viewModel.exchangeRates.collectAsState()
    val focusManager = LocalFocusManager.current
    var usd by remember(rates) { mutableStateOf(rateToInput(rates.usd)) }
    var eur by remember(rates) { mutableStateOf(rateToInput(rates.eur)) }
    var chf by remember(rates) { mutableStateOf(rateToInput(rates.chf)) }

    val newUsd = parseRate(usd)
    val newEur = parseRate(eur)
    val newChf = parseRate(chf)
    val changed = newUsd != rates.usd || newEur != rates.eur || newChf != rates.chf

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor()),
        border = cardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.CurrencyExchange, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = "Döviz Kurları",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "1 birim dövizin TL karşılığını girin (örn: 42,85). " +
                    if (rates.updatedOn.isBlank()) "Şu an güncel olmayan varsayılan kurlar kullanılıyor." else "Son güncelleme: ${rates.updatedOn}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RateField("USD", usd, newUsd == null, Modifier.weight(1f)) { usd = it }
                RateField("EUR", eur, newEur == null, Modifier.weight(1f)) { eur = it }
                RateField("CHF", chf, newChf == null, Modifier.weight(1f)) { chf = it }
            }
            Button(
                onClick = {
                    if (newUsd != null && newEur != null && newChf != null) {
                        focusManager.clearFocus()
                        viewModel.updateExchangeRates(newUsd, newEur, newChf)
                    }
                },
                enabled = changed && newUsd != null && newEur != null && newChf != null,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Kurları Kaydet") }
        }
    }
}

@Composable
private fun RateField(
    label: String,
    value: String,
    isError: Boolean,
    modifier: Modifier,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}
