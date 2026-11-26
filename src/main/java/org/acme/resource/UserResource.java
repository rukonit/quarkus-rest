package org.acme.resource;


import com.fasterxml.jackson.databind.json.JsonMapper;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.dto.UserRequest;
import org.acme.dto.UserResponse;
import org.acme.entity.User;
import org.acme.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.List;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    UserRepository repository;

    @Inject
    Tracer  tracer;


    private static final Logger LOG =
            LoggerFactory.getLogger(UserResource.class);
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
    @RolesAllowed({"ADMIN", "USER"})
    @Path("/{id}")
    public UserResponse getUser(@PathParam("id") Long id)  {
        Span span = tracer.spanBuilder("my-custom-span").startSpan();
        span.setAttribute("userId", id);
        try (Scope scope = span.makeCurrent()) {
            LOG.info("Getting user with id {}", id);
            return repository.findById(id);
        }
        finally {
            span.end();
        }

    }

    @PUT
    @Path("/{id}")
    public User updateUser(@PathParam("id") Long id, User user) {
        return repository.update(id, user);
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public void deleteUser(@PathParam("id") Long id) {
        repository.delete(id);
    }

}
