package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.Employee;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import java.util.List;

public class EmployeeClient extends BaseClient {
    public EmployeeClient() { super("/employees"); }

    public ResponsePage<Employee> getAllEmployeesWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<Employee>>() {}, true);
    }

    public long getCountEmployees() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }

    public Employee createEmployee(Employee employee) {
        return postRequest("/add", employee, Employee.class, true);
    }

    public Employee updateEmployee(Employee employee) {
        return putRequest("/" + employee.getId(), employee, Employee.class, true);
    }

    public void deleteEmployee(Long id) {
        deleteRequestWithParameter("", id, true);
    }

    public List<Employee> getAllEmployees() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllEmployeesWithPageParameters(params).getContent();
    }

    public Employee getEmployeeByUserUsername(String username) {
        return getRequestWithParameter("/by-user-username", username, Employee.class, true);
    }

    public long getCountEmployeesByCompanyId(long companyId) {
        String response = getRequestWithParameterForString("/count/by-company-id", companyId, true);
        return Long.parseLong(response);
    }
}