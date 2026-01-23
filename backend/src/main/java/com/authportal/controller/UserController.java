package com.authportal.controller;

import com.authportal.dto.ApiResponse;
import com.authportal.dto.UserResponse;
import com.authportal.service.UserService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/user")
@Produces(MediaType.APPLICATION_JSON)
public class UserController {

    @Inject
    UserService userService;

    @GET
    @Path("/profile")
    public Response getProfile(@HeaderParam("X-User-Id") Long userId) {
        if (userId == null) {
            return Response
                .status(Response.Status.UNAUTHORIZED)
                .entity(ApiResponse.error("Authentication required"))
                .build();
        }

        try {
            UserResponse user = userService.getUserById(userId);
            return Response
                .ok(ApiResponse.success("Profile retrieved", user))
                .build();
        } catch (IllegalArgumentException e) {
            return Response
                .status(Response.Status.NOT_FOUND)
                .entity(ApiResponse.error(e.getMessage()))
                .build();
        }
    }

    @GET
    @Path("/status")
    public Response getStatus(@HeaderParam("X-User-Id") Long userId) {
        if (userId == null) {
            return Response
                    .status(Response.Status.UNAUTHORIZED)
                    .entity(ApiResponse.error("Authentication required"))
                    .build();
        }

        try {
            UserResponse user = userService.getUserById(userId);

            var data = new java.util.HashMap<String, Object>();
            data.put("isVerified", user.isVerified);

            if (user.isVerified) {
                data.put("message", "Your email is validated. You can access the portal");
            } else {
                data.put("message", "You need to validate your email to access the portal");
            }

            return Response
                    .ok(ApiResponse.success("Status retrieved", data))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        }
    }
}
