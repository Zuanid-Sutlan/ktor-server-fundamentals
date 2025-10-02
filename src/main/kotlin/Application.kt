package com.example

import com.example.plugin.configureResources
import com.example.plugin.configureRouting
import com.example.plugin.configureSerialization
import com.example.plugin.configureBasicAuthentication
import com.example.plugin.configureBearerAuthentication
import com.example.plugin.configureDigestAuthentication
import com.example.plugin.configureSessionAuthentication
import com.example.plugin.configureSessions
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureResources()
    configureSerialization()


//    configureBasicAuthentication()
//    configureDigestAuthentication()
//    configureBearerAuthentication()

    configureSessions()
    configureSessionAuthentication()

    configureRouting()

}
