package ba.untz.attendance1
import kotlinx.serialization.Serializable

@Serializable
data class StudentDto(
    val id: Int,
    val name: String,
    val index: String,
    val year: Int,
    val photoUrl: String
)