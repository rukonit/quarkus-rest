package org.acme.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.acme.dto.UserRequest;
import org.acme.dto.UserResponse;
import org.acme.entity.User;

import java.util.List;

@ApplicationScoped
public class UserRepository {

    @Inject
    private EntityManager em;

    @Inject
    ObjectMapper objectMapper;



    @WithSpan("Users.getAllUser")
    public List<User> getAllUser() {

        return em.createNamedQuery("User.findAll", User.class).getResultList();
    }

    @Transactional
    public UserResponse save(UserRequest user)  {
        User userToSave = objectMapper.convertValue(user, User.class);
        em.persist(userToSave);
        return objectMapper.convertValue(userToSave, UserResponse.class);
    }

    public UserResponse findById(Long id) {

        User user = em.find(User.class, id);

        UserResponse response = objectMapper.convertValue(user, UserResponse.class);



        return response;
    }

    @Transactional
    public User update(Long id, User request) {

        User user = em.find(User.class, id);

        if (user == null) {
            return null;
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setAddress(request.getAddress());



        return user;
    }

    @Transactional
    public void delete(Long id) {
        User user = em.find(User.class, id);
        if (user == null) {
            return;
        }
        em.remove(em.find(User.class, id));
    }
}
