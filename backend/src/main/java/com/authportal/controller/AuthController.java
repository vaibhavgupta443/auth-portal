package com.authportal.controller;

import com.authportal.dto.*;
import com.authportal.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthController {

    @Inject
    UserService userService;

    @POST
    @Path("/signup")
    public Response signup(@Valid SignupRequest request) {
        try {
            UserResponse user = userService.signup(request);
            String token = userService.getVerificationToken(user.id);

            // Return user data with token (Node.js will send email)
            var data = new java.util.HashMap<String, Object>();
            data.put("user", user);
            data.put("verificationToken", token);

            return Response
                    .status(Response.Status.CREATED)
                    .entity(ApiResponse.success("Account created. Please check your email to verify.", data))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response
                    .status(Response.Status.CONFLICT)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response
                    .status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("An error occurred during signup"))
                    .build();
        }
    }

    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest request) {
        try {
            UserResponse user = userService.login(request);

            // Node.js will generate JWT token
            return Response
                    .ok(ApiResponse.success("Login successful", user))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response
                    .status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response
                    .status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("An error occurred during login"))
                    .build();
        }
    }

    @GET
    @Path("/verify")
    public Response verifyEmail(@QueryParam("token") String token) {
        if (token == null || token.trim().isEmpty()) {
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Token is required"))
                    .build();
        }

        try {
            UserResponse user = userService.verifyEmail(token);
            return Response
                    .ok(ApiResponse.success("Email verified successfully! You can now login.", user))
                    .build();
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("expired")) {
                return Response
                        .status(Response.Status.GONE)
                        .entity(ApiResponse.error(e.getMessage()))
                        .build();
            }
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response
                    .status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("An error occurred during verification"))
                    .build();
        }
    }

    @POST
    @Path("/resend-verification")
    public Response resendVerification(@HeaderParam("X-User-Id") Long userId) {
        if (userId == null) {
            return Response
                    .status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error("Authentication required"))
                    .build();
        }

        try {
            userService.resendVerificationEmail(userId);
            return Response
                    .ok(ApiResponse.success("Verification email sent. Please check your inbox.", null))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response
                    .status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Failed to send verification email"))
                    .build();
        }
    }
}
