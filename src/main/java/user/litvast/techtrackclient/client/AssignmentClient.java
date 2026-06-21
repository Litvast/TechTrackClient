package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.dto.AssignmentHistoryDto;
import user.litvast.techtrackclient.model.dto.CreateAssignmentDto;
import user.litvast.techtrackclient.model.dto.ReturnEquipmentDto;

public class AssignmentClient extends BaseClient {
    public AssignmentClient() { super("/assignments"); }

    public ResponsePage<AssignmentHistoryDto> getAllAssignmentsWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<AssignmentHistoryDto>>() {}, true);
    }

    public long getCountAssignments() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }

    public long getCountActiveAssignments() {
        String response = getRequestForString("/count/active", true);
        return Long.parseLong(response);
    }

    public AssignmentHistoryDto assignEquipment(CreateAssignmentDto dto) {
        return postRequest("/assign", dto, AssignmentHistoryDto.class, true);
    }

    public AssignmentHistoryDto returnEquipment(ReturnEquipmentDto dto) {
        return postRequest("/return", dto, AssignmentHistoryDto.class, true);
    }

    public AssignmentHistoryDto getAssignmentById(Long id) {
        return getRequest("/" + id, AssignmentHistoryDto.class, true);
    }

    public ResponsePage<AssignmentHistoryDto> getAssignmentsByEquipmentId(Long equipmentId, RequestPageParameters params) {
        return getRequestWithQueryString("/by-equipment/" + equipmentId, params.toQueryString(), new TypeReference<ResponsePage<AssignmentHistoryDto>>() {}, true);
    }

    public ResponsePage<AssignmentHistoryDto> getAssignmentsByEmployeeId(Long employeeId, RequestPageParameters params) {
        return getRequestWithQueryString("/by-employee/" + employeeId, params.toQueryString(), new TypeReference<ResponsePage<AssignmentHistoryDto>>() {}, true);
    }

    public AssignmentHistoryDto getCurrentAssignmentByEquipmentId(Long equipmentId) {
        return getRequest("/current/by-equipment/" + equipmentId, AssignmentHistoryDto.class, true);
    }

    public void deleteAssignment(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}