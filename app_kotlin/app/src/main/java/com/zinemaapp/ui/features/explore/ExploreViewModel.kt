package com.zinemaapp.ui.features.explore

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.zinemaapp.data.datastore.clearJwt
import com.zinemaapp.domain.model.Film
import com.zinemaapp.domain.model.Genre
import com.zinemaapp.domain.model.TvSerie
import com.zinemaapp.domain.usecase.film.GetFilmsByGenreUseCase
import com.zinemaapp.domain.usecase.film.GetMostPopularFilmsUseCase
import com.zinemaapp.domain.usecase.genre.GetFilmGenresUseCase
import com.zinemaapp.domain.usecase.genre.GetTvSeriesGenresUseCase
import com.zinemaapp.domain.usecase.tvserie.GetMostPopularTvSeriesUseCase
import com.zinemaapp.domain.usecase.tvserie.GetSeriesByGenreUseCase
import com.zinemaapp.ui.uistate.UiState
import com.zinemaapp.core.error.mapper.toAppError
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val getMostPopularFilmsUseCase: GetMostPopularFilmsUseCase,
    private val getMostPopularTvSeriesUseCase: GetMostPopularTvSeriesUseCase,
    private val getFilmGenresUseCase: GetFilmGenresUseCase,
    private val getTvSeriesGenresUseCase: GetTvSeriesGenresUseCase,
    private val getFilmsByGenreUseCase: GetFilmsByGenreUseCase,
    private val getSeriesByGenreUseCase: GetSeriesByGenreUseCase
) : ViewModel() {
    var selectedTab by mutableIntStateOf(0)
        private set

    var filmGenres by mutableStateOf<List<Genre>>(emptyList())
        private set

    var tvSeriesGenres by mutableStateOf<List<Genre>>(emptyList())
        private set

    var films by mutableStateOf<Flow<PagingData<Film>>?>(null)
        private set

    var tvSeries by mutableStateOf<Flow<PagingData<TvSerie>>?>(null)
        private set

    var filmGenresUiState by mutableStateOf(UiState(isLoading = true))
        private set

    var tvSeriesGenresUiState by mutableStateOf(UiState(isLoading = true))
        private set

    fun selectTab(index: Int) {
        selectedTab = index
    }

    fun getFilmGenres() {
        viewModelScope.launch {
            try {
                filmGenresUiState = filmGenresUiState.copy(
                    isLoading = true,
                    error = null
                )
                filmGenres = getFilmGenresUseCase()
            } catch (e: Exception) {
                filmGenresUiState = filmGenresUiState.copy(
                    error = e.toAppError()
                )
            } finally {
                filmGenresUiState = filmGenresUiState.copy(
                    isLoading = false
                )
            }
        }
    }

    fun getTvSeriesGenres() {
        viewModelScope.launch {
            try {
                tvSeriesGenresUiState = tvSeriesGenresUiState.copy(
                    isLoading = true,
                    error = null
                )
                tvSeriesGenres = getTvSeriesGenresUseCase()
            } catch (e: Exception) {
                tvSeriesGenresUiState = tvSeriesGenresUiState.copy(
                    error = e.toAppError()
                )
            } finally {
                tvSeriesGenresUiState = tvSeriesGenresUiState.copy(
                    isLoading = false
                )
            }
        }
    }

    fun loadInitialFilms() {
        films = getMostPopularFilmsUseCase()
    }

    fun loadInitialTvSeries() {
        tvSeries = getMostPopularTvSeriesUseCase()
    }

    fun getFilmsByGenre(genreId: Int) {
        films = getFilmsByGenreUseCase(genreId)
    }

    fun getSeriesByGenre(genreId: Int) {
        tvSeries = getSeriesByGenreUseCase(genreId)
    }

    fun logOut(onFinished: () -> Unit) {
        viewModelScope.launch {
            clearJwt(context)
            onFinished()
        }
    }
}