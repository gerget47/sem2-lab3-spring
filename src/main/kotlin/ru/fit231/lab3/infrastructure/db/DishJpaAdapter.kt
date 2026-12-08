package ru.fit231.lab3.infrastructure.db

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.context.annotation.Profile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.fit231.lab3.domain.Dish
import ru.fit231.lab3.domain.DishRepositoryPort
import java.math.BigDecimal

@Entity
@Table(name = "dishes")
class DishEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var name: String = "",
    @Column(nullable = false, length = 4000)
    var description: String = "",
    @Column(nullable = false, columnDefinition = "DECFLOAT")
    var price: BigDecimal = BigDecimal.ZERO,
    @Column(nullable = false)
    var isAvailable: Boolean = true
) {
    fun toDomain() = Dish(requireNotNull(id), name, description, price, isAvailable)
}

interface DishJpaRepository : JpaRepository<DishEntity, Long> {
    fun findAllByOrderByIdAsc(): List<DishEntity>
    fun findByName(name: String): DishEntity?

    @Query("select d from DishEntity d where locate(lower(:namePart), lower(d.name)) > 0 order by d.id")
    fun findByNamePart(namePart: String): List<DishEntity>
}

@Repository
@Profile("db")
class DishJpaAdapter(private val repository: DishJpaRepository) : DishRepositoryPort {
    override fun findAll(namePart: String?): List<Dish> =
        (if (namePart.isNullOrEmpty()) repository.findAllByOrderByIdAsc() else repository.findByNamePart(namePart))
            .map { it.toDomain() }

    override fun findById(id: Long) = repository.findById(id).orElse(null)?.toDomain()

    override fun findByName(name: String) = repository.findByName(name)?.toDomain()

    override fun create(dish: Dish): Dish =
        repository.save(DishEntity(name = dish.name, description = dish.description, price = dish.price, isAvailable = dish.isAvailable)).toDomain()

    @Transactional
    override fun update(dish: Dish): Dish? {
        val entity = repository.findById(dish.id).orElse(null) ?: return null
        entity.name = dish.name
        entity.description = dish.description
        entity.price = dish.price
        entity.isAvailable = dish.isAvailable
        return entity.toDomain()
    }

    @Transactional
    override fun delete(id: Long): Boolean {
        val entity = repository.findById(id).orElse(null) ?: return false
        repository.delete(entity)
        return true
    }
}
