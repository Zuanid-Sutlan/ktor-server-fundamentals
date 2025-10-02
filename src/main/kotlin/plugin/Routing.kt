package com.example.plugin

import io.ktor.server.application.*
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.clear
import io.ktor.server.sessions.sessions
import io.ktor.server.sessions.set
import kotlinx.serialization.Serializable

fun Application.configureRouting() {
    routing {

        firstTestRoute()

        pathAndQueryParameters()

        dynamicRouting()

        dynamicRoutingExample()

        nestedRouting()

//        basicAuthentication()
//        digestAuthentication()
//        bearerAuthentication()

        sessionAuthentication()

    }
}

fun Route.firstTestRoute() {
    get("/") {
        call.respondText("Hello World!")
    }
}
fun Route.pathAndQueryParameters() {
    get("/blogs/{id}") {
        // we can get the path parameter by the call variable and giving the same name as in path
        val id = call.pathParameters["id"]
        // we can get the query parameter by the call variable and giving the same name as in path
        val page = call.queryParameters["page"]
        // we can get multiple queries
        val sort = call.queryParameters["sort"]
        call.respondText("Blog post with id $id and page $page and sort $sort")
    }
}
fun Route.dynamicRouting() {
    // dynamic routing with regex
    get(Regex(".+/test")) {
        call.respondText("Test dynamic route")
    }
}
fun Route.dynamicRoutingExample() {
    // api/v1/user
    // api/v2/user
    // api/v3/user
//        get("/api/v{version}/user") {
//            val version = call.parameters["version"]
//            call.respondText("User route with version $version")
//        }
    // or using regex
    get(Regex("/api/(?<apiVersion>v[1-3])/users")) {
        val apiVersion = call.parameters["apiVersion"]
        call.respondText("User route with version $apiVersion")
    }
}
fun Route.nestedRouting() {
    // nested routing
    // account/user/id for creating
    // account/user/id for getting user
    // account/user/ for geeting all users

    route("/account") {
        route("/user") {
            get("{id}") {
                val id = call.parameters["id"]
                call.respondText("User with id $id")
            }
            post("{id}") {
                val id = call.parameters["id"]
                call.respondText("Create user with id $id")
            }
            get("/") {
                call.respondText("Get all users")
            }
        }

        route("/auth") {
            post("/login") {
                call.respondText("Login")
            }
            post("/logout") {
                call.respondText("Logout")
            }
            post("/register") {
                call.respondText("Register")
            }
        }
    }
}
fun Route.basicAuthentication() {
    authenticate("auth-basic") {
        get("/protected/route") {
            call.respondText("Hello from a protected route!")
        }
    }
}
fun Route.digestAuthentication() {
    authenticate("auth-digest") {
        get("/protected/route") {
            call.respondText("Hello from a protected route!")
        }
    }
}
fun Route.bearerAuthentication() {
    authenticate("bearer-auth") {

        get("/protected/route") {
            val user = call.principal<UserIdPrincipal>()?.name
            call.respondText("Hello from a protected route! user: $user")
        }
    }
}
fun Route.sessionAuthentication() {

    val userDb = mutableMapOf<String, String>()

    post("/signup") {
        val requestData = call.receive<AuthRequest>()
        if (userDb.containsKey(requestData.username)) {
            call.respondText("Username already exists")
        } else {
            userDb[requestData.username] = requestData.password
            call.sessions.set(UserSession(requestData.username))
            call.respondText("Signup successful")
        }
    }

    post("/login") {
        val requestData = call.receive<AuthRequest>()
        if (userDb.containsKey(requestData.username)) {
            if (userDb[requestData.username] == requestData.password) {
                call.sessions.set(UserSession(requestData.username))
                call.respondText("Login successful")
            } else {
                call.respondText("Incorrect password")
            }
        } else {
            call.respondText("User doesn't exist")
        }
    }

    post("/logout") {
        call.sessions.clear<UserSession>()
        call.respondText("Logout successful")
    }

    authenticate("session-auth"){
        get("/user") {
            val user = call.principal<UserSession>()?.username
            call.respondText("Hello from a protected route! user: $user")
        }
    }
}

@Serializable
data class AuthRequest(val username: String, val password: String)