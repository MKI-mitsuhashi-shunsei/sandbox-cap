package customer.coap_objectstore_sample.repositories;

import java.util.List;

import org.springframework.stereotype.Repository;
import com.azure.core.http.rest.Response;
import com.azure.storage.blob.models.BlockBlobItem;
import com.azure.storage.blob.models.BlobDownloadContentResponse;

@Repository
public interface BlobStorageRepository {

    public Response<BlockBlobItem> uploadObject(byte[] byteArray, String blobName);

    public byte[] getObject(String blobName);

    public BlobDownloadContentResponse getBlobContent(String blobName);

    public void deleteObject(String blobName);

    public Response<Void> deleteBlobWithInfo(String blobName);

    public List<String> listObjects(String blobName);

}
