package es.upm.miw.tamamochi.view

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterAge

class CharacterListViewAdapter(
    context: Context?,
    private val characters: MutableList<Character>?,
    private val onMonitorClick: (Character) -> Unit
) : BaseAdapter() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)
    private val expandedPositions = mutableSetOf<Int>()

    internal class CharacterViewHolder(view: View) {
        val ivCharacter: ImageView = view.findViewById(R.id.ivCharacterImg)
        val tvCharacterName: TextView = view.findViewById(R.id.tvCharacterName)
        val tvCharacterType: TextView = view.findViewById(R.id.tvCharacterType)
        val tvCharacterBirthDate: TextView = view.findViewById(R.id.tvCharacterBirthDate)
        val cardDetails: LinearLayout = view.findViewById(R.id.cardDetails)
        val tvParamTemp: TextView = view.findViewById(R.id.tvParamTemp)
        val tvParamPh: TextView = view.findViewById(R.id.tvParamPh)
        val tvParamHum: TextView = view.findViewById(R.id.tvParamHum)
        val tvParamLight: TextView = view.findViewById(R.id.tvParamLight)
        val tvParamCo2: TextView = view.findViewById(R.id.tvParamCo2)
        val tvParamNpk: TextView = view.findViewById(R.id.tvParamNpk)
        val btnMonitor: Button = view.findViewById(R.id.btnMonitor)
    }

    override fun getCount(): Int = characters?.size ?: 0

    override fun getItem(position: Int): Any? = characters?.get(position)

    override fun getItemId(position: Int): Long = characters?.get(position)?.characterId?.hashCode()?.toLong() ?: 0L

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val viewHolder: CharacterViewHolder

        if (convertView == null) {
            view = inflater.inflate(R.layout.character_list_item, parent, false)
            viewHolder = CharacterViewHolder(view)

            viewHolder.btnMonitor.isFocusable = false
            viewHolder.btnMonitor.isFocusableInTouchMode = false

            view.tag = viewHolder
        } else {
            view = convertView
            viewHolder = view.tag as CharacterViewHolder
        }

        characters?.get(position)?.let { character ->
            val characterAge = if (character.alive == true) {
                CharacterAge.getCharacterAge(character.characterBirthDate)
            } else {
                CharacterAge.DEAD
            }

            character.characterType?.getDrawableIdByAge(characterAge)?.let { drawableId ->
                viewHolder.ivCharacter.setImageResource(drawableId)
            }

            viewHolder.tvCharacterName.text = character.characterName
            viewHolder.tvCharacterType.text = character.characterType?.toString()
            viewHolder.tvCharacterBirthDate.text = character.characterBirthDate?.toString()

            viewHolder.tvParamTemp.text = "Temperatura: ${character.minTemp ?: "--"} - ${character.maxTemp ?: "--"} °C"
            viewHolder.tvParamPh.text = "pH: ${character.minPh ?: "--"} - ${character.maxPh ?: "--"}"
            viewHolder.tvParamHum.text = "Humedad: ${character.minHumidity ?: "--"} - ${character.maxHumidity ?: "--"} %"
            viewHolder.tvParamLight.text = "Luz: ${character.minLight ?: "--"} - ${character.maxLight ?: "--"} Lux"
            viewHolder.tvParamCo2.text = "CO2: ${character.minCo2 ?: "--"} - ${character.maxCo2 ?: "--"} ppm"
            viewHolder.tvParamNpk.text = "NPK (ppm): N(${character.minN ?: "--"}-${character.maxN ?: "--"}) P(${character.minP ?: "--"}-${character.maxP ?: "--"}) K(${character.minK ?: "--"}-${character.maxK ?: "--"})"

            val isExpanded = expandedPositions.contains(position)
            viewHolder.cardDetails.visibility = if (isExpanded) View.VISIBLE else View.GONE

            view.setOnClickListener {
                if (expandedPositions.contains(position)) {
                    expandedPositions.remove(position)
                    viewHolder.cardDetails.visibility = View.GONE
                } else {
                    expandedPositions.add(position)
                    viewHolder.cardDetails.visibility = View.VISIBLE
                }
            }

            viewHolder.btnMonitor.setOnClickListener {
                onMonitorClick(character)
            }
        }

        return view
    }
}