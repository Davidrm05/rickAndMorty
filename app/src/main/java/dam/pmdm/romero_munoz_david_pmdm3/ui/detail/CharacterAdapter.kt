package dam.pmdm.romero_munoz_david_pmdm3.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import dam.pmdm.romero_munoz_david_pmdm3.data.SeriesCharacter
import dam.pmdm.romero_munoz_david_pmdm3.databinding.ItemCharacterBinding

class CharacterAdapter : RecyclerView.Adapter<CharacterAdapter.ViewHolder>() {

    private var characters = listOf<SeriesCharacter>()

    class ViewHolder(val binding: ItemCharacterBinding) : RecyclerView.ViewHolder(binding.root)

    fun update(newCharacters: List<SeriesCharacter>) {
        characters = newCharacters
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemCharacterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = characters.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val character = characters[position]
        holder.binding.characterName.text = character.name
        Glide.with(holder.itemView).load(character.image).into(holder.binding.characterImage)
    }
}