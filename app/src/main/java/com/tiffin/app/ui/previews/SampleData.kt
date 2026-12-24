package com.tiffin.app.ui.previews

import com.tiffin.app.domain.model.DietType
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.MenuDay
import com.tiffin.app.domain.model.Weekday

internal fun previewKitchen(
    id: String,
    name: String,
    cuisine: String,
    pricePerTiffin: Int,
    diet: DietType,
    rating: Double,
    area: String,
    distanceKm: Double,
    description: String,
    dishes: List<List<String>>,
): Kitchen = Kitchen(
    id = id,
    name = name,
    cuisine = cuisine,
    pricePerTiffin = pricePerTiffin,
    diet = diet,
    rating = rating,
    area = area,
    distanceKm = distanceKm,
    description = description,
    weeklyMenu = Weekday.entries.mapIndexed { index, day ->
        MenuDay(day = day, dishes = dishes[index])
    },
)

internal val previewKitchens: List<Kitchen> = listOf(
    previewKitchen(
        id = "madras-tiffin-room",
        name = "Madras Tiffin Room",
        cuisine = "South Indian",
        pricePerTiffin = 95,
        diet = DietType.VEG,
        rating = 4.8,
        area = "Indiranagar",
        distanceKm = 2.1,
        description = "Crisp dosas, fluffy idlis and homely sambar with coconut chutney, ground fresh each morning.",
        dishes = listOf(
            listOf("Masala dosa", "Sambar", "Coconut chutney"),
            listOf("Idli", "Sambar", "Coconut chutney", "Medu vada"),
            listOf("Set dosa", "Vegetable kurma", "Coconut chutney"),
            listOf("Ven pongal", "Sambar", "Coconut chutney", "Medu vada"),
            listOf("Rava dosa", "Sambar", "Tomato chutney"),
            listOf("Upma", "Coconut chutney", "Kesari bath"),
            listOf("Masala dosa", "Idli", "Sambar", "Coconut chutney"),
        ),
    ),
    previewKitchen(
        id = "biryani-bhavan",
        name = "Biryani Bhavan",
        cuisine = "Hyderabadi",
        pricePerTiffin = 160,
        diet = DietType.NON_VEG,
        rating = 4.5,
        area = "HSR Layout",
        distanceKm = 3.4,
        description = "Dum-cooked Hyderabadi biryani with mirchi ka salan and cool raita, portioned generously for a full meal.",
        dishes = listOf(
            listOf("Chicken dum biryani", "Mirchi ka salan", "Onion raita"),
            listOf("Mutton biryani", "Mirchi ka salan", "Cucumber raita"),
            listOf("Chicken 65 biryani", "Onion raita", "Shorba"),
            listOf("Chicken dum biryani", "Mirchi ka salan", "Onion raita"),
            listOf("Mutton biryani", "Mirchi ka salan", "Cucumber raita"),
            listOf("Egg biryani", "Mirchi ka salan", "Onion raita"),
            listOf("Chicken dum biryani", "Mirchi ka salan", "Onion raita", "Double ka meetha"),
        ),
    ),
    previewKitchen(
        id = "kerala-mess",
        name = "Kerala Mess",
        cuisine = "Malayali",
        pricePerTiffin = 145,
        diet = DietType.NON_VEG,
        rating = 4.6,
        area = "Whitefield",
        distanceKm = 8.2,
        description = "Kerala sadhya-style plates with coconut, curry leaves and a rotating non-veg special, served with matta rice.",
        dishes = listOf(
            listOf("Matta rice", "Chicken stew", "Thoran", "Pappadam"),
            listOf("Matta rice", "Fish molee", "Cabbage thoran", "Pappadam"),
            listOf("Appam", "Kadala curry", "Coconut chutney"),
            listOf("Matta rice", "Chicken ularthiyathu", "Thoran", "Pappadam"),
            listOf("Matta rice", "Prawn curry", "Thoran", "Pappadam"),
            listOf("Idiyappam", "Egg curry", "Kadala curry"),
            listOf("Matta rice", "Chicken biryani", "Raita", "Pappadam"),
        ),
    ),
)
