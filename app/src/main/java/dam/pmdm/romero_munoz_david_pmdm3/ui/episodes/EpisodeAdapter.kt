
package dam.pmdm.romero_munoz_david_pmdm3.ui.episodes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import dam.pmdm.romero_munoz_david_pmdm3.R
import dam.pmdm.romero_munoz_david_pmdm3.data.Episode
import dam.pmdm.romero_munoz_david_pmdm3.databinding.ItemEpisodeBinding

class EpisodeAdapter(
    private val onClick: (Episode) -> Unit,
    private val onLongClick: (Episode) -> Unit
) : RecyclerView.Adapter<EpisodeAdapter.ViewHolder>() {

    private var episodes = listOf<Episode>()
    private var seenIds = setOf<Int>()
    private var selectedIds = setOf<Int>()

    class ViewHolder(val binding: ItemEpisodeBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun update(
        newEpisodes: List<Episode>,
        newSeenIds: Set<Int>,
        newSelectedIds: Set<Int> = selectedIds
    ) {
        episodes = newEpisodes
        seenIds = newSeenIds
        selectedIds = newSelectedIds
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(
            ItemEpisodeBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun getItemCount() = episodes.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val episode = episodes[position]
        val seen = episode.id in seenIds
        val selected = episode.id in selectedIds
        val context = holder.itemView.context

        with(holder.binding) {
            codeText.text = episode.code
            nameText.text = episode.name
            dateText.text = episode.airDate

            seenText.text = if (seen) "✓ Visto" else "○ No visto"

            val background = when {
                selected -> R.color.verde_neon_seleccionado
                seen -> R.color.verde_neon
                else -> R.color.azul_tarjeta
            }

            val textColor = ContextCompat.getColor(
                context,
                if (selected || seen) R.color.azul_oscuro
                else android.R.color.white
            )

            root.setCardBackgroundColor(
                ContextCompat.getColor(context, background)
            )

            listOf(codeText, nameText, dateText, seenText)
                .forEach { it.setTextColor(textColor) }

            root.setOnClickListener {
                onClick(episode)
            }

            root.setOnLongClickListener {
                onLongClick(episode)
                true
            }
        }
    }
}
