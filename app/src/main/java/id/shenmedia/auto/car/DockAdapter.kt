package id.shenmedia.auto.car

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import id.shenmedia.auto.R
import id.shenmedia.auto.content.Shortcut

class DockAdapter(
    private val items: List<Shortcut>,
    private val onClick: (Shortcut) -> Unit
) : RecyclerView.Adapter<DockAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.shortcutTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dock_shortcut, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val shortcut = items[position]
        holder.title.text = shortcut.title
        holder.itemView.setOnClickListener { onClick(shortcut) }
    }

    override fun getItemCount(): Int = items.size
}
