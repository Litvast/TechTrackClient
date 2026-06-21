package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.Company;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import java.util.List;

public class CompanyClient extends BaseClient {
    public CompanyClient() { super("/companies"); }

    public ResponsePage<Company> getAllCompaniesWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<Company>>() {}, true);
    }

    public long getCountCompanies() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }

    public Company getCompanyByRoomId(long roomId) {
        return getRequestWithParameter("/by-room-id", roomId, Company.class, true);
    }

    public Company createCompany(Company company) {
        return postRequest("/add", company, Company.class, true);
    }

    public Company updateCompany(Company company) {
        return putRequest("/" + company.getId(), company, Company.class, true);
    }

    public void deleteCompany(Long id) {
        deleteRequestWithParameter("", id, true);
    }

    public List<Company> getAllCompanies() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllCompaniesWithPageParameters(params).getContent();
    }
}