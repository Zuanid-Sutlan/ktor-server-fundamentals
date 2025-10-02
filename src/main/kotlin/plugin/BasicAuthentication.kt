package com.example.plugin

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserHashedTableAuth
import io.ktor.server.auth.basic
import io.ktor.util.getDigestFunction

fun Application.configureBasicAuthentication() {

    val hashedUserTable = createHashedUserTable()

    install(Authentication) {
        basic("auth-basic") {
            validate { credentials ->
//                val username = credentials.name
//                val password = credentials.password
//                if (username == "admin" && password == "password") {
//                    UserIdPrincipal(username)
//                } else {
//                    null
//                }
                hashedUserTable.authenticate(credentials)
            }
        }
    }
}

fun createHashedUserTable(): UserHashedTableAuth {

    val digester = getDigestFunction("SHA-256") { "ktor${it.length}" }


    return UserHashedTableAuth(
        digester = digester,
        table = mapOf(
            "admin" to digester("password"),
            "guest" to digester("guest")
        )
    )
}