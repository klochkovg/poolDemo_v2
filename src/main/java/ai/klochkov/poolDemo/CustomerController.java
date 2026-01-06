package ai.klochkov.poolDemo;

import io.micrometer.core.instrument.search.Search;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.micrometer.core.instrument.MeterRegistry;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private HealthDao healthDao;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private MeterRegistry meterRegistry;

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @GetMapping("/byFirstName")
    public List<Customer> getCustomersByFirstName(@RequestParam String firstName) {
        return customerRepository.findByFirstName(firstName);
    }

    @GetMapping("/byFirstNameDelayed")
    @Transactional
    public List<Customer> getCustomersByFirstNameDelayed(@RequestParam String firstName) {
/*        List<Customer> customers = new ArrayList<>();
        //customerRepository.findByFirstNameWithDelay(firstName, 20, customers);
        customerRepository.findByFirstNameWithDelay(customers);*/
        return customerRepository.findByFirstNameWithDelay(firstName, 10);
    }

    @GetMapping("/getNumber")
    public int getNumber() {
        return customerRepository.getCustomerNum();
    }

    @GetMapping("/health")
    public String getHealth() {
        return healthDao.getCurrentStatus();
    }

    @GetMapping("/agroalMetrics")
    public Map<String, Double> getAgroalMetrics() {
        Map<String, Double> metrics = new HashMap<>();
        Search.in(meterRegistry).name(n -> n.startsWith("agroal")).meters().forEach(meter -> {
            meter.measure().forEach(measurement -> {
                metrics.put(meter.getId().getName() + "." + measurement.getStatistic().getTagValueRepresentation(), measurement.getValue());
            });
        });
        return metrics;
    }
}