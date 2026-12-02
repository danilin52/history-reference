package ru.danilin52.historyreference.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import ru.danilin52.historyreference.R
import ru.danilin52.historyreference.data.remote.WikiClient
import ru.danilin52.historyreference.data.remote.WikiSummary
import java.io.IOException

private sealed interface WikiState {
    data object Loading : WikiState
    data class Content(val summary: WikiSummary) : WikiState
    data class Error(val message: String) : WikiState
}

@Composable
fun WikipediaCard(
    title: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var retryKey by remember(title) { mutableIntStateOf(0) }
    var state by remember(title) { mutableStateOf<WikiState>(WikiState.Loading) }

    LaunchedEffect(title, retryKey) {
        state = WikiState.Loading
        state = try {
            val summary = WikiClient.api.summary(title)
            if (summary.extract.isNullOrBlank()) {
                WikiState.Error(context.getString(R.string.wiki_error_no_extract))
            } else {
                WikiState.Content(summary)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpException) {
            WikiState.Error(
                if (error.code() == 404) {
                    context.getString(R.string.wiki_error_not_found)
                } else {
                    context.getString(R.string.wiki_error_http, error.code())
                }
            )
        } catch (error: IOException) {
            WikiState.Error(context.getString(R.string.wiki_error_network))
        } catch (error: Exception) {
            WikiState.Error(context.getString(R.string.wiki_error_generic))
        }
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.wiki_title),
                    style = MaterialTheme.typography.titleSmall
                )
            }

            when (val current = state) {
                WikiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = stringResource(R.string.wiki_loading),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                is WikiState.Content -> {
                    current.summary.thumbnail?.source?.let { imageUrl ->
                        var imageFailed by remember(imageUrl) { mutableStateOf(false) }
                        if (!imageFailed) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = current.summary.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentScale = ContentScale.Crop,
                                onError = { imageFailed = true }
                            )
                        }
                    }
                    Text(
                        text = current.summary.title ?: title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = current.summary.extract.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                is WikiState.Error -> {
                    Text(
                        text = current.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    OutlinedButton(onClick = { retryKey++ }) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }
        }
    }
}
