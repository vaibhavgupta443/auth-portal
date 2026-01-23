package com.authportal.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
class AuthControllerTest {

    @Test
    void testSignup_Success() {
        String uniqueEmail = "test" + System.currentTimeMillis() + "@example.com";

        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + uniqueEmail + "\",\"password\":\"SecurePass123!\"}")
                .when()
                .post("/api/auth/signup")
                .then()
                .statusCode(201)
                .body("status", equalTo("success"))
                .body("data.user.email", equalTo(uniqueEmail))
                .body("data.user.isVerified", equalTo(false))
                .body("data.verificationToken", notNullValue());
    }

    @Test
    void testSignup_EmailAlreadyExists() {
        String email = "duplicate@example.com";

        // First signup
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"Password123!\"}")
                .when()
                .post("/api/auth/signup");

        // Duplicate signup
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"" + email + "\",\"password\":\"Password123!\"}")
                .when()
                .post("/api/auth/signup")
                .then()
                .statusCode(409)
                .body("status", equalTo("error"))
                .body("message", containsString("already registered"));
    }

    @Test
    void testSignup_InvalidEmail() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"notanemail\",\"password\":\"Password123!\"}")
                .when()
                .post("/api/auth/signup")
                .then()
                .statusCode(400);
    }

    @Test
    void testSignup_WeakPassword() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"test@example.com\",\"password\":\"123\"}")
                .when()
                .post("/api/auth/signup")
                .then()
                .statusCode(400);
    }

    @Test
    void testLogin_InvalidCredentials() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"nonexistent@example.com\",\"password\":\"WrongPass123\"}")
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401)
                .body("status", equalTo("error"))
                .body("message", containsString("Invalid"));
    }

    @Test
    void testVerifyEmail_InvalidToken() {
        given()
                .when()
                .get("/api/auth/verify?token=invalid-token-123")
                .then()
                .statusCode(404)
                .body("status", equalTo("error"));
    }

    @Test
    void testVerifyEmail_MissingToken() {
        given()
                .when()
                .get("/api/auth/verify")
                .then()
                .statusCode(400)
                .body("message", containsString("required"));
    }

    @Test
    void testHealthCheck() {
        given()
                .when()
                .get("/api/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("healthy"));
    }
}
