package ru.fit231.lab3.web

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.Valid
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import ru.fit231.lab3.application.DishService
import ru.fit231.lab3.domain.Dish
import java.math.BigDecimal

data class DishRequest(
    @field:NotEmpty val name: String,
    @field:NotEmpty val description: String,
    @field:PositiveOrZero val price: BigDecimal,
    @param:JsonProperty("isAvailable") @field:NotNull val isAvailable: Boolean?
) {
    fun toDomain() = Dish(0, name, description, price, requireNotNull(isAvailable))
}

data class DishResponse(
    val id: Long,
    val name: String,
    val description: String,
    val price: BigDecimal,
    @get:JsonProperty("isAvailable") val isAvailable: Boolean
)

private fun Dish.toResponse() = DishResponse(id, name, description, price, isAvailable)

@RestController
@RequestMapping("/api/v1/dishes")
class DishController(private val service: DishService) {
    @GetMapping
    fun list(@RequestParam(required = false) namePart: String?) =
        service.list(namePart).map { it.toResponse() }

    @GetMapping("/{id}")
    fun find(@PathVariable id: Long): DishResponse =
        service.find(id)?.toResponse() ?: notFound(id)

    @PostMapping
    fun create(@Valid @RequestBody request: DishRequest): ResponseEntity<DishResponse> {
        val result = service.create(request.toDomain())
        val status = if (result.created) HttpStatus.CREATED else HttpStatus.OK
        return ResponseEntity.status(status).body(result.value.toResponse())
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: DishRequest): DishResponse =
        service.update(id, request.toDomain())?.toResponse() ?: notFound(id)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        if (!service.delete(id)) notFound(id)
    }

    private fun notFound(id: Long): Nothing =
        throw ResponseStatusException(HttpStatus.NOT_FOUND, "Dish with id=$id not found")
}
