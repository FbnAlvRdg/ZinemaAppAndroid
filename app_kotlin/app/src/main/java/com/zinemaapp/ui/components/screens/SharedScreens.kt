package com.zinemaapp.ui.components.screens

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.zinemaapp.ui.model.Media
import com.zinemaapp.ui.navigation.navigator.Navigator
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val mediaDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
fun MediaScreen(navigator: Navigator, media: Media, onLongClick: () -> Unit) {
    val mediaTitle = when (media) {
        is Media.MediaFilm -> {
            media.film.title
        }

        is Media.MediaSerie -> {
            media.serie.name
        }
    } ?: "Sin título"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .combinedClickable(
                onClick = {
                    when (media) {
                        is Media.MediaFilm -> {
                            navigator.navigateToDetailsFilm(media.film.id)
                        }

                        is Media.MediaSerie -> {
                            navigator.navigateToDetailsSerie(media.serie.id)
                        }
                    }
                },
                onLongClick = {
                    onLongClick()
                },
                onLongClickLabel = "Añadir a lista"
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            AsyncImage(
                model = when (media) {
                    is Media.MediaFilm -> {
                        media.film.poster
                    }

                    is Media.MediaSerie -> {
                        media.serie.poster
                    }
                },
                contentDescription = "Póster de $mediaTitle",
                modifier = Modifier
                    .width(70.dp)
                    .aspectRatio(2f / 3f)

            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = mediaTitle,
                    style = MaterialTheme.typography.labelLarge
                )

                val mediaRating = when (media) {
                    is Media.MediaFilm -> media.film.rating
                    is Media.MediaSerie -> media.serie.rating
                }
                Text(
                    text = mediaRating?.let { rating ->
                        "⭐ $rating"
                    } ?: "No disponible",
                    style = MaterialTheme.typography.labelSmall
                )

                val formattedDate = when (media) {
                    is Media.MediaFilm -> media.film.releaseDate?.format(
                        mediaDateFormatter
                    )

                    is Media.MediaSerie -> media.serie.firstAireDate?.let { date ->
                        runCatching {
                            LocalDate.parse(date).format(mediaDateFormatter)
                        }.getOrNull()
                    }
                } ?: "No disponible"

                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

