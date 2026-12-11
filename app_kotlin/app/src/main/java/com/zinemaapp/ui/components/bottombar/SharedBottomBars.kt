package com.zinemaapp.ui.components.bottombar


import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.zinemaapp.R

@Composable
fun AppBottomBar(
    selectedDestination: MainDestination,
    onExplore: () -> Unit,
    onList: () -> Unit,
    onMostPopular: () -> Unit,
    onTopRated: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedDestination == MainDestination.EXPLORE,
            onClick = onExplore,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.home_icon),
                    contentDescription = null
                )
            },
            label = {
                Text(
                    text = "Explorar"
                )
            }
        )

        NavigationBarItem(
            selected = selectedDestination == MainDestination.MOST_POPULAR,
            onClick = onMostPopular,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.most_popular_icon),
                    contentDescription = null
                )
            },
            label = {
                Text(
                    text = "Populares"
                )
            }
        )

        NavigationBarItem(
            selected = selectedDestination == MainDestination.TOP_RATED,
            onClick = onTopRated,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.top_rated_icon),
                    contentDescription = null
                )
            },
            label = {
                Text(
                    text = "Mejor valoradas"
                )
            }
        )

        NavigationBarItem(
            selected = selectedDestination == MainDestination.LISTS,
            onClick = onList,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.lists_icon),
                    contentDescription = null
                )
            },
            label = {
                Text(
                    text = "Listas"
                )
            }
        )
    }
}