package cat.institut.dam.contactes

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File


class ContacteDetallActivity : AppCompatActivity() {

    val EXTRA_ID: String = "EXTRA_ID"
    private var id: Int = -1
    private lateinit var ivFoto: ImageView

    private val selectorFoto = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            ContactesRepository.desaFoto(id, uri)
            ivFoto.setImageURI(uri)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detall)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        id = intent.getIntExtra(EXTRA_ID,-1)
        val contacte = ContactesRepository.buscar_contacte(id)
        val esfavorit = ContactesRepository.esFavorit(id)

        val nom : TextView = findViewById(R.id.tvNom)
        val email : TextView = findViewById(R.id.tvEmail)
        val telefon : TextView = findViewById(R.id.tvTelefon)
        val adreca : TextView = findViewById(R.id.tvAdreca)
        val web : TextView = findViewById(R.id.tvWeb)
        val favorit : CheckBox = findViewById(R.id.chkFavorit)

        val btnTrucar : Button = findViewById(R.id.btnTrucar)
        val btnEscriu : Button = findViewById(R.id.btnCorreu)
        val btnMapa : Button = findViewById(R.id.btnMapa)

        val btnWeb : Button = findViewById(R.id.btnWeb)
        val btnAlarma : Button = findViewById(R.id.btnAlarma)
        val btnGaleria : Button = findViewById(R.id.btnGaleria)
        ivFoto = findViewById(R.id.ivFoto)

        val fotoGuardada = ContactesRepository.foto(id)
        if (fotoGuardada != null) {
            ivFoto.setImageURI(fotoGuardada)
        }


        if(contacte != null){
            nom.setText(contacte.nom)
            email.setText(contacte.email)
            telefon.setText(contacte.telefon)
            adreca.setText(contacte.adreçaCompleta)
            web.setText(contacte.web)
            favorit.isChecked = esfavorit

            favorit.setOnCheckedChangeListener { button, bool ->
                ContactesRepository.alternaFavorit(id)
            }

            btnTrucar.setOnClickListener {
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:${contacte.telefon}")
                startActivity(intent)
            }

            btnEscriu.setOnClickListener {
                val escribir = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}"))

                startActivity(escribir)
            }

            btnMapa.setOnClickListener {
                val etiqueta = Uri.encode(contacte.nom)
                val localizar = Intent(Intent.ACTION_VIEW, Uri.parse("geo:${contacte.latitud},${contacte.longitud}?q=${contacte.latitud},${contacte.longitud}(${etiqueta})"))
                startActivity(localizar)
            }

            btnWeb.setOnClickListener {
                val pagina = Intent(Intent.ACTION_VIEW, Uri.parse("https://${contacte.web}"))
                startActivity(pagina)
            }

            btnAlarma.setOnClickListener {
                val alarma = Intent(AlarmClock.ACTION_SET_ALARM)
                alarma.putExtra(AlarmClock.EXTRA_HOUR, 9)
                alarma.putExtra(AlarmClock.EXTRA_MINUTES, 0)
                startActivity(alarma)
            }

            btnGaleria.setOnClickListener {
                selectorFoto.launch(arrayOf("image/*"))
            }



        }else{
            intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

    }
}