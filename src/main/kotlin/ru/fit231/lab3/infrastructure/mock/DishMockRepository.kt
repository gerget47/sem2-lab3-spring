package ru.fit231.lab3.infrastructure.mock

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import ru.fit231.lab3.domain.Dish
import ru.fit231.lab3.domain.DishRepositoryPort
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@Repository
@Profile("mock")
class DishMockRepository : DishRepositoryPort {
    private val storage = ConcurrentHashMap<Long, Dish>()
    private val nextId = AtomicLong(1)

    override fun findAll(namePart: String?): List<Dish> =
        storage.values.filter { namePart == null || it.name.contains(namePart, ignoreCase = true) }.sortedBy { it.id }

    override fun findById(id: Long) = storage[id]

    override fun findByName(name: String) = storage.values.find { it.name == name }

    override fun create(dish: Dish): Dish {
        val saved = dish.copy(id = nextId.getAndIncrement())
        storage[saved.id] = saved
        return saved
    }

    override fun update(dish: Dish) = storage.replace(dish.id, dish)?.let { dish }

    override fun delete(id: Long) = storage.remove(id) != null
}
