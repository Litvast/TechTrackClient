package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.RequestPageParameters;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.Printer;
import java.util.List;

public class PrinterClient extends BaseClient {
    public PrinterClient() { super("/equipment/printer"); }

    public ResponsePage<Printer> getAllPrintersWithPageParameters(RequestPageParameters params) {
        return getRequestWithQueryString("", params.toQueryString(), new TypeReference<ResponsePage<Printer>>() {}, true);
    }
    public long getCountPrinters() {
        String response = getRequestForString("/count", true);
        return Long.parseLong(response);
    }
    public List<Printer> getAllPrinters() {
        RequestPageParameters params = new RequestPageParameters(0, 1000);
        return getAllPrintersWithPageParameters(params).getContent();
    }
    public Printer createPrinter(Printer printer) {
        return postRequest("/add", printer, Printer.class, true);
    }
    public Printer updatePrinter(Printer printer) {
        return putRequest("/" + printer.getId(), printer, Printer.class, true);
    }
    public void deletePrinter(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}