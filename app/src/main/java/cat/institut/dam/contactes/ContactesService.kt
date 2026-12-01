package cat.institut.dam.contactes

import android.content.Context
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log

object ContactesService {
    const val URL_CONTACTES = "https://jsonplaceholder.typicode.com/users"

    fun desDeXarxa(): List<Contacte>{
        val url = URL(URL_CONTACTES)
        val conexion = url.openConnection() as HttpURLConnection
        try {
            conexion.requestMethod = "GET"
            val codiResposta = conexion.responseCode

            Log.d("CONTACTES", "Código HTTP: $codiResposta")
            if (codiResposta == HttpURLConnection.HTTP_OK) {
                val lector = conexion.getInputStream().bufferedReader()
                val text = lector.readText()
                val contactes = parseja(text)
                return contactes
            }else{
                Log.e("ERROR DE LISTA","lista vacia, pasamos a local")
                return emptyList()

            }
        }catch (e: Exception) {
            Log.e("ERROR DE LISTA",e.toString())
            return emptyList()

        }finally {
            conexion.disconnect()
        }

    }

    fun parseja(text: String): List<Contacte>{
        val lista = JSONArray(text)
        val contactes = mutableListOf<Contacte>()

        for (i in 0 until lista.length()) {
            val objecto = lista.getJSONObject(i)
            contactes.add(Contacte.desDeJson(objecto))
        }

        return contactes
    }

    fun desDeRecurs(context: Context): List<Contacte>{
        val contingut = context.assets.open("contactes.json") //Permite acceder a la ubicación del JSON
            .bufferedReader() //Permite leer el archivo
            .use { it.readText() } //Permite usarlo y cerrarlo automaticamente

        return parseja(contingut) //Carga la lista
    }

    fun baixaImatge(url: String): Bitmap?{

        try {
            val connexio = URL(url).openConnection() //Crea la conexión con el servicio
            val imatge = connexio.getInputStream().use {
                BitmapFactory.decodeStream(it)
                //BitmapFactory.decodeStream() interpreta esos datos y los convierte en una imagen.
                //connexio.getInputStream() obtiene los datos que envía el servidor.
            }
            return imatge

        }catch (e: Exception){
            return null
        }

    }
}