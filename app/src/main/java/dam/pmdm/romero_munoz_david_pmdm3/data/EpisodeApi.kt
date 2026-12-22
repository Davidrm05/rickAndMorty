package dam.pmdm.romero_munoz_david_pmdm3.data

import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class Episode(
    val id: Int,
    val name: String,
    @SerializedName("air_date") val airDate: String,
    @SerializedName("episode") val code: String,
    val characters: List<String>
)

data class PageInfo(val count: Int, val pages: Int)

data class EpisodeResponse(val info: PageInfo, val results: List<Episode>)

data class SeriesCharacter(val id: Int, val name: String, val image: String)

interface ApiService {
    @GET("episode")
    fun getEpisodes(@Query("page") page: Int): Call<EpisodeResponse>

    // Dentro de interface ApiService (necesita import retrofit2.http.Path)
    @GET("character/{ids}")
    fun getCharacters(@Path("ids") ids: String): Call<List<SeriesCharacter>>

    // Con un solo id la API no devuelve una lista
    @GET("character/{id}")
    fun getCharacter(@Path("id") id: String): Call<SeriesCharacter>
}

object ApiClient {
    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://rickandmortyapi.com/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}