package ai.klochkov.poolDemo;

import jakarta.persistence.NamedStoredProcedureQuery;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureParameter;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByFirstName(String firstName);

    //@Query(value = "SELECT *, pg_sleep(:seconds) FROM customers WHERE first_name = :firstName", nativeQuery = true)
    @Procedure(name = "Customer.getCustomersByNameDelayed")
    List<Customer> findByFirstNameWithDelay(@Param("first_name_in") String firstName, @Param("delay_in") int seconds);

    @Procedure(name = "Customer.getCustomersByNameDelayed")
    List<Customer> findByFirstNameWithDelay();

    @Procedure(procedureName = "GET_CUSTOMER_NUM")
    int getCustomerNum();

    // Oracle implementation @Query(value = "SELECT * FROM customers WHERE 1 = 1 AND DBMS_LOCK.SLEEP(:seconds) = 0", nativeQuery = true)

    List<Customer> findByLastName(String lastName);
    Customer findByEmail(String email);
}