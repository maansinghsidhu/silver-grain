package io.appfactory.silvergrain.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.domain.FilmStock
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.domain.FilmType

@Composable
fun FilmStockPickerDialog(
    selectedStockId: String,
    onSelect: (FilmStock) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filterTypeName by rememberSaveable { mutableStateOf<String?>(null) }
    val filterType = filterTypeName?.let { name -> runCatching { FilmType.valueOf(name) }.getOrNull() }

    val filtered =
        remember(query, filterType) {
            FilmStockCatalog.stocks.filter { stock ->
                val matchesType = filterType == null || stock.type == filterType
                val matchesQuery =
                    query.isBlank() ||
                        stock.fullName.contains(query, ignoreCase = true) ||
                        stock.boxIso.toString().contains(query) ||
                        stock.process.contains(query, ignoreCase = true)
                matchesType && matchesQuery
            }
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.stock_picker_title_format, FilmStockCatalog.stocks.size),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        text = {
            FilmStockPickerBody(
                query = query,
                filterType = filterType,
                filtered = filtered,
                selectedStockId = selectedStockId,
                onQueryChange = { query = it },
                onFilterTypeChange = { filterTypeName = it?.name },
                onSelect = {
                    onSelect(it)
                    onDismiss()
                },
            )
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("btn_stock_picker_close"),
            ) {
                Text(stringResource(R.string.action_close), maxLines = 1)
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun FilmStockPickerBody(
    query: String,
    filterType: FilmType?,
    filtered: List<FilmStock>,
    selectedStockId: String,
    onQueryChange: (String) -> Unit,
    onFilterTypeChange: (FilmType?) -> Unit,
    onSelect: (FilmStock) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().semantics { testTagsAsResourceId = true }) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.stock_picker_search_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("stock_search_input"),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = filterType == null,
                onClick = { onFilterTypeChange(null) },
                label = {
                    Text(
                        stringResource(R.string.stock_picker_filter_all),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag("stock_filter_all"),
            )
            FilterChip(
                selected = filterType == FilmType.BW_NEGATIVE,
                onClick = { onFilterTypeChange(FilmType.BW_NEGATIVE) },
                label = {
                    Text(
                        stringResource(R.string.stock_picker_filter_bw),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag("stock_filter_bw"),
            )
            FilterChip(
                selected = filterType == FilmType.COLOR_NEGATIVE,
                onClick = { onFilterTypeChange(FilmType.COLOR_NEGATIVE) },
                label = {
                    Text(
                        stringResource(R.string.stock_picker_filter_c41),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag("stock_filter_c41"),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
            items(filtered, key = { it.id }) { stock ->
                StockPickerRow(
                    stock = stock,
                    isSelected = stock.id == selectedStockId,
                    onClick = { onSelect(stock) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun StockPickerRow(
    stock: FilmStock,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 10.dp, horizontal = 4.dp)
                .testTag("stock_item_${stock.id}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = stock.fullName,
                style = MaterialTheme.typography.titleMedium,
                color =
                    if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(stock.characterNotesRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.stock_picker_iso_format, stock.boxIso),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
            )
            Text(
                text = stock.process,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
