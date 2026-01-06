package ai.klochkov.poolDemo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HealthDao {
    private static final String SELECT_STATUS = "SELECT c FROM Customer c WHERE c.firstName = :name";

    @PersistenceContext
    private EntityManager entityManager;

    private static final String MARKER_FIRST_NAME = "John";

    public String getCurrentStatus() {

        TypedQuery<Customer> query = entityManager.createQuery(SELECT_STATUS, Customer.class);
        query.setParameter("name", MARKER_FIRST_NAME);
        List<Customer> resultList = query.getResultList();
        if (resultList.isEmpty()) {
            return "0";
        } else {
            return resultList.getFirst().getLastName();
        }
    }

}
