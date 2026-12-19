package com.asharabbas.vfitra.data

/** Familiar Pakistani home foods with approximate nutrition per suggested serving. */
object MealLibrary {
    private fun bi(en: String, ur: String) = Bi(en, ur)

    val all: List<Meal> = listOf(
        // Breakfast
        Meal("b_chana", MealSlot.BREAKFAST, bi("Chana Chaat", "چنا چاٹ"), bi("Boiled chickpeas with tomato, cucumber, lemon and mild spices.", "ابلے چنے، ٹماٹر، کھیرا، لیموں اور ہلکے مصالحے کے ساتھ۔"), bi("1 bowl (200 g)", "1 پیالی (200 گرام)"), 280, 12, 46, 6, emptySet(), true, art = MealArt.CHANA),
        Meal("b_omelette", MealSlot.BREAKFAST, bi("Vegetable Omelette with Roti", "سبزی آملیٹ اور روٹی"), bi("Two-egg omelette with onion, tomato and coriander, served with one roti.", "دو انڈوں کا آملیٹ پیاز، ٹماٹر اور دھنیے کے ساتھ، ایک روٹی کے ساتھ۔"), bi("2 eggs + 1 roti", "2 انڈے + 1 روٹی"), 390, 20, 34, 19, setOf("eggs", "gluten"), true, art = MealArt.OMELETTE),
        Meal("b_oats", MealSlot.BREAKFAST, bi("Banana & Date Oat Bowl", "کیلا اور کھجور اوٹس"), bi("Warm oats topped with banana slices, dates and a little milk.", "گرم اوٹس پر کیلا، کھجوریں اور تھوڑا دودھ۔"), bi("1 bowl (250 g)", "1 پیالی (250 گرام)"), 340, 11, 58, 8, setOf("gluten", "dairy"), true, art = MealArt.OATS),
        Meal("b_yogurt", MealSlot.BREAKFAST, bi("Yogurt & Fruit Bowl", "دہی اور پھل کا پیالہ"), bi("Plain dahi with seasonal fruit and a few crushed almonds.", "سادہ دہی، موسمی پھل اور تھوڑے پسے بادام۔"), bi("1 bowl (250 g)", "1 پیالی (250 گرام)"), 230, 12, 32, 6, setOf("dairy", "nuts"), true, art = MealArt.YOGURT_BOWL),
        Meal("b_bhurji", MealSlot.BREAKFAST, bi("Egg Bhurji with Roti", "انڈا بھرجی اور روٹی"), bi("Scrambled eggs with tomato and green chilli, served with one roti.", "ٹماٹر اور ہری مرچ والے بھرجی انڈے، ایک روٹی کے ساتھ۔"), bi("2 eggs + 1 roti", "2 انڈے + 1 روٹی"), 410, 20, 36, 20, setOf("eggs", "gluten"), true, art = MealArt.EGG_TOAST),
        Meal("b_fruit", MealSlot.BREAKFAST, bi("Seasonal Fruit Bowl", "موسمی پھلوں کا پیالہ"), bi("Apple, banana, guava or melon — whatever is fresh in your home.", "سیب، کیلا، امرود یا خربوزہ — جو بھی تازہ دستیاب ہو۔"), bi("1 large bowl (300 g)", "1 بڑا پیالہ (300 گرام)"), 180, 2, 44, 1, emptySet(), true, art = MealArt.FRUIT),

        // Lunch
        Meal("l_dalChawal", MealSlot.LUNCH, bi("Daal Chawal", "دال چاول"), bi("Yellow daal with steamed rice and a fresh cucumber-tomato salad.", "زرد دال، ابلے چاول اور تازہ کھیرا ٹماٹر سلاد۔"), bi("1 bowl daal + 1 cup rice", "1 پیالی دال + 1 کپ چاول"), 420, 15, 76, 8, emptySet(), true, art = MealArt.DAL_RICE),
        Meal("l_chickenRoti", MealSlot.LUNCH, bi("Chicken Salan with Roti", "چکن سالن اور روٹی"), bi("Home-style chicken curry with one whole-wheat roti.", "گھر کے انداز کا چکن سالن اور ایک چکی کی روٹی۔"), bi("1 bowl + 1 roti", "1 پیالی + 1 روٹی"), 480, 32, 46, 18, setOf("gluten"), false, art = MealArt.CHICKEN_ROTI),
        Meal("l_palakChana", MealSlot.LUNCH, bi("Palak Chana with Roti", "پالک چنا اور روٹی"), bi("Spinach and chickpea curry with one roti.", "پالک اور چنے کا سالن، ایک روٹی کے ساتھ۔"), bi("1 bowl + 1 roti", "1 پیالی + 1 روٹی"), 390, 16, 58, 10, setOf("gluten"), true, art = MealArt.VEG_CURRY),
        Meal("l_fishRice", MealSlot.LUNCH, bi("Fish Curry with Rice", "مچھلی کا سالن اور چاول"), bi("Light fish curry with steamed rice and lemon.", "ہلکا مچھلی کا سالن، ابلے چاول اور لیموں۔"), bi("1 bowl + 1 cup rice", "1 پیالی + 1 کپ چاول"), 450, 31, 58, 11, setOf("fish"), false, fish = true, art = MealArt.FISH_RICE),
        Meal("l_chanaSalad", MealSlot.LUNCH, bi("Chickpea & Veggie Salad", "چنا اور سبزی سلاد"), bi("Chickpeas, cucumber, tomato, onion and mint yogurt dressing on the side.", "چنے، کھیرا، ٹماٹر، پیاز اور پودینے کی دہی ڈریسنگ الگ۔"), bi("1 large bowl", "1 بڑا پیالہ"), 310, 14, 48, 8, emptySet(), true, art = MealArt.CHANA),
        Meal("l_vegRice", MealSlot.LUNCH, bi("Mixed Vegetable Rice", "مکس سبزی چاول"), bi("Rice cooked with peas, carrot, potato and mild spices.", "مٹر، گاجر، آلو اور ہلکے مصالحوں کے ساتھ پکے چاول۔"), bi("1 bowl (300 g)", "1 پیالی (300 گرام)"), 360, 8, 68, 9, emptySet(), true, art = MealArt.RICE_BOWL),

        // Evening snack
        Meal("s_fruit", MealSlot.SNACK, bi("Fruit & Date Plate", "پھل اور کھجور"), bi("An apple or guava with two dates.", "ایک سیب یا امرود، دو کھجوروں کے ساتھ۔"), bi("1 plate", "1 پلیٹ"), 170, 2, 42, 1, emptySet(), true, art = MealArt.FRUIT),
        Meal("s_roastedChana", MealSlot.SNACK, bi("Roasted Chana", "بھنے چنے"), bi("Dry roasted chickpeas with a little chaat masala.", "خشک بھنے چنے، تھوڑے چاٹ مصالحے کے ساتھ۔"), bi("1 small bowl (50 g)", "1 چھوٹی پیالی (50 گرام)"), 190, 10, 30, 3, emptySet(), true, art = MealArt.ROASTED_CHANA),
        Meal("s_yogurt", MealSlot.SNACK, bi("Yogurt with Cucumber", "دہی اور کھیرا"), bi("Cool plain yogurt with chopped cucumber and a pinch of salt.", "ٹھنڈا سادہ دہی، کٹے کھیرے اور چٹکی بھر نمک کے ساتھ۔"), bi("1 bowl (200 g)", "1 پیالی (200 گرام)"), 130, 9, 12, 5, setOf("dairy"), true, art = MealArt.YOGURT_BOWL),
        Meal("s_nuts", MealSlot.SNACK, bi("Almonds & Walnuts", "بادام اور اخروٹ"), bi("A small handful of mixed unsalted nuts.", "مکس بے نمک گری کا ایک چھوٹا مٹھی بھر۔"), bi("1 handful (30 g)", "1 مٹھی (30 گرام)"), 190, 6, 7, 16, setOf("nuts"), true, art = MealArt.NUTS),
        Meal("s_eggToast", MealSlot.SNACK, bi("Boiled Egg Toast", "ابلے انڈے کی ٹوسٹ"), bi("One boiled egg on a slice of whole-wheat bread.", "ایک ابلے انڈے کے ساتھ چکی کی روٹی کا ایک سلائس۔"), bi("1 egg + 1 slice", "1 انڈا + 1 سلائس"), 200, 13, 18, 9, setOf("eggs", "gluten"), true, art = MealArt.EGG_TOAST),
        Meal("s_lassi", MealSlot.SNACK, bi("Salted Lassi", "نمکین لسی"), bi("Thin salted lassi made with fresh yogurt.", "تازہ دہی سے بنی پتلی نمکین لسی۔"), bi("1 glass (250 ml)", "1 گلاس (250 ملی لیٹر)"), 140, 7, 12, 6, setOf("dairy"), true, art = MealArt.MILK),

        // Dinner
        Meal("d_chickenKarahi", MealSlot.DINNER, bi("Chicken Karahi with Roti", "چکن کڑاہی اور روٹی"), bi("Tomato-based chicken karahi cooked with little oil, served with one roti.", "ٹماٹر والی چکن کڑاہی کم تیل میں، ایک روٹی کے ساتھ۔"), bi("1 bowl + 1 roti", "1 پیالی + 1 روٹی"), 520, 38, 44, 22, setOf("gluten"), false, art = MealArt.CHICKEN_ROTI),
        Meal("d_dalRoti", MealSlot.DINNER, bi("Daal with Roti", "دال اور روٹی"), bi("Simple home daal with one roti and a little salad.", "گھر کی سادہ دال، ایک روٹی اور تھوڑے سلاد کے ساتھ۔"), bi("1 bowl + 1 roti", "1 پیالی + 1 روٹی"), 380, 15, 60, 9, setOf("gluten"), true, art = MealArt.ROTI),
        Meal("d_vegCurryRice", MealSlot.DINNER, bi("Vegetable Curry with Rice", "سبزی کا سالن اور چاول"), bi("Seasonal vegetables in a light curry with one cup of rice.", "موسمی سبزیوں کا ہلکا سالن اور ایک کپ چاول۔"), bi("1 bowl + 1 cup rice", "1 پیالی + 1 کپ چاول"), 370, 10, 66, 9, emptySet(), true, art = MealArt.VEG_CURRY),
        Meal("d_fishVeg", MealSlot.DINNER, bi("Baked Fish with Vegetables", "بیکڈ مچھلی اور سبزیاں"), bi("Fish fillet baked with lemon and herbs, with steamed or sautéed vegetables.", "لیموں اور ہربس کے ساتھ بیک کی ہوئی مچھلی، بھاپ والی یا ہلکی فرائی سبزیوں کے ساتھ۔"), bi("1 fillet + 1 cup vegetables", "1 فِلٹ + 1 کپ سبزیاں"), 350, 34, 22, 14, setOf("fish"), false, fish = true, art = MealArt.FISH_RICE),
        Meal("d_chanaVeg", MealSlot.DINNER, bi("Chana & Vegetable Stir-fry", "چنا اور سبزی اسٹر فرائی"), bi("Chickpeas tossed with seasonal vegetables and mild spices.", "چنے، موسمی سبزیوں اور ہلکے مصالحوں کے ساتھ۔"), bi("1 bowl (250 g)", "1 پیالی (250 گرام)"), 300, 14, 45, 8, emptySet(), true, art = MealArt.VEGETABLE),
        Meal("d_eggBhurji", MealSlot.DINNER, bi("Egg Bhurji with Roti", "انڈا بھرجی اور روٹی"), bi("Two-egg bhurji with onion and tomato, served with one roti.", "پیاز ٹماٹر والی دو انڈوں کی بھرجی، ایک روٹی کے ساتھ۔"), bi("2 eggs + 1 roti", "2 انڈے + 1 روٹی"), 410, 20, 36, 20, setOf("eggs", "gluten"), true, art = MealArt.EGG_TOAST),
    )

    private val byId = all.associateBy { it.id }
    fun get(id: String): Meal? = byId[id]

    /** Meals that fit the user's food preferences, allergies and extra allergy text. */
    fun compatibleMeals(profile: UserProfile?, slot: MealSlot): List<Meal> {
        val src = all.filter { it.slot == slot }
        if (profile == null) return src
        val extra = profile.otherAllergies.lowercase()
        return src.filter { meal ->
            val noMeat = "vegetarian" in profile.foodPreferences
            val noRed = "no_red_meat" in profile.foodPreferences
            val prefOk = (!noMeat || meal.vegetarian) && (!noRed || !meal.redMeat)
            val allergyOk = meal.allergens.none { it in profile.allergies } &&
                !(extra.isNotBlank() && meal.allergens.any { extra.contains(it) })
            prefOk && allergyOk
        }.ifEmpty { src.filter { it.allergens.isEmpty() }.ifEmpty { src } }
    }

    /** Pick one suitable meal for a slot, varying by date and swap offset. */
    fun pick(profile: UserProfile?, slot: MealSlot, epochDay: Long, offset: Int): Meal {
        val list = compatibleMeals(profile, slot)
        val index = Math.floorMod(epochDay.toInt() + slot.ordinal * 2 + offset, list.size)
        return list[index]
    }
}
