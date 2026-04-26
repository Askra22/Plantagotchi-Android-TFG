package es.upm.miw.tamamochi.domain.model

import es.upm.miw.tamamochi.R

enum class CharacterType(
    val eggDrawableId: Int,
    val babyDrawableId: Int,
    @JvmField val adultDrawableId: Int,
    val oldDrawableId: Int,
    val deadDrawableId: Int
) {
    AXOLITTLE(R.drawable.axolittle_egg, R.drawable.axolittle_baby, R.drawable.axolittle_default, R.drawable.axolittle_old, R.drawable.axolittle_dead),
    GECKY(R.drawable.gecky_egg, R.drawable.gecky_baby, R.drawable.gecky, R.drawable.gecky_old, R.drawable.gecky_dead),
    LECHUGA(R.drawable.semilla_egg, R.drawable.lechuga_baby, R.drawable.lechuga_adult, R.drawable.lechuga_old, R.drawable.lechuga_dead),
    FRESA(R.drawable.semilla_egg, R.drawable.fresa_baby, R.drawable.fresa_adult, R.drawable.fresa_old, R.drawable.fresa_dead),
    TOMATE(R.drawable.semilla_egg, R.drawable.cherry_baby, R.drawable.cherry_adult, R.drawable.cherry_old, R.drawable.cherry_dead),
    PEPINO(R.drawable.semilla_egg, R.drawable.pepino_baby, R.drawable.pepino_adult, R.drawable.pepino_old, R.drawable.pepino_dead),
    PIMIENTO(R.drawable.semilla_egg, R.drawable.pimiento_baby, R.drawable.pimiento_adult, R.drawable.pimiento_old, R.drawable.pimiento_dead),
    APIO(R.drawable.semilla_egg, R.drawable.apio_baby, R.drawable.apio_adult, R.drawable.apio_old, R.drawable.apio_dead),
    MENTA(R.drawable.semilla_egg, R.drawable.menta_baby, R.drawable.menta_adult, R.drawable.menta_old, R.drawable.menta_dead),
    ALBAHACA(R.drawable.semilla_egg, R.drawable.albahaca_baby, R.drawable.albahaca_adult, R.drawable.albahaca_old, R.drawable.albahaca_dead),
    ESPINACA(R.drawable.semilla_egg, R.drawable.espinaca_baby, R.drawable.espinaca_adult, R.drawable.espinaca_old, R.drawable.espinaca_dead),
    CILANTRO(R.drawable.semilla_egg, R.drawable.cilantro_baby, R.drawable.cilantro_adult, R.drawable.cilantro_old, R.drawable.cilantro_dead);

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