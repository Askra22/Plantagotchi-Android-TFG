package es.upm.miw.tamamochi.view

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterAge

class CharacterListViewAdapter(
    private val context: Context?,
    private val characters: MutableList<Character>?
) : BaseAdapter() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)

    internal class CharacterViewHolder {
        var ivCharacter: ImageView? = null
        var tvCharacterName: TextView? = null
        var tvCharacterType: TextView? = null
        var tvCharacterBirthDate: TextView? = null
    }

    override fun getCount(): Int {
        return characters?.size ?: 0
    }

    override fun getItem(position: Int): Any? {
        return characters?.get(position)
    }

    override fun getItemId(position: Int): Long {
        return characters?.get(position)?.characterId?.hashCode()?.toLong() ?: 0L
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        var view = convertView
        val viewHolder: CharacterViewHolder

        if (view == null) {
            viewHolder = CharacterViewHolder()
            view = inflater.inflate(R.layout.character_list_item, parent, false)
            viewHolder.ivCharacter = view.findViewById(R.id.ivCharacterImg)
            viewHolder.tvCharacterName = view.findViewById(R.id.tvCharacterName)
            viewHolder.tvCharacterType = view.findViewById(R.id.tvCharacterType)
            viewHolder.tvCharacterBirthDate = view.findViewById(R.id.tvCharacterBirthDate)
            view.tag = viewHolder
        } else {
            viewHolder = view.tag as CharacterViewHolder
        }

        characters?.get(position)?.let { character ->
            val characterAge = if (character.alive == true) {
                CharacterAge.getCharacterAge(character.characterBirthDate)
            } else {
                CharacterAge.DEAD
            }

            character.characterType?.getDrawableIdByAge(characterAge)?.let { drawableId ->
                viewHolder.ivCharacter?.setImageResource(drawableId)
            }

            viewHolder.tvCharacterName?.text = character.characterName
            viewHolder.tvCharacterType?.text = character.characterType?.toString()
            viewHolder.tvCharacterBirthDate?.text = character.characterBirthDate?.toString()
        }

        return view!!
    }
}