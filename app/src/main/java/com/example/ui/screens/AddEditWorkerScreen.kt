package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorkerEntity
import com.example.model.TradeCategory
import com.example.ui.components.ArabicKeyboardPanel
import com.example.ui.theme.AmberGoldBright
import kotlinx.coroutines.launch

private enum class FormFieldTarget {
    NAME, PHONE, AREA, RATE, NOTES
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditWorkerScreen(
    existingWorker: WorkerEntity?,
    isLoadingExisting: Boolean = false,
    isSaving: Boolean = false,
    initialTrade: TradeCategory = TradeCategory.ELECTRICIAN,
    onNavigateBack: () -> Unit,
    onValidationError: (String) -> Unit = {},
    onSaveWorker: (
        name: String,
        trade: TradeCategory,
        phone: String,
        cityOrArea: String,
        rateNote: String,
        experienceYears: Int,
        rating: Int,
        isAvailable: Boolean,
        isFavorite: Boolean,
        notes: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = existingWorker != null
    val formKey = existingWorker?.id ?: -1L
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var name by rememberSaveable(formKey) { mutableStateOf(existingWorker?.name ?: "") }
    var selectedTradeId by rememberSaveable(formKey, initialTrade.id) {
        mutableStateOf(existingWorker?.trade?.id ?: initialTrade.id)
    }
    var phone by rememberSaveable(formKey) { mutableStateOf(existingWorker?.phone ?: "") }
    var cityOrArea by rememberSaveable(formKey) { mutableStateOf(existingWorker?.cityOrArea ?: "") }
    var rateNote by rememberSaveable(formKey) { mutableStateOf(existingWorker?.rateNote ?: "") }
    var experienceYears by rememberSaveable(formKey) {
        mutableIntStateOf(existingWorker?.experienceYears ?: 2)
    }
    var rating by rememberSaveable(formKey) { mutableIntStateOf(existingWorker?.rating ?: 5) }
    var isAvailable by rememberSaveable(formKey) {
        mutableStateOf(existingWorker?.isAvailable ?: true)
    }
    var isFavorite by rememberSaveable(formKey) {
        mutableStateOf(existingWorker?.isFavorite ?: false)
    }
    var notes by rememberSaveable(formKey) { mutableStateOf(existingWorker?.notes ?: "") }

    var nameError by rememberSaveable { mutableStateOf(false) }
    var phoneError by rememberSaveable { mutableStateOf(false) }
    var showArabicKeyboard by rememberSaveable { mutableStateOf(true) }
    var activeField by rememberSaveable { mutableStateOf(FormFieldTarget.NAME) }
    val fixFieldsMessage = stringResource(R.string.error_fix_required_fields)

    androidx.compose.runtime.LaunchedEffect(showArabicKeyboard, activeField) {
        if (showArabicKeyboard) {
            keyboardController?.hide()
        }
    }

    val selectedTrade = TradeCategory.fromId(selectedTradeId)
    val arabicKeyboardOptions = KeyboardOptions(hintLocales = LocaleList("ar"))

    fun appendToActiveField(text: String) {
        when (activeField) {
            FormFieldTarget.NAME -> {
                name += text
                if (name.isNotBlank()) nameError = false
            }
            FormFieldTarget.PHONE -> {
                phone += text
                if (phone.isNotBlank()) phoneError = false
            }
            FormFieldTarget.AREA -> cityOrArea += text
            FormFieldTarget.RATE -> rateNote += text
            FormFieldTarget.NOTES -> notes += text
        }
    }

    fun backspaceActiveField() {
        when (activeField) {
            FormFieldTarget.NAME -> if (name.isNotEmpty()) name = name.dropLast(1)
            FormFieldTarget.PHONE -> if (phone.isNotEmpty()) phone = phone.dropLast(1)
            FormFieldTarget.AREA -> if (cityOrArea.isNotEmpty()) cityOrArea = cityOrArea.dropLast(1)
            FormFieldTarget.RATE -> if (rateNote.isNotEmpty()) rateNote = rateNote.dropLast(1)
            FormFieldTarget.NOTES -> if (notes.isNotEmpty()) notes = notes.dropLast(1)
        }
    }

    fun attemptSave() {
        if (isSaving || isLoadingExisting) return
        val validName = name.isNotBlank()
        val validPhone = phone.isNotBlank()
        nameError = !validName
        phoneError = !validPhone
        if (validName && validPhone) {
            onSaveWorker(
                name,
                selectedTrade,
                phone,
                cityOrArea,
                rateNote,
                experienceYears,
                rating,
                isAvailable,
                isFavorite,
                notes
            )
        } else {
            onValidationError(fixFieldsMessage)
            scope.launch {
                scrollState.animateScrollTo(0)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) {
                            stringResource(R.string.edit_worker_title)
                        } else {
                            stringResource(R.string.add_worker_title)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("form_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            showArabicKeyboard = !showArabicKeyboard
                            if (showArabicKeyboard) keyboardController?.hide()
                        },
                        modifier = Modifier.testTag("toggle_arabic_keyboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = stringResource(R.string.action_arabic_keyboard),
                            tint = if (showArabicKeyboard) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    TextButton(
                        onClick = { attemptSave() },
                        enabled = !isSaving && !isLoadingExisting,
                        modifier = Modifier.testTag("top_save_worker_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_save_short),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showArabicKeyboard && !isLoadingExisting,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                ArabicKeyboardPanel(
                    onKeyPress = { appendToActiveField(it) },
                    onBackspace = { backspaceActiveField() },
                    onSpace = { appendToActiveField(" ") },
                    onHide = { showArabicKeyboard = false },
                    preferNumbersMode = activeField == FormFieldTarget.PHONE
                )
            }
        }
    ) { innerPadding ->
        if (isLoadingExisting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (nameError || phoneError) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = fixFieldsMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) nameError = false
                    },
                    label = { Text(stringResource(R.string.field_name_label)) },
                    placeholder = { Text(stringResource(R.string.field_name_hint)) },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text(stringResource(R.string.error_name_required)) }
                    } else {
                        null
                    },
                    keyboardOptions = arabicKeyboardOptions,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            if (it.isFocused) {
                                activeField = FormFieldTarget.NAME
                                if (showArabicKeyboard) keyboardController?.hide()
                            }
                        }
                        .testTag("worker_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        if (it.isNotBlank()) phoneError = false
                    },
                    label = { Text(stringResource(R.string.field_phone_label)) },
                    placeholder = { Text(stringResource(R.string.field_phone_hint)) },
                    isError = phoneError,
                    supportingText = if (phoneError) {
                        { Text(stringResource(R.string.error_phone_required)) }
                    } else {
                        null
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            if (it.isFocused) {
                                activeField = FormFieldTarget.PHONE
                                if (showArabicKeyboard) keyboardController?.hide()
                            }
                        }
                        .testTag("worker_phone_input")
                )

                // Trade Category Picker
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.field_trade_label),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TradeCategory.entries.forEach { trade ->
                                val selected = trade.id == selectedTradeId
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedTradeId = trade.id },
                                    modifier = Modifier.testTag("form_trade_${trade.id}"),
                                    label = { Text(trade.titleAr) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = trade.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = trade.containerColor,
                                        selectedLabelColor = trade.accentColor,
                                        selectedLeadingIconColor = trade.accentColor
                                    )
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = cityOrArea,
                    onValueChange = { cityOrArea = it },
                    label = { Text(stringResource(R.string.field_area_label)) },
                    placeholder = { Text(stringResource(R.string.field_area_hint)) },
                    keyboardOptions = arabicKeyboardOptions,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            if (it.isFocused) {
                                activeField = FormFieldTarget.AREA
                                if (showArabicKeyboard) keyboardController?.hide()
                            }
                        }
                        .testTag("worker_area_input")
                )

                OutlinedTextField(
                    value = rateNote,
                    onValueChange = { rateNote = it },
                    label = { Text(stringResource(R.string.field_rate_label)) },
                    placeholder = { Text(stringResource(R.string.field_rate_hint)) },
                    keyboardOptions = arabicKeyboardOptions,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            if (it.isFocused) {
                                activeField = FormFieldTarget.RATE
                                if (showArabicKeyboard) keyboardController?.hide()
                            }
                        }
                        .testTag("worker_rate_input")
                )

                // Experience Stepper + Rating + Switches
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.field_experience_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = { if (experienceYears > 0) experienceYears-- },
                                    modifier = Modifier.testTag("exp_decrease_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = stringResource(R.string.cd_decrease_experience)
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.experience_years_format, experienceYears),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { if (experienceYears < 60) experienceYears++ },
                                    modifier = Modifier.testTag("exp_increase_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.cd_increase_experience)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.detail_rating_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                for (star in 1..5) {
                                    IconButton(
                                        onClick = { rating = star },
                                        modifier = Modifier.testTag("form_star_$star")
                                    ) {
                                        Icon(
                                            imageVector = if (star <= rating) {
                                                Icons.Rounded.Star
                                            } else {
                                                Icons.Outlined.StarOutline
                                            },
                                            contentDescription = stringResource(R.string.cd_rating_star, star),
                                            tint = if (star <= rating) {
                                                AmberGoldBright
                                            } else {
                                                MaterialTheme.colorScheme.outline
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.detail_availability_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(
                                checked = isAvailable,
                                onCheckedChange = { isAvailable = it },
                                modifier = Modifier.testTag("form_availability_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.stat_favorites),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(
                                checked = isFavorite,
                                onCheckedChange = { isFavorite = it },
                                modifier = Modifier.testTag("form_favorite_switch")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.field_notes_label)) },
                    placeholder = { Text(stringResource(R.string.field_notes_hint)) },
                    keyboardOptions = arabicKeyboardOptions,
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            if (it.isFocused) {
                                activeField = FormFieldTarget.NOTES
                                if (showArabicKeyboard) keyboardController?.hide()
                            }
                        }
                        .testTag("worker_notes_input")
                )

                Button(
                    onClick = { attemptSave() },
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_worker_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_save),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
