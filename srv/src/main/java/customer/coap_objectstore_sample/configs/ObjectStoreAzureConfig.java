package customer.coap_objectstore_sample.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobContainerClientBuilder;

@Configuration
public class ObjectStoreAzureConfig {

    // サービスインスタンスをバインドすると環境変数VCAP_SERVICESに接続情報がセットされる
    // 下記のように環境変数VCAP_SERVICESからObject Storeの接続情報を取得する
    @Value("${vcap.services.sharedstorage-objectstore-ups.credentials.container_name}")
    private String containerName;

    @Value("${vcap.services.sharedstorage-objectstore-ups.credentials.container_uri}")
    private String containerUri;

    @Value("${vcap.services.sharedstorage-objectstore-ups.credentials.sas_token}")
    private String sasToken;

    // Object Store（Azure Blob Storage）にアクセスするためのBlobContainerClientをBeanとして登録
    @Bean
    public BlobContainerClient blobContainerClient() {
        return new BlobContainerClientBuilder()
                .endpoint(containerUri)
                .sasToken(sasToken)
                .containerName(containerName)
                .buildClient();
    }
}
