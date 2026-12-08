package ru.fit231.lab3.application

data class CreateResult<T>(val value: T, val created: Boolean)

class DuplicateKeyException(message: String) : RuntimeException(message)
