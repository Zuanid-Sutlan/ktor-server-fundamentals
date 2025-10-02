package com.example.plugin

import com.sun.security.auth.UserPrincipal
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.digest
import java.security.MessageDigest

const val REALM = "Access Protected Routes"

// username:Realm:password
val userTable: Map<String, ByteArray> = mapOf(
    "admin" to getMD5Digest("admin:$REALM:password"),
    "guest" to getMD5Digest("guest:$REALM:guest")
)

fun getMD5Digest(str: String): ByteArray {
    val md = MessageDigest.getInstance("MD5")
    return md.digest(str.toByteArray())
}

fun Application.configureDigestAuthentication() {

    install(Authentication) {
        digest("auth-digest") {
            realm = REALM

            digestProvider { userName, realm ->
                userTable[userName]
            }

            validate { credentials ->
                if (credentials.userName.isNotBlank()){
                    UserPrincipal(credentials.userName)
                }else{
                    null
                }
            }

        }
    }
}