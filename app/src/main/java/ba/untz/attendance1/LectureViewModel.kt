package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LectureUiState(
    val lecture: Lecture,
    val openWindow: Window?=null,
    val checkIns: List<CheckIn> = emptyList(),
    val query: String = "",
    val onlyLate: Boolean = false,
){
    val inWindow: List<CheckIn> get() = if(openWindow==null) checkIns else checkIns.filter { it.window==openWindow }
    val shown: List<CheckIn>  get() = inWindow.filter { it.student.name.contains(query, ignoreCase = true) && if (onlyLate) it.status is CheckInStatus.Late else true}
}
//ako bismo stavili shown da bude u polju kontrukturoa doslo bi do redudancije u smislu da ce shown drzati u sebi query iako jedan vec
//postoji u konstrukciji i kad se query promijeni jer je to unos imena, i kad u professorscreen kazemo query = it na promjeni, mi
//promjenili query u shown-u tkd ce kasnit sa informacijama sve sto zahtijeva izvedene podatke lakse je racunat i mijenjat na jednom mjestu
//i pozivati po potrebi
//dogadjaj u klasi = metoddd

//lectureViewMOdel je jedan za svaki predmet, i napravi se samo jednom itjt, ne nestaje i pravi se opet za druge
//tarik ostaje jer je dodan u cheCKINS KOJI se koristi svugdje, na navigaciji ostaje jos ime RMAS-5 umjesto RMAS-4
//osto je lectureId od prvog viewmodela kreiranog i on se nikad nije obriso pa ostaje isti za svaki ekran
class LectureViewModel(val lectureId: String) : ViewModel() { //val
    private val _uiState = MutableStateFlow(
        LectureUiState(
            lecture = sampleLectures.first{it.id == lectureId},
            checkIns = sampleCheckIns
        )
    )
    val uiState: StateFlow<LectureUiState> = _uiState.asStateFlow()

    fun openWindow(window: Window?){
        _uiState.update { it.copy(openWindow = window) }
    }
    fun setQuery(query: String){
        _uiState.update { it.copy(query = query) }
    }
    fun setOnlyLate(onlyLate: Boolean){
        _uiState.update { it.copy(onlyLate = onlyLate) }
    }
    fun addCheckIn(checkIn: CheckIn){
        _uiState.update { it.copy(checkIns= it.checkIns + checkIn) }
    }
    init {
        Log.d("Lab6", "ViewModel created: $lectureId")
    }
    override fun onCleared() {
        super.onCleared()
        Log.d("Lab6", "ViewModel cleared: $lectureId")
    }
}
//ViewModel je tu da bude zaduzen za stanja naseg ekrana i da on jedini ima pristup tome, kad bi bilo javno
//svaka COmposable funkcija il test mogao bi mijenjati stanje, ovako ogranicavamo da samo to viewmodel moze vidjeti
//i da se sve mora raditi preko njegovij metoda tj dogadjaja setOnlyLatw, openWIndowd itd.