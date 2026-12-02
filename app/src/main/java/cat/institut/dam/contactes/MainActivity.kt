package cat.institut.dam.contactes

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.transition.Visibility
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * MainActivity — la llista de contactes.
 *
 * Aquesta classe és l'esquelet de la pràctica: la interfície ja està
 * connectada, però la part de les dades (carregar, filtrar i obrir el
 * detall) la has de fer tu. Busca els TODO.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        /** Codi de la petició de permís de notificacions. */
        private const val REQUEST_NOTIFICACIONS = 100
    }

    private lateinit var etCerca: EditText
    private lateinit var btnActualitza: Button
    private lateinit var pbCarga: ProgressBar
    private lateinit var txtBuit: TextView
    private lateinit var txtAvis: TextView
    private lateinit var rvContactes: RecyclerView
    private val adapter = ContacteAdapter(
        onContacteClick = {contacte ->
            val intent = Intent(this, ContacteDetallActivity::class.java)
            val detalle = ContacteDetallActivity()
            intent.putExtra(detalle.EXTRA_ID,contacte.id)
            startActivity(intent)
        }
    )


    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        creaCanalNotificacions()
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        etCerca = findViewById(R.id.etCerca)
        btnActualitza = findViewById(R.id.btnActualitza)
        pbCarga = findViewById(R.id.pbCarga)
        txtBuit = findViewById(R.id.txtBuit)
        txtAvis = findViewById(R.id.txtAvis)
        rvContactes = findViewById(R.id.rvContactes)

        // TODO 1: crea el teu ContacteAdapter, assigna'l al RecyclerView i
        //         posa-li un LinearLayoutManager.
        //
                rvContactes.layoutManager = LinearLayoutManager(this)
                rvContactes.adapter = adapter


        // TODO 2: el cercador ha de filtrar la llista a cada tecla.
        //
            etCerca.doAfterTextChanged { text ->
                val filtrats  = ContactesRepository.cerca(text.toString())
                txtBuit.visibility = View.GONE

                if (filtrats.isEmpty()){
                    txtBuit.setText("No se ha encontrado ["+text+"]")
                    txtBuit.visibility = View.VISIBLE
                    adapter.actualitza(filtrats)
                }else{
                    adapter.actualitza(filtrats)
                    txtBuit.visibility = View.GONE
                }

            }

        // TODO 3: el botó ha de tornar a carregar els contactes.
        //
            btnActualitza.setOnClickListener {
                carrega()
            }

        // TODO 4: el mètode demanaPermisNotificacions() ja està implementat.
        // Crida'l quan hagis carregat les dades (TODO 5), abans de
        // mostrar la notificació, i gestiona la denegació (TODO 6).
        carrega()
    }

    /**
     * TODO 5: carrega els contactes.
     *
     * La petició HTTP no es pot fer al fil principal: has de fer-la en un
     * fil de segon pla i tornar al fil principal amb un Handler.
     *
     * Si no hi ha xarxa, carrega els contactes del fitxer local
     * `assets/contactes.json` i avisa l'usuari amb `txtAvis`.
     *
     * Quan la llista s'hagi carregat correctament, crida
     * `demanaPermisNotificacions()` abans de mostrar la notificació.
     */
    private fun carrega() {
        // TODO: implementa la càrrega de dades
        pbCarga.visibility = View.VISIBLE //Muestra la barra de carga
        txtAvis.visibility = View.GONE
        Thread {
            // Aquí irá el código que se ejecutará en segundo plano.
            var lista  = ContactesService.desDeXarxa()
            filPrincipal.post {
                if (lista.isEmpty()) {
                    // No hemos recibido contactos.
                    lista = ContactesService.desDeRecurs(this)
                    txtAvis.setText("Contactos cargados Localmente")
                    txtAvis.visibility = View.VISIBLE

                } else {
                    // Hemos recibido contactos.
                    txtAvis.visibility = View.GONE
                }

                ContactesRepository.actualitza(lista) //actualiza la lista con los contactos obtenidos
                adapter.actualitza(lista) //Carga la lista en el recyclerview
                pbCarga.visibility = View.GONE //Oculta la barra de carga
                demanaPermisNotificacions()
            }

        }.start()

    }

    /**
     * A partir d'Android 13 (API 33) cal demanar permís en temps d'execució
     * per poder mostrar notificacions. En versions anteriors el permís no
     * existeix i no cal demanar-lo.
     */
    private fun demanaPermisNotificacions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permissio = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permissio) == PackageManager.PERMISSION_GRANTED) {
            mostraNotificacio(ContactesRepository.llista.size)
            return
        }
        requestPermissions(arrayOf(permissio), REQUEST_NOTIFICACIONS)
    }

    /**
     * Resposta de l'usuari a la petició de permís: si el denega, avisa'l amb
     * un Toast.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICACIONS) {
            val concedit = grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (!concedit) {
                // TODO 6: avisa l'usuari que no es mostraran notificacions
                Toast.makeText(this,"Notificaciones denegadas", Toast.LENGTH_SHORT).show()
            }else{
                mostraNotificacio(ContactesRepository.llista.size)
            }
        }
    }

    private fun creaCanalNotificacions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                "contactes_carregats",
                getString(R.string.canal_notificacions),
                NotificationManager.IMPORTANCE_DEFAULT
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(canal)
        }
    }

    private fun mostraNotificacio(quantitat: Int) {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificacio = NotificationCompat.Builder(this, "contactes_carregats")
            .setSmallIcon(R.drawable.ic_notificacio)
            .setContentTitle(getString(R.string.notificacio_titol))
            .setContentText(getString(R.string.notificacio_text, quantitat))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(1, notificacio)
    }
}
