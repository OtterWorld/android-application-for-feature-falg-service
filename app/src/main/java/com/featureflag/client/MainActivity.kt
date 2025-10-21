package com.featureflag.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.featureflag.client.ui.theme.FeatureFlagClientTheme
import com.featureflag.sdk.model.FeatureFlag

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as FeatureFlagApplication
        val client = app.featureFlagClient

        setContent {
            FeatureFlagClientTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FeatureFlagScreen(client)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureFlagScreen(client: com.featureflag.sdk.FeatureFlagClient) {
    val flags by client.flags.collectAsStateWithLifecycle()
    val loading by client.loading.collectAsStateWithLifecycle()
    val error by client.error.collectAsStateWithLifecycle()

    var refreshing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feature Flags") },
                actions = {
                    IconButton(
                        onClick = {
                            refreshing = true
                        }
                    ) {
                        Text("⟳")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                loading && flags.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                error != null && flags.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = error ?: "Unknown error",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { refreshing = true }) {
                            Text("Retry")
                        }
                    }
                }

                flags.isEmpty() -> {
                    Text(
                        text = "No feature flags found",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(flags) { flag ->
                            FeatureFlagItem(flag)
                        }
                    }
                }
            }

            // Show loading indicator at the top when refreshing
            if (loading && flags.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                )
            }
        }
    }

    // Handle refresh
    LaunchedEffect(refreshing) {
        if (refreshing) {
            client.refresh()
            refreshing = false
        }
    }
}

@Composable
fun FeatureFlagItem(flag: FeatureFlag) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = flag.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = flag.key,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = flag.enabled,
                    onCheckedChange = null, // Read-only for now
                    enabled = false
                )
            }

            if (!flag.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = flag.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
