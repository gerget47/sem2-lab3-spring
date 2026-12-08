package ru.fit231.lab3.application

import org.springframework.stereotype.Service
import ru.fit231.lab3.domain.Dish
import ru.fit231.lab3.domain.DishRepositoryPort

@Service
class DishService(private val repository: DishRepositoryPort) {
    fun list(namePart: String?) = repository.findAll(namePart)

    fun find(id: Long) = repository.findById(id)

    @Synchronized
    fun create(dish: Dish): CreateResult<Dish> {
        val existing = repository.findByName(dish.name)
        if (existing != null) return CreateResult(existing, created = false)
        return CreateResult(repository.create(dish), created = true)
    }

    @Synchronized
    fun update(id: Long, dish: Dish): Dish? {
        if (repository.findById(id) == null) return null
        val existing = repository.findByName(dish.name)
        if (existing != null && existing.id != id) {
            throw DuplicateKeyException("Dish with this name already exists")
        }
        return repository.update(dish.copy(id = id))
    }

    @Synchronized
    fun delete(id: Long) = repository.delete(id)
}
