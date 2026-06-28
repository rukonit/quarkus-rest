package org.acme.resource;


import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.dto.UserRequest;
import org.acme.dto.UserResponse;
import org.acme.repository.UserRepository;
import org.acme.entity.User;

import java.util.List;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    UserRepository repository;

    @GET
    @RolesAllowed("ADMIN")
    public List<User> getUsers() {
        return repository.getAllUser();
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response create(UserRequest user)  {

        UserResponse saved = repository.save(user);

        return Response.status(Response.Status.CREATED)
                .entity(saved)
                .build();
    }

    @GET
    @RolesAllowed("ADMIN")
    @Path("/{id}")
    public UserResponse getUser(@PathParam("id") Long id)  {
        return repository.findById(id);
    }

    @PUT
    @Path("/{id}")
    public User updateUser(@PathParam("id") Long id, User user) {
        return repository.update(id, user);
    }

    @DELETE
    @Path("/{id}")
    public void deleteUser(@PathParam("id") Long id) {
        repository.delete(id);
    }

}