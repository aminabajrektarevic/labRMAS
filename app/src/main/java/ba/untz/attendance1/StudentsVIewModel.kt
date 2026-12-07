package ba.untz.attendance1

import android.os.Build
import android.util.Log
import android.util.Log.e
import androidx.annotation.RequiresExtension
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed interface  StudentsUiState {
    data object Loading : StudentsUiState

    data class Success(val list: List<StudentDto>) : StudentsUiState

    data class Error(val error: String) : StudentsUiState
}

@RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
class StudentsViewModel(
    private val api: StudentsApi = Network.api
) : ViewModel() {
    // TODO: privatni _uiState (počinje sa Loading) i javni uiState
    private val _uiState = MutableStateFlow<StudentsUiState>(
        StudentsUiState.Loading
    )
    val uiState: StateFlow<StudentsUiState> = _uiState.asStateFlow()
    init {
    // TODO: log "StudentsViewModel created", pa load()
        Log.d("Lab7", "StudentsViewModel created")
        load()
    }
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    fun load() {
    // TODO: stanje -> Loading
        _uiState.value = StudentsUiState.Loading
        viewModelScope.launch {
            // TODO: try { api.getStudents() ... Success + log "Loaded N students" }
            try {
                val students = api.getStudents()
                Log.d("Lab7", "Loaded ${students.size} students")
                _uiState.value = StudentsUiState.Success(students)
            } catch (e: IOException) {
                e("Lab7", "Network error while loading students", e)
                _uiState.value = StudentsUiState.Error("No internet or the server is not responding.")
            } catch (e: HttpException) {
                e("Lab7", "HTTP error ${e.code()} while loading students", e)
                _uiState.value = StudentsUiState.Error("Server error (${e.code()}). Please try again.")
            } catch (e: SerializationException) {
                e("Lab7", "JSON parsing error while loading students", e)
                _uiState.value = StudentsUiState.Error("Invalid data format received from the server.")
            }
        }
    }
    // da hvatamo samo greske u internetu ili serveru bez catch bloka za los json app bi pukla zbog koristenja
    //bibiloteke import kotlinx.serialization.SerializationException koja u sebi ima taj exception 
    // TODO: onCleared() sa logom "StudentsViewModel cleared"
    override fun onCleared() {
        super.onCleared()
        Log.d("Lab7", "StudentsViewModel cleared")
    }
}