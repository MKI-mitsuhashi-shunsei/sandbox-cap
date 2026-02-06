package customer.coap_objectstore_sample.handlers;


import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.azure.core.http.rest.Response;
import com.azure.storage.blob.models.BlobDownloadContentResponse;
import com.azure.storage.blob.models.BlobStorageException;
import com.azure.storage.blob.models.BlockBlobItem;
import com.sap.cds.services.ErrorStatuses;
import com.sap.cds.services.ServiceException;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.On;
import com.sap.cds.services.handler.annotations.ServiceName;
import cds.gen.objectstoreservice.SaveObjectStoreContext;
import cds.gen.objectstoreservice.GetObjectStoreListDataContext;
import cds.gen.objectstoreservice.GetObjectStoreNonStatusContext;
import cds.gen.objectstoreservice.GetObjectStoreWithStatusContext;
import cds.gen.objectstoreservice.DeleteObjectStoreNonStatusContext;
import cds.gen.objectstoreservice.DeleteObjectStoreWithStatusContext;
import cds.gen.objectstoreservice.ObjectStoreService_;
import cds.gen.objectstoreservice.ReturnInfo;
import customer.coap_objectstore_sample.repositories.BlobStorageRepository;

@Component
@ServiceName(ObjectStoreService_.CDS_NAME)
public class ObjectStoreServiceHandler implements EventHandler {

    Logger logger = LoggerFactory.getLogger(ObjectStoreServiceHandler.class);

    // Object Storeとの連携処理を実装した自作リポジトリクラスをDI
    @Autowired
    private BlobStorageRepository objectStoreRepogitory;

    // saveObjectStoreがコールされた際に実行されるイベントハンドラ
    @On(event = "saveObjectStore")
    public void saveObjectStore(SaveObjectStoreContext context) {
        logger.info("saveObjectStore called");

        // 添付ファイルをObject Storeにアップロード
        Response<BlockBlobItem> response;
        try {
            String blobName = "COAP" + "/" + context.getDocumentNumber() + "/" + context.getUuid() + "/"
                    + context.getAttacheFileName();
            response = objectStoreRepogitory.uploadObject(context.getFileContents(), blobName);
            context.setResult(String.valueOf(response.getStatusCode()));
        } catch (BlobStorageException e) {
            logger.error("Failed to upload attachment: " + e.getMessage());
            throw new ServiceException(ErrorStatuses.SERVER_ERROR, "Failed to upload attachment.");
        }
        return;
    }

    // getObjectStoreNonStatusがコールされた際に実行されるイベントハンドラ
    @On(event = "getObjectStoreNonStatus")
    public void getObjectStoreNonStatus(GetObjectStoreNonStatusContext context) {
        logger.info("getObjectStoreNonStatus called");

        try {
            String blobName = "COAP" + "/" + context.getDocumentNumber() + "/" + context.getUuid() + "/"
                    + context.getAttacheFileName();
            byte[] attachment = objectStoreRepogitory.getObject(blobName);
            context.setResult(attachment);
        } catch (BlobStorageException e) {
            logger.error("Failed to download attachment: " + e.getMessage());
            throw new ServiceException(ErrorStatuses.SERVER_ERROR, "Failed to download attachment.");
        }
        return;
    }

    // getObjectStoreNonStatusがコールされた際に実行されるイベントハンドラ
    @On(event = "getObjectStoreWithStatus")
    public void getObjectStoreWithStatus(GetObjectStoreWithStatusContext context) {
        logger.info("getObjectStoreWithStatus called");

        try {
            String blobName = "COAP" + "/" + context.getDocumentNumber() + "/" + context.getUuid() + "/"
                    + context.getAttacheFileName();
            BlobDownloadContentResponse response = objectStoreRepogitory.getBlobContent(blobName);
            byte[] attachment = response.getValue().toBytes();
            ReturnInfo returnInfo = ReturnInfo.create();
            returnInfo.setFileContents(attachment);
            returnInfo.setStatus(String.valueOf(response.getStatusCode()));
            context.setResult(returnInfo);
        } catch (BlobStorageException e) {
            logger.error("Failed to download attachment: " + e.getMessage());
            throw new ServiceException(ErrorStatuses.SERVER_ERROR, "Failed to download attachment.");
        }
        return;
    }

    // deleteObjectStoreNonStatusがコールされた際に実行されるイベントハンドラ
    @On(event = "deleteObjectStoreNonStatus")
    public void deleteObjectStoreNonStatus(DeleteObjectStoreNonStatusContext context) {
        logger.info("deleteObjectStoreNonStatus called");

        try {
            String blobName = "COAP" + "/" + context.getDocumentNumber() + "/" + context.getUuid() + "/"
                    + context.getAttacheFileName();
            objectStoreRepogitory.deleteObject(blobName);
            context.setResult("正常に削除できました");
        } catch (BlobStorageException e) {
            logger.error("Failed to delete attachment: " + e.getStatusCode());
            throw new ServiceException(ErrorStatuses.SERVER_ERROR, "削除に失敗しました");
        }
        return;
    }

    // deleteObjectStoreWithStatusがコールされた際に実行されるイベントハンドラ
    @On(event = "deleteObjectStoreWithStatus")
    public void deleteObjectStoreWithStatus(DeleteObjectStoreWithStatusContext context) {
        logger.info("deleteObjectStoreNonStatus called");

        try {
            String blobName = "COAP" + "/" + context.getDocumentNumber() + "/" + context.getUuid() + "/"
                    + context.getAttacheFileName();
            Response<Void> response = objectStoreRepogitory.deleteBlobWithInfo(blobName);
            context.setResult(String.valueOf(response.getStatusCode()));
        } catch (BlobStorageException e) {
            logger.error("Failed to delete attachment: " + e.getStatusCode());
            throw new ServiceException(ErrorStatuses.SERVER_ERROR, "Failed to delete attachment.");
        }
        return;
    }

    // getObjectStoreListDataがコールされた際に実行されるイベントハンドラ
    @On(event = "getObjectStoreListData")
    public void getObjectStoreListData(GetObjectStoreListDataContext context) {
        logger.info("getObjectStoreListData called");

        try {
            String blobName = "COAP" + "/" + context.getDocumentNumber() + "/" + context.getUuid() + "/";
            List<String> response = objectStoreRepogitory.listObjects(blobName);
            context.setResult(response);
        } catch (BlobStorageException e) {
            logger.error("Could not get attachment list: " + e.getStatusCode());
            throw new ServiceException(ErrorStatuses.SERVER_ERROR, "Could not get attachment list.");
        }
        return;
    }
}
