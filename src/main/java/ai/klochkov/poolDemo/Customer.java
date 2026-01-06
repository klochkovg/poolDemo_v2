package ai.klochkov.poolDemo;

import jakarta.persistence.*;
import lombok.Data;

@NamedStoredProcedureQuery(
        name = "Customer.getCustomersByNameDelayed",
        procedureName = "FIND_CUSTOMER_DELAYED",
        resultClasses = {Customer.class},
        parameters = {
                @StoredProcedureParameter(name = "first_name_in", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "delay_in", type = Integer.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "p_customers", type = Void.class, mode = ParameterMode.REF_CURSOR)
        })
@Entity
@Data
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "country")
    private String country;

    @Column(name = "city")
    private String city;

    @Column(name = "email")
    private String email;
}