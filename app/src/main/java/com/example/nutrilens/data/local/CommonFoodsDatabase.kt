package com.example.nutrilens.data.local

data class CommonFood(
    val name: String,
    val defaultServingG: Double,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double,
    val category: String
)

/**
 * Built-in nutrition reference for common Indian & international foods so Manual mode
 * works instantly even offline.
 */
object CommonFoodsDatabase {
    val items: List<CommonFood> = listOf(
        // Indian staples
        CommonFood("Cooked Basmati Rice", 150.0, 130.0, 2.7, 28.0, 0.3, 0.4, "Indian"),
        CommonFood("Chapati / Roti (whole wheat)", 40.0, 297.0, 9.6, 55.8, 3.7, 9.2, "Indian"),
        CommonFood("Dal Tadka", 180.0, 118.0, 6.2, 14.5, 4.1, 4.5, "Indian"),
        CommonFood("Paneer Butter Masala", 200.0, 212.0, 8.9, 9.4, 15.6, 1.5, "Indian"),
        CommonFood("Chicken Biryani", 250.0, 168.0, 9.8, 19.5, 5.6, 1.4, "Indian"),
        CommonFood("Butter Chicken", 200.0, 195.0, 14.2, 5.8, 12.8, 1.1, "Indian"),
        CommonFood("Idli (steamed)", 80.0, 132.0, 4.1, 27.6, 0.4, 1.5, "Indian"),
        CommonFood("Masala Dosa", 150.0, 168.0, 3.9, 26.5, 5.2, 2.4, "Indian"),
        CommonFood("Poha", 150.0, 138.0, 3.1, 24.0, 3.3, 2.1, "Indian"),
        CommonFood("Chole (Chickpea Curry)", 180.0, 142.0, 6.8, 18.2, 4.8, 5.6, "Indian"),
        CommonFood("Rajma Masala", 180.0, 127.0, 6.1, 17.8, 3.5, 5.9, "Indian"),
        CommonFood("Curd / Plain Dahi", 150.0, 61.0, 3.5, 4.7, 3.3, 0.0, "Indian"),
        CommonFood("Aloo Paratha", 120.0, 248.0, 5.6, 36.2, 8.9, 3.8, "Indian"),
        CommonFood("Samosa", 80.0, 262.0, 4.9, 30.8, 13.4, 2.6, "Indian"),
        CommonFood("Upma", 150.0, 136.0, 3.5, 22.4, 3.6, 2.3, "Indian"),
        // International & Everyday
        CommonFood("Boiled Egg", 50.0, 155.0, 12.6, 1.1, 10.6, 0.0, "Protein"),
        CommonFood("Scrambled Eggs", 100.0, 149.0, 10.0, 1.6, 11.0, 0.0, "Protein"),
        CommonFood("Grilled Chicken Breast", 150.0, 165.0, 31.0, 0.0, 3.6, 0.0, "Protein"),
        CommonFood("Salmon Fillet (cooked)", 140.0, 208.0, 20.4, 0.0, 13.4, 0.0, "Protein"),
        CommonFood("Greek Yogurt (plain)", 170.0, 59.0, 10.2, 3.6, 0.4, 0.0, "Dairy"),
        CommonFood("Oats (cooked with water)", 200.0, 71.0, 2.5, 12.0, 1.5, 1.7, "Breakfast"),
        CommonFood("Whole Wheat Bread", 35.0, 247.0, 13.0, 41.0, 3.4, 7.0, "Breakfast"),
        CommonFood("Banana", 118.0, 89.0, 1.1, 22.8, 0.3, 2.6, "Fruit"),
        CommonFood("Apple", 182.0, 52.0, 0.3, 13.8, 0.2, 2.4, "Fruit"),
        CommonFood("Avocado", 100.0, 160.0, 2.0, 8.5, 14.7, 6.7, "Healthy Fat"),
        CommonFood("Almonds", 28.0, 579.0, 21.2, 21.6, 49.9, 12.5, "Snacks"),
        CommonFood("Peanut Butter", 32.0, 588.0, 25.1, 20.0, 50.4, 6.0, "Healthy Fat"),
        CommonFood("Whey Protein Scoop", 30.0, 400.0, 80.0, 10.0, 4.0, 0.0, "Protein"),
        CommonFood("Milk (whole)", 240.0, 61.0, 3.2, 4.8, 3.3, 0.0, "Dairy"),
        CommonFood("Pasta (cooked)", 180.0, 131.0, 5.0, 25.0, 1.1, 1.8, "International")
    )

    fun search(query: String): List<CommonFood> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }
}
