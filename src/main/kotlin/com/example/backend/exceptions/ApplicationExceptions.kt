package com.example.backend.exceptions

open class ApplicationException(message: String) : RuntimeException(message)

class ValidationException(message: String) : ApplicationException(message)

class ResourceNotFoundException(message: String) : ApplicationException(message)
