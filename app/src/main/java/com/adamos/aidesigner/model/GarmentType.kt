package com.adamos.aidesigner.model

enum class GarmentType(
    val displayName: String,
    val promptKeyword: String,
    val iconResId: Int = com.adamos.aidesigner.R.drawable.ic_shirt, // set your drawable icons
    val description: String
) {
    SHIRT(
        displayName = "Shirt",
        promptKeyword = "dress shirt, button-up shirt",
        description = "Classic button-up shirt"
    ),
    T_SHIRT(
        displayName = "T-Shirt",
        promptKeyword = "casual t-shirt, crew neck t-shirt",
        description = "Casual crew neck t-shirt"
    ),
    JACKET(
        displayName = "Jacket",
        promptKeyword = "fashion jacket, tailored jacket",
        description = "Tailored fashion jacket"
    ),
    BLOUSE(
        displayName = "Blouse",
        promptKeyword = "elegant blouse, women's blouse",
        description = "Elegant women's blouse"
    ),
    TROUSERS(
        displayName = "Trousers",
        promptKeyword = "full-length tailored trousers, high-waisted dress pants",
        description = "Tailored dress trousers"
    ),
    SKIRT(
        displayName = "Skirt",
        promptKeyword = "a-line skirt, fashion skirt",
        description = "Fashionable skirt"
    ),
    DRESS(
        displayName = "Dress",
        promptKeyword = "elegant dress, fashion dress",
        description = "Elegant fashion dress"
    ),
    COAT(
        displayName = "Coat",
        promptKeyword = "overcoat, long coat, winter coat",
        description = "Long overcoat"
    ),
    HOODIE(
        displayName = "Hoodie",
        promptKeyword = "hooded sweatshirt, hoodie",
        description = "Casual hoodie"
    ),
    VEST(
        displayName = "Vest",
        promptKeyword = "fashion vest, waistcoat",
        description = "Stylish vest/waistcoat"
    ),
    SUIT(
        displayName = "Full Suit",
        promptKeyword = "tailored suit, business suit with jacket and trousers",
        description = "Complete tailored suit"
    ),
    GOWN(
        displayName = "Evening Gown",
        promptKeyword = "evening gown, formal dress, floor-length gown",
        description = "Formal evening gown"
    );

    companion object {
        fun getAll() = entries.toList()
    }
}