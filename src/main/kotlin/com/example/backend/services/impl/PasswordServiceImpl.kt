package com.example.backend.services.impl

import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.backend.services.PasswordService

class PasswordServiceImpl(private val cost: Int = DEFAULT_COST) : PasswordService {

    override fun hash(plainPassword: String): String =
        BCrypt.withDefaults().hashToString(cost, plainPassword.toCharArray())

    override fun verify(plainPassword: String, passwordHash: String): Boolean =
        BCrypt.verifyer().verify(plainPassword.toCharArray(), passwordHash).verified

    private companion object {
        const val DEFAULT_COST = 12
    }
}
