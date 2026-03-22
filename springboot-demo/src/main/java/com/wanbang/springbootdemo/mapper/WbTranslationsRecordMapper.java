package com.wanbang.springbootdemo.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface WbTranslationsRecordMapper {

    @Update(
        "CREATE TABLE IF NOT EXISTS wb_translations_record ("
            + "id BIGINT PRIMARY KEY AUTO_INCREMENT,"
            + "query_count INT NOT NULL,"
            + "`keys` VARCHAR(128) NOT NULL,"
            + "num_iid VARCHAR(64) NOT NULL,"
            + "comment_id LONGTEXT,"
            + "created_at DATETIME NOT NULL,"
            + "updated_at DATETIME NOT NULL,"
            + "created_by VARCHAR(64) NOT NULL,"
            + "updated_by VARCHAR(64) NOT NULL"
            + ")"
    )
    void createTableIfNotExists();

    @Update("ALTER TABLE wb_translations_record MODIFY COLUMN comment_id LONGTEXT NULL")
    void alterCommentIdToLongText();

    @Update(
        "CREATE TABLE IF NOT EXISTS wb_translations_key_config ("
            + "id BIGINT PRIMARY KEY AUTO_INCREMENT,"
            + "api_key VARCHAR(128) NOT NULL UNIQUE,"
            + "mark INT NOT NULL DEFAULT 80,"
            + "status TINYINT NOT NULL DEFAULT 1,"
            + "created_at DATETIME NOT NULL,"
            + "updated_at DATETIME NOT NULL"
            + ")"
    )
    void createKeyConfigTableIfNotExists();

    @Select(
        "SELECT COUNT(1) FROM information_schema.COLUMNS "
            + "WHERE TABLE_SCHEMA = DATABASE() "
            + "AND TABLE_NAME = 'wb_translations_key_config' "
            + "AND COLUMN_NAME = 'mark'"
    )
    Integer countKeyConfigMarkColumn();

    @Update("ALTER TABLE wb_translations_key_config ADD COLUMN mark INT NOT NULL DEFAULT 80")
    void alterKeyConfigAddMarkColumn();

    @Insert(
        "INSERT IGNORE INTO wb_translations_key_config "
            + "(api_key, status, created_at, updated_at) "
            + "VALUES (#{key}, 1, #{createdAt}, #{updatedAt})"
    )
    void insertKeyConfigIfAbsent(@Param("key") String key,
                                 @Param("createdAt") LocalDateTime createdAt,
                                 @Param("updatedAt") LocalDateTime updatedAt);

    @Select(
        "SELECT id, api_key, status, created_at, updated_at "
            + "FROM wb_translations_key_config where status = 1 "
            + "ORDER BY id DESC"
    )
    List<Map<String, Object>> selectAllKeyConfigs();

    @Select(
        "SELECT api_key "
            + "FROM wb_translations_key_config "
            + "WHERE status = 1 "
            + "ORDER BY id DESC"
    )
    List<String> selectEnabledApiKeys();

    @Select("SELECT mark FROM wb_translations_key_config WHERE api_key = #{apiKey} LIMIT 1")
    Integer selectMarkByApiKey(@Param("apiKey") String apiKey);

    @Insert(
        "INSERT INTO wb_translations_record "
            + "(query_count, `keys`, num_iid, comment_id, created_at, updated_at, created_by, updated_by) "
            + "VALUES (#{queryCount}, #{key}, #{numIid}, #{commentId}, #{createdAt}, #{updatedAt}, #{createdBy}, #{updatedBy})"
    )
    void insertRecord(@Param("queryCount") int queryCount,
                      @Param("key") String key,
                      @Param("numIid") String numIid,
                      @Param("commentId") String commentId,
                      @Param("createdAt") LocalDateTime createdAt,
                      @Param("updatedAt") LocalDateTime updatedAt,
                      @Param("createdBy") String createdBy,
                      @Param("updatedBy") String updatedBy);

    @Select("SELECT id FROM wb_translations_record WHERE `keys` = #{key} ORDER BY id DESC LIMIT 1")
    Long selectLatestIdByKey(@Param("key") String key);

    @Select("SELECT query_count FROM wb_translations_record WHERE `keys` = #{key} ORDER BY id DESC LIMIT 1")
    Integer selectLatestQueryCountByKey(@Param("key") String key);

    @Update(
        "UPDATE wb_translations_key_config SET "
            + "status = 0, "
            + "updated_at = #{updatedAt} "
            + "WHERE api_key = #{key} AND status = 1"
    )
    void disableKeyConfigByKey(@Param("key") String key, @Param("updatedAt") LocalDateTime updatedAt);

    @Update(
        "UPDATE wb_translations_record SET "
            + "query_count = query_count + #{deltaCount}, "
            + "num_iid = #{numIid}, "
            + "comment_id = #{commentId}, "
            + "updated_at = #{updatedAt}, "
            + "updated_by = #{updatedBy} "
            + "WHERE id = #{id}"
    )
    void updateRecordById(@Param("id") Long id,
                          @Param("deltaCount") int deltaCount,
                          @Param("numIid") String numIid,
                          @Param("commentId") String commentId,
                          @Param("updatedAt") LocalDateTime updatedAt,
                          @Param("updatedBy") String updatedBy);
}
