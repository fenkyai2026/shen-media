package id.shenmedia.auto.car

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import id.shenmedia.auto.R
import id.shenmedia.auto.content.AvatarPalette
import id.shenmedia.auto.content.Shortcut
import id.shenmedia.auto.content.ShortcutType

class DockAdapter(
    private val items: List<Shortcut>,
    private val onClick: (Shortcut) -> Unit
) : RecyclerView.Adapter<DockAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.shortcutTitle)
        val avatarText: TextView = view.findViewById(R.id.dockAvatarText)
        val avatarIcon: ImageView = view.findViewById(R.id.dockAvatarIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dock_shortcut, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val shortcut = items[position]
        holder.title.text = shortcut.title

        val color = AvatarPalette.colorFor(holder.itemView.context, shortcut.title)
        val tint = ColorStateList.valueOf(color)
        if (shortcut.type == ShortcutType.STREAM) {
            holder.avatarText.visibility = View.GONE
            holder.avatarIcon.visibility = View.VISIBLE
            holder.avatarIcon.backgroundTintList = tint
        } else {
            holder.avatarIcon.visibility = View.GONE
            holder.avatarText.visibility = View.VISIBLE
            holder.avatarText.backgroundTintList = tint
            holder.avatarText.text = AvatarPalette.initialFor(shortcut.title)
        }

        holder.itemView.setOnClickListener { onClick(shortcut) }
    }

    override fun getItemCount(): Int = items.size
}
