package com.daedalusapps.mylittleserver.save

data class Skin(
    val id: String,
    val name: String,
    val costCredits: Int,
)

object SkinCatalog {

    const val DEFAULT_SKIN = "beige-box"

    val BASE: List<Skin> = listOf(
        Skin(id = DEFAULT_SKIN, name = "Beige Box", costCredits = 0),
        Skin(id = "chrome-tower", name = "Chrome Tower", costCredits = 50),
        Skin(id = "crt-terminal", name = "CRT Terminal", costCredits = 120),
        Skin(id = "neon-rack", name = "Neon Rack", costCredits = 250),
    )

    fun byId(id: String): Skin? = BASE.firstOrNull { it.id == id }
}
