package ba.untz.attendance1

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

//StudentsApi.kt – nova datoteka
// importi: Alt+Enter (retrofit2.*, kotlinx.serialization.json.Json,
// okhttp3.MediaType.Companion.toMediaType,
//retrofit2.converter.kotlinx.serialization.asConverterFactory)
// Putanja do fajla, relativno na BASE_URL. U Dijelu 5 mijenjate samo ovo.
const val STUDENTS_PATH = "api/students.json"
// Šta tražimo od servera. Kod koji šalje zahtjev piše Retrofit sam.
interface StudentsApi {
    @GET(STUDENTS_PATH)
    suspend fun getStudents(): List<StudentDto>
}
// Jedan Retrofit za cijelu aplikaciju
object Network {
    // KORISNIK = vaše GitHub ime. Adresa MORA završavati kosom crtom /
    private const val BASE_URL = "https://raw.githubusercontent.com/lejlasaricgt/rmas-api/main/"
    val json = Json { } // za sada bez opcija (Dio 5)
    val api: StudentsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentsApi::class.java)
}