package com.example.backend.repositories.impl

import org.jetbrains.exposed.exceptions.ExposedSQLException

private const val UNIQUE_VIOLATION_SQL_STATE = "23505"

internal fun ExposedSQLException.isUniqueViolation(): Boolean = sqlState == UNIQUE_VIOLATION_SQL_STATE
