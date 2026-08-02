package com.adamos.aidesigner.model

enum class Gender(val displayName: String) {
    FEMALE("Female"),
    MALE("Male"),
    UNISEX("Unisex")
}

enum class BodyShape(val displayName: String, val promptDescription: String) {
    SLIM("Slim", "slim and slender"),
    ATHLETIC("Athletic", "athletic and toned"),
    AVERAGE("Average", "average build"),
    CURVY("Curvy", "curvy and hourglass"),
    PLUS_SIZE("Plus Size", "plus size and full-figured"),
    MUSCULAR("Muscular", "muscular and broad-shouldered")
}

data class ModelCriteria(
    val gender: Gender = Gender.FEMALE,
    val bodyShape: BodyShape = BodyShape.AVERAGE,
    val weightDescription: String = "" // e.g., "70kg", "Size L"
)
