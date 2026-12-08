package ru.fit231.lab3.infrastructure.mock

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import ru.fit231.lab3.domain.User
import ru.fit231.lab3.domain.UserRepositoryPort
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@Repository
@Profile("mock")
class UserMockRepository : UserRepositoryPort {
    private val storage = ConcurrentHashMap<Long, User>()
    private val nextId = AtomicLong(1)

    override fun findAll(): List<User> =
        storage.values.sortedBy { it.id }

    override fun findById(id: Long) = storage[id]

    override fun findByEmail(email: String) = storage.values.find { it.email == email }

    override fun create(user: User): User {
        val saved = user.copy(id = nextId.getAndIncrement())
        storage[saved.id] = saved
        return saved
    }

    override fun update(user: User) = storage.replace(user.id, user)?.let { user }

    override fun delete(id: Long) = storage.remove(id) != null
}
