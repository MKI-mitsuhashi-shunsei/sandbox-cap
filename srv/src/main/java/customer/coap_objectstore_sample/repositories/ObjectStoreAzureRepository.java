package customer.coap_objectstore_sample.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import com.azure.core.http.rest.Response;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobRequestConditions;
import com.azure.storage.blob.models.BlockBlobItem;
import com.azure.storage.blob.models.DeleteSnapshotsOptionType;
import com.azure.storage.blob.models.DownloadRetryOptions;
import com.azure.storage.blob.options.BlobParallelUploadOptions;
import com.azure.storage.common.implementation.Constants;
import com.azure.core.util.Context;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.io.ByteArrayInputStream;
import com.azure.storage.blob.models.BlobRange;
import com.azure.storage.blob.models.BlobDownloadContentResponse;
import com.azure.storage.blob.models.BlobItem;

@Repository
public class ObjectStoreAzureRepository implements BlobStorageRepository {

    @Autowired
    private BlobContainerClient blobContainerClient;

    /**
     * ObjectStoreデータ登録
     * 
     * @param アップロードしたファイルをBase64でエンコードした文字列
     * @param 添付ファイルのキー
     * @return 処理結果のレスポンス
     */
    @Override
    public Response<BlockBlobItem> uploadObject(byte[] byteArray, String blobName) {
        BlobClient blobClient = blobContainerClient.getBlobClient(blobName);

        BlobRequestConditions blobRequestConditions = new BlobRequestConditions();
        blobRequestConditions.setIfNoneMatch(Constants.HeaderConstants.ETAG_WILDCARD);

        InputStream inputStream = new ByteArrayInputStream(byteArray);

        BlobParallelUploadOptions options = new BlobParallelUploadOptions(inputStream)
                .setRequestConditions(blobRequestConditions);

        return blobClient.uploadWithResponse(options, Context.NONE);
    }

    /**
     * ObjectStoreデータ取得①（ステータス無し）
     * 
     * @param 添付ファイルのキー
     * @return ファイルをBase64でエンコードした文字列
     */
    @Override
    public byte[] getObject(String blobName) {
        BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
        return blobClient.downloadContent().toBytes();
    }

    /**
     * ObjectStoreデータ取得②（ステータス有）
     * 
     * @param 添付ファイルのキー
     * @return ファイルをBase64でエンコードした文字列と処理結果のレスポンス
     */
    @Override
    public BlobDownloadContentResponse getBlobContent(String blobName) {

        BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
        // 必要なオプションを設定
        DownloadRetryOptions options = new DownloadRetryOptions();
        BlobRequestConditions conditions = new BlobRequestConditions();
        BlobRange range = new BlobRange(0); // 全体を取得
        boolean getRangeContentMd5 = false;
        Context context = Context.NONE;

        return blobClient.downloadContentWithResponse(
                options, conditions, range, getRangeContentMd5, null, context);
    }

    /**
     * ObjectStoreデータ削除①（ステータス無し）
     * 
     * @param 添付ファイルのキー
     * @return なし
     */
    @Override
    public void deleteObject(String blobName) {
        BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
        blobClient.delete();
    }

    /**
     * ObjectStoreデータ削除②（ステータス有）
     * 
     * @param 添付ファイルのキー
     * @return 処理結果のレスポンス
     */
    @Override
    public Response<Void> deleteBlobWithInfo(String blobName) {
        BlobClient blobClient = blobContainerClient.getBlobClient(blobName);

        return blobClient.deleteWithResponse(
                null,
                null,
                null,
                Context.NONE);
    }

    /**
     * ObjectStoreデータ取得（リスト取得）
     * 
     * @param 添付ファイルのキー
     * @return 添付ファイルリスト
     */
    @Override
    public List<String> listObjects(String blobName) {
        List<String> fileNames = new ArrayList<>();
        for (BlobItem blobItem : blobContainerClient.listBlobsByHierarchy(blobName)) {

            // 一番後ろの/からファイル名を取得
            String[] parts = blobItem.getName().split("/");
            String fileName = parts[parts.length - 1];
            fileNames.add(fileName);
        }
        return fileNames;
    }
}
