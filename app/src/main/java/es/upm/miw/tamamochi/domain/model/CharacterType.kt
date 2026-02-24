package es.upm.miw.tamamochi.domain.model

import es.upm.miw.tamamochi.R

enum class CharacterType(
    val eggDrawableId: Int,
    val babyDrawableId: Int,
    @JvmField val adultDrawableId: Int,
    val oldDrawableId: Int,
    val deadDrawableId: Int
) {
    AXOLITTLE(
        R.drawable.axolittle_egg,
        R.drawable.axolittle_baby,
        R.drawable.axolittle_default,
        R.drawable.axolittle_old,
        R.drawable.axolittle_dead
    ),
    GECKY(
        R.drawable.gecky_egg,
        R.drawable.gecky_baby,
        R.drawable.gecky,
        R.drawable.gecky_old,
        R.drawable.gecky_dead
    );

    fun getDrawableIdByAge(characterAge: CharacterAge): Int {
        val characterDrawableId: Int
        when (characterAge) {
            CharacterAge.EGG -> characterDrawableId = this.eggDrawableId
            CharacterAge.BABY -> characterDrawableId = this.babyDrawableId
            CharacterAge.ADULT -> characterDrawableId = this.adultDrawableId
            CharacterAge.OLD -> characterDrawableId = this.oldDrawableId
            else -> characterDrawableId = this.deadDrawableId
        }
        return characterDrawableId
    }
}
