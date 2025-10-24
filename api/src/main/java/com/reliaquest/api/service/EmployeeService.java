package com.reliaquest.api.service;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Comparator;
import java.util.List;

@Service
public class EmployeeService {

    private final RestClient restClient;

    @Autowired
    public EmployeeService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl("http://localhost:8112/api/v1/employee")
                .build();
    }

    public List<Employee> getEmployees() {
        Response response = restClient.get().retrieve().body(Response.class);

        if (response == null || response.getData() == null) {
            throw new RuntimeException("Failed to retrieve employees.");
        }

        return response.getData();
    }

    public List<Employee> getEmployeeByName(String employeeName) {
        return getEmployees().stream()
                .filter(employee -> employee.getName().toLowerCase().contains(employeeName.toLowerCase()))
                .toList();
    }

    public Employee getEmployeeById(String employeeId) {
        EmbeddedEmployeeResponse result =
                restClient.get().uri("/{employeeId}", employeeId).retrieve().body(EmbeddedEmployeeResponse.class);

        if (result == null || result.getData() == null) {
            throw new EmployeeNotFoundException("Employee not found.");
        }

        return result.getData();
    }

    public Integer getHighestSalary() {
        return getEmployees().stream()
                .map(Employee::getSalary)
                .max(Integer::compareTo)
                .orElse(null);
    }

    public List<String> getHighestEarners() {
        List<Employee> employees = getEmployees();
        return employees.stream()
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(10)
                .map(Employee::getName)
                .toList();
    }

    public Employee createEmployee(Request request) {
        EmbeddedEmployeeResponse result =
                restClient.post().body(request).retrieve().body(EmbeddedEmployeeResponse.class);

        if (result == null || result.getData() == null) {
            throw new RuntimeException("Employee creation failed.");
        }

        return result.getData();
    }

    public String deleteEmployeeById(String employeeId) {
        DeleteEmployeeResponse result;
        String employeeName = getEmployeeById(employeeId).getName();
        DeleteEmployeeRequest request = new DeleteEmployeeRequest();
        request.setName(employeeName);

        result = restClient.method(HttpMethod.DELETE).body(request).retrieve().body(DeleteEmployeeResponse.class);

        if (result == null || !result.getData()) {
            throw new RuntimeException("Employee deletion failed.");
        }

        return employeeName;
    }
}
