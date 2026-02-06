service ObjectStoreService {

    /**
     * ObjectStoreデータ登録
     *
     * @param document_number 伝票番号
     * @param uuid UUID
     * @param file_Contents 添付ファイルのデータ
     * @param attache_fileName 添付ファイル名
     * @return String　ステータス
     */
    action saveObjectStore(document_number: String, uuid: UUID, file_Contents: LargeBinary, attache_fileName: String) returns String;

    /**
     * ObjectStoreデータ取得①（ステータス無し）
     *
     * @param document_number 伝票番号
     * @param uuid UUID
     * @param attache_fileName 添付ファイル名
     * @return LargeBinary 添付ファイルのデータ
     */
    action getObjectStoreNonStatus(document_number: String, uuid: UUID, attache_fileName: String)                     returns LargeBinary;

    /**
     * ObjectStoreデータ取得②（ステータス有）
     *
     * @param document_number 伝票番号
     * @param uuid UUID
     * @param attache_fileName 添付ファイル名
     * @return LargeBinary 添付ファイルのデータ
     * @return String　ステータス
     */
    action getObjectStoreWithStatus(document_number: String, uuid: UUID, attache_fileName: String)                    returns returnInfo;

    /**
     * ObjectStoreデータ削除①（ステータス無し）
     *
     * @param document_number 伝票番号
     * @param uuid UUID
     * @param attache_fileName 添付ファイル名
     * @return String　メッセージ
     */
    action deleteObjectStoreNonStatus(document_number: String, uuid: UUID, attache_fileName: String)                  returns String;

    /**
     * ObjectStoreデータ削除②（ステータス有）
     *
     * @param document_number 伝票番号
     * @param uuid UUID
     * @param attache_fileName 添付ファイル名
     * @return String　ステータス
     */
    action deleteObjectStoreWithStatus(document_number: String, uuid: UUID, attache_fileName: String)                 returns String;

    /**
     * ObjectStoreデータ取得（リスト取得）
     *
     * @param document_number 伝票番号
     * @param uuid UUID
     * @return String　ファイル名
     */
    action getObjectStoreListData(document_number: String, uuid: UUID)                                                returns array of String;

    type returnInfo {
        file_Contents : LargeBinary;
        status        : String;
    }
}
