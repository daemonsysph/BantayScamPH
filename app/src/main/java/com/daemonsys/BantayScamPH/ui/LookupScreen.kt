package com.daemonsys.BantayScamPH.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.daemonsys.BantayScamPH.data.LookupResult
import com.daemonsys.BantayScamPH.data.PhoneNormalizer
import com.daemonsys.BantayScamPH.data.ScamDatabaseRepository
import com.daemonsys.BantayScamPH.data.ScamEntry
import kotlinx.coroutines.launch

@Composable
fun BantayScamApp(repository: ScamDatabaseRepository) {
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var lookup by remember { mutableStateOf<LookupResult?>(null) }
    var loading by remember { mutableStateOf(false) }
    var databaseReady by remember { mutableStateOf(false) }
    var databaseError by remember { mutableStateOf<String?>(null) }
    var databaseCount by remember { mutableStateOf(0) }
    var databaseStamp by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        runCatching {
            val loaded = repository.load().getOrThrow()
            databaseCount = loaded.database.count
            databaseStamp = loaded.database.upstreamGeneratedAt
            databaseReady = true
        }.onFailure {
            databaseError = "Could not open the offline list. Tap Check number to retry."
        }
    }

    fun performCheck() {
        loading = true
        scope.launch {
            runCatching { repository.load().getOrThrow() }
                .onSuccess { loaded -> lookup = loaded.lookup.lookup(input) }
                // A failed load is reported by the footer status line, not a
                // fabricated "not listed" result. The repository retries from
                // scratch because it does not cache failures.
                .onFailure {
                    lookup = null
                    databaseError = "Could not open the offline list. Tap Check number to retry."
                }
            loading = false
        }
    }

    val invalidMessage = (lookup as? LookupResult.Invalid)?.let { invalidReasonMessage(it.reason) }

    Scaffold { innerPadding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("BantayScam PH", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Check a Philippine number against the bundled community list. " +
                        "Everything runs on your device; nothing is uploaded.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                HorizontalDivider()

                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        lookup = null
                    },
                    label = { Text("Phone number") },
                    placeholder = { Text("0917 123 4567") },
                    singleLine = true,
                    isError = !loading && invalidMessage != null,
                    supportingText = {
                        val message = when {
                            !loading && invalidMessage != null -> invalidMessage
                            !loading && lookup is LookupResult.NotListed ->
                                "Not in the database. That does not mean the number is safe."
                            else -> null
                        }
                        message?.let { Text(it) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = { performCheck() },
                    enabled = input.isNotBlank() && !loading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (loading) "Checking…" else "Check number")
                }

                when (val result = lookup) {
                    is LookupResult.Listed -> ResultCard(entry = result.entry, e164 = result.normalized)
                    is LookupResult.NotListed -> NotListedCard(e164 = result.normalized)
                    is LookupResult.Invalid -> Unit // error shows in the field's supporting text
                    null -> Unit
                }

                if (!databaseReady) {
                    Text(
                        text = databaseError ?: "Loading the offline list…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    Text(
                        text = "Data source: PH Scam DB (MIT), bundled revision $databaseStamp, " +
                            "$databaseCount entries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ResultCard(entry: ScamEntry, e164: String) {
    val container = MaterialTheme.colorScheme.errorContainer
    val onContainer = MaterialTheme.colorScheme.onErrorContainer
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("Listed: caution", style = MaterialTheme.typography.titleMedium, color = onContainer)
        Text("This number appears in the community list with a caution verdict.", color = onContainer)
        Text("Categories: ${entry.categories.joinToString(", ")}", color = onContainer)
        Text("Last reported: ${entry.lastReportedAt ?: "unknown"}", color = onContainer)
        Text("Reports: ${entry.reportCount}", color = onContainer)
        Text(e164, style = MaterialTheme.typography.bodySmall, color = onContainer)
    }
}

@Composable
private fun NotListedCard(e164: String) {
    val container = MaterialTheme.colorScheme.secondaryContainer
    val onContainer = MaterialTheme.colorScheme.onSecondaryContainer
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("Not in the database", style = MaterialTheme.typography.titleMedium, color = onContainer)
        Text("No community report was found for ${e164.ifBlank { "this number" }}.", color = onContainer)
        Text(
            "Absence is not a clean bill of health. Caller numbers can be spoofed " +
                "and numbers can be reassigned.",
            color = onContainer,
        )
    }
}

/** Maps a typed normalization reason to user-facing copy (English for now; brief 2 localizes it). */
private fun invalidReasonMessage(reason: PhoneNormalizer.Reason): String = when (reason) {
    PhoneNormalizer.Reason.Empty -> "Enter a phone number."
    PhoneNormalizer.Reason.HasText ->
        "That includes extra text. Enter only the number, for example 0917 123 4567."
    PhoneNormalizer.Reason.MultipleNumbers ->
        "That looks like more than one number. Check one number at a time."
    PhoneNormalizer.Reason.Foreign -> "BantayScam checks Philippine (+63) numbers only."
    PhoneNormalizer.Reason.TooShort ->
        "That number looks incomplete. Use the full number, and include the area code for landlines."
    PhoneNormalizer.Reason.NotRecognized ->
        "That does not look like a complete Philippine number. Landlines need their area code, for example 02 8123 4567."
}

@Preview(showBackground = true)
@Composable
private fun PreviewBantayScamApp() {
    MaterialTheme {
        BantayScamApp(ScamDatabaseRepository(androidx.compose.ui.platform.LocalContext.current))
    }
}
