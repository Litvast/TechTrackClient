package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.Processor;
import java.util.List;

public class ProcessorClient extends BaseClient {
    public ProcessorClient() { super("/equipment/processor"); }
    public List<Processor> getAllProcessors() {
        return getRequest("", new TypeReference<ResponsePage<Processor>>() {}, true).getContent();
    }
    public Processor createProcessor(Processor p) {
        return postRequest("/add", p, Processor.class, true);
    }
    public Processor updateProcessor(Processor p) {
        long id = p.getId();
        p.setId(null);
        return putRequest("/" + id, p, Processor.class, true);
    }
    public void deleteProcessor(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}