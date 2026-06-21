package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import user.litvast.techtrackclient.model.ResponsePage;
import user.litvast.techtrackclient.model.equipment.computer.StorageDevice;
import java.util.List;

public class StorageDeviceClient extends BaseClient {
    public StorageDeviceClient() { super("/equipment/storage-device"); }
    public List<StorageDevice> getAllStorageDevices() {
        return getRequest("", new TypeReference<ResponsePage<StorageDevice>>() {}, true).getContent();
    }
    public StorageDevice createStorageDevice(StorageDevice s) {
        return postRequest("/add", s, StorageDevice.class, true);
    }
    public StorageDevice updateStorageDevice(StorageDevice s) {
        long id = s.getId();
        s.setId(null);
        return putRequest("/" + id, s, StorageDevice.class, true);
    }
    public void deleteStorageDevice(Long id) {
        deleteRequestWithParameter("", id, true);
    }
}