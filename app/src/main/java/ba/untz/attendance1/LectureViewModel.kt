package ba.untz.attendance1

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