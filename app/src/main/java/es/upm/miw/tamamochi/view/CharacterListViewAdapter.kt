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
    private val context: Context?,
    private val characters: MutableList<Character>?,
    private val onMonitorClick: (Character) -> Unit
) : BaseAdapter() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)
    private val expandedPositions = mutableSetOf<Int>()

    internal class CharacterViewHolder {
        var ivCharacter: ImageView? = null
        var tvCharacterName: TextView? = null
        var tvCharacterType: TextView? = null
        var tvCharacterBirthDate: TextView? = null

        var cardDetails: LinearLayout? = null
        var tvParamTemp: TextView? = null
        var tvParamPh: TextView? = null
        var tvParamHum: TextView? = null
        var tvParamLight: TextView? = null
        var tvParamCo2: TextView? = null
        var tvParamNpk: TextView? = null
        var btnMonitor: Button? = null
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

            viewHolder.cardDetails = view.findViewById(R.id.cardDetails)
            viewHolder.tvParamTemp = view.findViewById(R.id.tvParamTemp)
            viewHolder.tvParamPh = view.findViewById(R.id.tvParamPh)
            viewHolder.tvParamHum = view.findViewById(R.id.tvParamHum)
            viewHolder.tvParamLight = view.findViewById(R.id.tvParamLight)
            viewHolder.tvParamCo2 = view.findViewById(R.id.tvParamCo2)
            viewHolder.tvParamNpk = view.findViewById(R.id.tvParamNpk)
            viewHolder.btnMonitor = view.findViewById(R.id.btnMonitor)

            viewHolder.btnMonitor?.isFocusable = false
            viewHolder.btnMonitor?.isFocusableInTouchMode = false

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

            viewHolder.tvParamTemp?.text = "Temperatura: ${character.minTemp ?: "--"} - ${character.maxTemp ?: "--"} °C"
            viewHolder.tvParamPh?.text = "pH: ${character.minPh ?: "--"} - ${character.maxPh ?: "--"}"
            viewHolder.tvParamHum?.text = "Humedad: ${character.minHumidity ?: "--"} - ${character.maxHumidity ?: "--"} %"
            viewHolder.tvParamLight?.text = "Luz: ${character.minLight ?: "--"} - ${character.maxLight ?: "--"} Lux"
            viewHolder.tvParamCo2?.text = "CO2: ${character.minCo2 ?: "--"} - ${character.maxCo2 ?: "--"} ppm"
            viewHolder.tvParamNpk?.text = "NPK (ppm): N(${character.minN ?: "--"}-${character.maxN ?: "--"}) P(${character.minP ?: "--"}-${character.maxP ?: "--"}) K(${character.minK ?: "--"}-${character.maxK ?: "--"})"

            val isExpanded = expandedPositions.contains(position)
            viewHolder.cardDetails?.visibility = if (isExpanded) View.VISIBLE else View.GONE

            view?.setOnClickListener {
                if (expandedPositions.contains(position)) {
                    expandedPositions.remove(position)
                    viewHolder.cardDetails?.visibility = View.GONE
                } else {
                    expandedPositions.add(position)
                    viewHolder.cardDetails?.visibility = View.VISIBLE
                }
            }

            viewHolder.btnMonitor?.setOnClickListener {
                onMonitorClick(character)
            }
        }

        return view!!
    }
}