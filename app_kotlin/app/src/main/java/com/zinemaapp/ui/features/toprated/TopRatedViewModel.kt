package com.zinemaapp.ui.features.toprated

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.zinemaapp.domain.model.Film
import com.zinemaapp.domain.model.TvSerie
import com.zinemaapp.domain.usecase.film.GetTopRatedFilmsUseCase
import com.zinemaapp.domain.usecase.tvserie.GetTopRatedSeriesPagingUseCase
import com.zinemaapp.data.datastore.clearJwt
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TopRatedViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val getTopRatedFilmsUseCase: GetTopRatedFilmsUseCase,
    private val getTopRatedSeriesUseCase: GetTopRatedSeriesPagingUseCase
) : ViewModel() {

    var header = "Mejor valoradas"

    var selectedTab by mutableIntStateOf(0)
        private set

    var films by mutableStateOf<Flow<PagingData<Film>>?>(null)
        private set

    var series by mutableStateOf<Flow<PagingData<TvSerie>>?>(null)
        private set

    fun selectTab(index: Int) {
        selectedTab = index
    }

    fun getTopRatedFilms() {
        if (films == null) films = getTopRatedFilmsUseCase()
    }

    fun getTopRatedSeries() {
        if (series == null) series = getTopRatedSeriesUseCase()
    }

    fun logOut(onFinished: () -> Unit) {
        viewModelScope.launch {
            clearJwt(context)
            onFinished()
        }
    }
}