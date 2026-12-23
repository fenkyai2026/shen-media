package id.shenmedia.auto.ui.phone

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.switchmaterial.SwitchMaterial
import id.shenmedia.auto.R
import id.shenmedia.auto.content.AvatarPalette
import id.shenmedia.auto.content.Shortcut
import id.shenmedia.auto.content.ShortcutType

class ShortcutAdapter(
    private val items: MutableList<Shortcut>,
    private val onToggle: (Shortcut, Boolean) -> Unit,
    private val onLogin: (Shortcut) -> Unit
) : RecyclerView.Adapter<ShortcutAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val avatarText: TextView = view.findViewById(R.id.rowAvatarText)
        val avatarIcon: ImageView = view.findViewById(R.id.rowAvatarIcon)
        val title: TextView = view.findViewById(R.id.rowTitle)
        val subtitle: TextView = view.findViewById(R.id.rowSubtitle)
        val enabledSwitch: SwitchMaterial = view.findViewById(R.id.rowEnabledSwitch)
        val loginButton: View = view.findViewById(R.id.rowLoginButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_shortcut, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val shortcut = items[position]
        holder.title.text = shortcut.title
        holder.subtitle.text = shortcut.url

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

        holder.enabledSwitch.setOnCheckedChangeListener(null)
        holder.enabledSwitch.isChecked = shortcut.enabled
        holder.enabledSwitch.setOnCheckedChangeListener { _, checked -> onToggle(shortcut, checked) }
        holder.loginButton.setOnClickListener { onLogin(shortcut) }
    }

    override fun getItemCount(): Int = items.size
}
