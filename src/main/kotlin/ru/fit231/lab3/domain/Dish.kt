package ru.fit231.lab3.domain

import java.math.BigDecimal

data class Dish(
    val id: Long,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val isAvailable: Boolean
)

interface DishRepositoryPort {
    fun findAll(namePart: String?): List<Dish>
    fun findById(id: Long): Dish?
    fun findByName(name: String): Dish?
    fun create(dish: Dish): Dish
    fun update(dish: Dish): Dish?
    fun delete(id: Long): Boolean
}
