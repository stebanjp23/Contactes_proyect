package cat.institut.dam.contactes

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.Checkable
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ContacteAdapter(private val onContacteClick: (Contacte) -> Unit) : RecyclerView.Adapter<ContacteAdapter.FilaViewHolder>() {

    private var contactes: List<Contacte> = emptyList()

    fun actualitza(novs: List<Contacte>) {
        contactes = novs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder( //	Crea la vista de una fila utilizando item_contacte.xml.
        parent: ViewGroup,
        viewType: Int

    ): ContacteAdapter.FilaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contacte,parent,false)
        return FilaViewHolder(view)
    }

    //	Introduce los datos de un contacto en esa fila.
    override fun onBindViewHolder(holder: ContacteAdapter.FilaViewHolder, position: Int) {
        val contacto = contactes[position]
        holder.tvInicials.setText(contacto.inicials)
        holder.tvNom.setText(contacto.nom)
        holder.tvCiutat.setText(contacto.ciutat)
        holder.tvCorreu.setText(contacto.email)

        holder.chkFavorit.setOnCheckedChangeListener(null)
        holder.chkFavorit.isChecked = ContactesRepository.esFavorit(contacto.id)

        holder.chkFavorit.setOnCheckedChangeListener { button, bool -> ContactesRepository.alternaFavorit(contacto.id)  }

        holder.itemView.setOnClickListener{
            onContacteClick(contacto)
        }
    }

    //Devuelve cuántos contactos hay en la lista.
    override fun getItemCount(): Int {
        return contactes.size
    }

    class FilaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInicials : TextView = itemView.findViewById(R.id.tvInicials)
        val tvNom : TextView = itemView.findViewById(R.id.tvNom)
        val tvCiutat : TextView = itemView.findViewById(R.id.tvCiutat)
        val tvCorreu : TextView = itemView.findViewById(R.id.tvCorreu)
        val chkFavorit : CheckBox = itemView.findViewById(R.id.chkFavorit)

    }

}


