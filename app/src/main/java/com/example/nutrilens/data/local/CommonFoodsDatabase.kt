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
 * Built-in nutrition reference with 110+ Indian & global foods so Manual mode
 * works instantaneously offline without hitting Gemini rate limits.
 */
object CommonFoodsDatabase {
    val items: List<CommonFood> = listOf(
        // Rice, Breads & South Indian
        CommonFood("Cooked Basmati Rice", 150.0, 130.0, 2.7, 28.0, 0.3, 0.4, "Indian"),
        CommonFood("Cooked Brown Rice", 150.0, 112.0, 2.6, 23.5, 0.9, 1.8, "Indian"),
        CommonFood("Jeera Rice", 160.0, 158.0, 2.9, 27.5, 3.8, 0.6, "Indian"),
        CommonFood("Lemon Rice", 180.0, 162.0, 3.2, 26.8, 4.6, 1.2, "South Indian"),
        CommonFood("Curd Rice", 200.0, 118.0, 3.6, 18.5, 3.1, 0.5, "South Indian"),
        CommonFood("Chapati / Roti (whole wheat)", 40.0, 297.0, 9.6, 55.8, 3.7, 9.2, "Indian"),
        CommonFood("Phulka (no oil)", 35.0, 264.0, 9.2, 54.0, 1.4, 9.0, "Indian"),
        CommonFood("Plain Naan", 75.0, 291.0, 8.7, 50.4, 5.8, 2.2, "Indian"),
        CommonFood("Butter Naan", 85.0, 326.0, 8.4, 48.0, 10.6, 2.1, "Indian"),
        CommonFood("Garlic Naan", 85.0, 332.0, 8.6, 48.5, 11.2, 2.2, "Indian"),
        CommonFood("Aloo Paratha", 120.0, 248.0, 5.6, 36.2, 8.9, 3.8, "Indian"),
        CommonFood("Paneer Paratha", 130.0, 274.0, 9.8, 30.2, 12.4, 3.1, "Indian"),
        CommonFood("Idli (steamed)", 80.0, 132.0, 4.1, 27.6, 0.4, 1.5, "South Indian"),
        CommonFood("Plain Dosa", 100.0, 165.0, 3.8, 28.4, 3.6, 1.8, "South Indian"),
        CommonFood("Masala Dosa", 150.0, 168.0, 3.9, 26.5, 5.2, 2.4, "South Indian"),
        CommonFood("Rava Dosa", 110.0, 192.0, 4.0, 29.0, 6.4, 1.6, "South Indian"),
        CommonFood("Onion Uttapam", 140.0, 162.0, 4.2, 26.8, 4.1, 2.2, "South Indian"),
        CommonFood("Medu Vada", 60.0, 286.0, 8.4, 31.2, 14.0, 3.5, "South Indian"),
        CommonFood("Ven Pongal", 180.0, 152.0, 4.4, 21.0, 5.6, 1.8, "South Indian"),
        CommonFood("Poha", 150.0, 138.0, 3.1, 24.0, 3.3, 2.1, "Indian"),
        CommonFood("Upma", 150.0, 136.0, 3.5, 22.4, 3.6, 2.3, "Indian"),
        CommonFood("Pesarattu (Moong Dosa)", 110.0, 148.0, 7.6, 22.0, 3.2, 4.2, "South Indian"),
        CommonFood("Sambar", 150.0, 62.0, 3.1, 9.2, 1.4, 2.6, "South Indian"),
        CommonFood("Rasam", 150.0, 28.0, 1.0, 4.6, 0.6, 1.0, "South Indian"),

        // Indian Curries, Dals & Biryanis
        CommonFood("Dal Tadka", 180.0, 118.0, 6.2, 14.5, 4.1, 4.5, "Indian"),
        CommonFood("Dal Makhani", 180.0, 154.0, 5.8, 14.8, 8.2, 4.1, "Indian"),
        CommonFood("Chole (Chickpea Curry)", 180.0, 142.0, 6.8, 18.2, 4.8, 5.6, "Indian"),
        CommonFood("Rajma Masala", 180.0, 127.0, 6.1, 17.8, 3.5, 5.9, "Indian"),
        CommonFood("Moong Dal Khichdi", 220.0, 114.0, 4.5, 18.6, 2.3, 2.8, "Indian"),
        CommonFood("Paneer Butter Masala", 200.0, 212.0, 8.9, 9.4, 15.6, 1.5, "Indian"),
        CommonFood("Palak Paneer", 200.0, 156.0, 9.2, 6.2, 10.8, 2.4, "Indian"),
        CommonFood("Kadai Paneer", 180.0, 198.0, 9.4, 8.1, 14.2, 1.8, "Indian"),
        CommonFood("Paneer Tikka (grilled)", 150.0, 246.0, 15.8, 4.8, 18.2, 0.9, "Indian"),
        CommonFood("Aloo Gobi", 160.0, 104.0, 2.6, 13.8, 4.2, 3.2, "Indian"),
        CommonFood("Bhindi Masala", 150.0, 108.0, 2.4, 10.2, 6.4, 3.8, "Indian"),
        CommonFood("Chicken Biryani", 250.0, 168.0, 9.8, 19.5, 5.6, 1.4, "Indian"),
        CommonFood("Mutton Biryani", 250.0, 196.0, 10.4, 18.2, 8.8, 1.2, "Indian"),
        CommonFood("Veg Biryani", 240.0, 142.0, 3.6, 22.8, 4.1, 2.3, "Indian"),
        CommonFood("Egg Biryani", 250.0, 164.0, 7.8, 19.4, 6.0, 1.3, "Indian"),
        CommonFood("Butter Chicken", 200.0, 195.0, 14.2, 5.8, 12.8, 1.1, "Indian"),
        CommonFood("Chicken Curry (home style)", 200.0, 162.0, 15.6, 5.2, 8.8, 1.0, "Indian"),
        CommonFood("Chicken Tikka (grilled)", 150.0, 178.0, 24.5, 3.2, 7.4, 0.6, "Indian"),
        CommonFood("Tandoori Chicken", 180.0, 172.0, 23.0, 2.5, 7.8, 0.5, "Indian"),
        CommonFood("Chicken 65", 140.0, 248.0, 18.4, 11.2, 14.5, 0.8, "Indian"),
        CommonFood("Fish Curry", 180.0, 144.0, 14.8, 4.5, 7.4, 0.8, "Indian"),
        CommonFood("Prawn Masala", 160.0, 152.0, 17.6, 5.2, 6.8, 0.9, "Indian"),
        CommonFood("Egg Curry", 180.0, 146.0, 8.8, 5.4, 10.0, 1.0, "Indian"),
        CommonFood("Raita (Cucumber Dahi)", 120.0, 56.0, 2.9, 4.8, 2.7, 0.6, "Indian"),

        // Street Food & Indian Snacks
        CommonFood("Samosa", 80.0, 262.0, 4.9, 30.8, 13.4, 2.6, "Snacks"),
        CommonFood("Vada Pav", 120.0, 242.0, 5.4, 34.0, 9.5, 2.8, "Snacks"),
        CommonFood("Pav Bhaji", 260.0, 158.0, 4.1, 20.6, 6.5, 3.2, "Snacks"),
        CommonFood("Dhokla (Khaman)", 100.0, 152.0, 5.8, 24.2, 3.4, 2.4, "Snacks"),
        CommonFood("Pani Puri (6 pcs)", 120.0, 176.0, 3.8, 28.5, 5.2, 2.6, "Snacks"),
        CommonFood("Bhel Puri", 130.0, 168.0, 4.2, 26.8, 4.9, 3.1, "Snacks"),
        CommonFood("Onion Pakora", 80.0, 284.0, 6.2, 28.0, 16.4, 3.2, "Snacks"),
        CommonFood("Roasted Makhana (Fox Nuts)", 30.0, 347.0, 9.7, 76.9, 0.4, 14.5, "Snacks"),
        CommonFood("Roasted Peanuts", 30.0, 585.0, 25.8, 16.1, 49.2, 8.4, "Snacks"),

        // Eggs, Meat, Seafood & Plant Protein
        CommonFood("Boiled Egg", 50.0, 155.0, 12.6, 1.1, 10.6, 0.0, "Protein"),
        CommonFood("Egg White (boiled)", 35.0, 52.0, 10.9, 0.7, 0.2, 0.0, "Protein"),
        CommonFood("Scrambled Eggs", 100.0, 149.0, 10.0, 1.6, 11.0, 0.0, "Protein"),
        CommonFood("Masala Omelette (2 eggs)", 110.0, 168.0, 11.2, 2.8, 12.4, 0.5, "Protein"),
        CommonFood("Grilled Chicken Breast", 150.0, 165.0, 31.0, 0.0, 3.6, 0.0, "Protein"),
        CommonFood("Chicken Thigh (cooked)", 140.0, 209.0, 26.0, 0.0, 10.9, 0.0, "Protein"),
        CommonFood("Roast / Grilled Chicken", 150.0, 190.0, 27.3, 0.0, 8.2, 0.0, "Protein"),
        CommonFood("Salmon Fillet (cooked)", 140.0, 208.0, 20.4, 0.0, 13.4, 0.0, "Protein"),
        CommonFood("Canned Tuna (in water)", 100.0, 116.0, 25.5, 0.0, 0.8, 0.0, "Protein"),
        CommonFood("Paneer (fresh cottage cheese)", 100.0, 265.0, 18.3, 1.2, 20.8, 0.0, "Protein"),
        CommonFood("Firm Tofu", 120.0, 144.0, 15.8, 2.8, 8.7, 2.3, "Protein"),
        CommonFood("Soya Chunks (boiled)", 100.0, 118.0, 17.5, 11.0, 0.3, 4.3, "Protein"),
        CommonFood("Whey Protein Scoop", 30.0, 400.0, 80.0, 10.0, 4.0, 0.0, "Protein"),

        // Breakfast, Dairy & Oats
        CommonFood("Oats (cooked with water)", 200.0, 71.0, 2.5, 12.0, 1.5, 1.7, "Breakfast"),
        CommonFood("Rolled Oats (dry)", 50.0, 389.0, 16.9, 66.3, 6.9, 10.6, "Breakfast"),
        CommonFood("Greek Yogurt (plain)", 170.0, 59.0, 10.2, 3.6, 0.4, 0.0, "Dairy"),
        CommonFood("Curd / Plain Dahi", 150.0, 61.0, 3.5, 4.7, 3.3, 0.0, "Dairy"),
        CommonFood("Milk (whole)", 240.0, 61.0, 3.2, 4.8, 3.3, 0.0, "Dairy"),
        CommonFood("Milk (toned / low-fat)", 240.0, 46.0, 3.3, 4.9, 1.5, 0.0, "Dairy"),
        CommonFood("Cheddar Cheese", 30.0, 403.0, 24.9, 1.3, 33.1, 0.0, "Dairy"),
        CommonFood("Whole Wheat Bread", 35.0, 247.0, 13.0, 41.0, 3.4, 7.0, "Breakfast"),
        CommonFood("White Bread", 35.0, 265.0, 9.0, 49.0, 3.2, 2.7, "Breakfast"),
        CommonFood("Peanut Butter", 32.0, 588.0, 25.1, 20.0, 50.4, 6.0, "Healthy Fat"),
        CommonFood("Honey", 20.0, 304.0, 0.3, 82.4, 0.0, 0.2, "Breakfast"),

        // Fruits & Vegetables
        CommonFood("Banana", 118.0, 89.0, 1.1, 22.8, 0.3, 2.6, "Fruit"),
        CommonFood("Apple", 182.0, 52.0, 0.3, 13.8, 0.2, 2.4, "Fruit"),
        CommonFood("Mango", 150.0, 60.0, 0.8, 15.0, 0.4, 1.6, "Fruit"),
        CommonFood("Papaya", 150.0, 43.0, 0.5, 10.8, 0.3, 1.7, "Fruit"),
        CommonFood("Watermelon", 200.0, 30.0, 0.6, 7.6, 0.2, 0.4, "Fruit"),
        CommonFood("Orange", 140.0, 47.0, 0.9, 11.8, 0.1, 2.4, "Fruit"),
        CommonFood("Pomegranate Seeds", 100.0, 83.0, 1.7, 18.7, 1.2, 4.0, "Fruit"),
        CommonFood("Dates (Medjool)", 40.0, 277.0, 1.8, 75.0, 0.2, 6.7, "Fruit"),
        CommonFood("Avocado", 100.0, 160.0, 2.0, 8.5, 14.7, 6.7, "Healthy Fat"),
        CommonFood("Sweet Potato (boiled)", 150.0, 76.0, 1.4, 17.7, 0.1, 2.5, "Vegetable"),
        CommonFood("Boiled Potato", 150.0, 87.0, 1.9, 20.1, 0.1, 1.8, "Vegetable"),
        CommonFood("Mixed Green Salad (no dressing)", 120.0, 20.0, 1.4, 3.6, 0.2, 2.0, "Vegetable"),

        // Nuts & Seeds
        CommonFood("Almonds", 28.0, 579.0, 21.2, 21.6, 49.9, 12.5, "Snacks"),
        CommonFood("Walnuts", 28.0, 654.0, 15.2, 13.7, 65.2, 6.7, "Snacks"),
        CommonFood("Cashews", 28.0, 553.0, 18.2, 30.2, 43.8, 3.3, "Snacks"),
        CommonFood("Chia Seeds", 15.0, 486.0, 16.5, 42.1, 30.7, 34.4, "Healthy Fat"),

        // Global, Fast Food & Meals
        CommonFood("Pasta (cooked)", 180.0, 131.0, 5.0, 25.0, 1.1, 1.8, "International"),
        CommonFood("Cheese Pizza (1 slice ~110g)", 110.0, 266.0, 11.4, 33.3, 9.7, 2.3, "Fast Food"),
        CommonFood("Chicken Burger", 180.0, 245.0, 14.2, 24.5, 10.1, 1.5, "Fast Food"),
        CommonFood("French Fries", 110.0, 312.0, 3.4, 41.4, 14.7, 3.8, "Fast Food"),
        CommonFood("Grilled Chicken Sandwich", 180.0, 205.0, 15.5, 22.8, 5.6, 2.4, "Fast Food"),
        CommonFood("Fried Rice (veg)", 200.0, 163.0, 3.5, 26.8, 4.6, 1.6, "International"),
        CommonFood("Chicken Fried Rice", 220.0, 178.0, 8.8, 22.4, 5.8, 1.4, "International"),
        CommonFood("Veg Hakka Noodles", 200.0, 158.0, 4.0, 25.4, 4.4, 2.1, "International"),

        // Drinks & Indian Sweets
        CommonFood("Masala Chai (with milk & sugar)", 150.0, 54.0, 1.6, 8.2, 1.6, 0.0, "Beverage"),
        CommonFood("Black Coffee / Americano", 200.0, 2.0, 0.1, 0.0, 0.0, 0.0, "Beverage"),
        CommonFood("Filter Coffee (with milk)", 150.0, 58.0, 1.9, 7.6, 2.1, 0.0, "Beverage"),
        CommonFood("Sweet Lassi", 250.0, 84.0, 2.6, 12.8, 2.4, 0.0, "Beverage"),
        CommonFood("Buttermilk / Chaas (unsweetened)", 250.0, 22.0, 1.4, 2.2, 0.8, 0.0, "Beverage"),
        CommonFood("Coconut Water", 250.0, 19.0, 0.7, 3.7, 0.2, 1.1, "Beverage"),
        CommonFood("Gulab Jamun", 50.0, 323.0, 4.2, 48.5, 12.6, 0.8, "Sweets"),
        CommonFood("Besan Laddu", 40.0, 442.0, 9.2, 54.0, 21.2, 3.4, "Sweets"),
        CommonFood("Dark Chocolate (70%+)", 25.0, 598.0, 7.8, 45.9, 42.6, 10.9, "Sweets")
    )

    fun search(query: String): List<CommonFood> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }
}
