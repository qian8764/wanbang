package com.wanbang.springbootdemo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import com.wanbang.springbootdemo.mapper.WbTranslationsRecordMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/business")
public class CommonController {

    private final WanbangTaobaoClient client;
    private final Set<String> apiKeys = ConcurrentHashMap.newKeySet();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WbTranslationsRecordMapper wbTranslationsRecordMapper;
    private final String configuredApiKey;
    private volatile boolean tableReady;

    public CommonController(@Value("${wanbang.api.key:}") String apiKey,
                            @Value("${wanbang.api.secret:}") String secret,
                            WbTranslationsRecordMapper wbTranslationsRecordMapper) {
        this.client = new WanbangTaobaoClient(apiKey, secret);
        this.wbTranslationsRecordMapper = wbTranslationsRecordMapper;
        this.configuredApiKey = (apiKey == null || apiKey.trim().isEmpty()) ? null : apiKey.trim();
    }

    @GetMapping("/getItemReview")
    public String getItemReview(@RequestParam("numIid") String numIid,
                                @RequestParam(value = "page", defaultValue = "1") int page,
                                @RequestParam("keys") String keys) {
        if (numIid == null || numIid.trim().isEmpty()) {
            return "numIid不能为空";
        }

        if (keys == null || keys.trim().isEmpty()) {
            return "key不能为空";
        }

        try {
            ensureRecordTable();
            refreshApiKeysFromDb();
            String currentKey = keys.trim();
            Integer markValue = wbTranslationsRecordMapper.selectMarkByApiKey("biaoshi001");
            int threshold = markValue == null ? 100 : markValue;
            Integer latestQueryCount = wbTranslationsRecordMapper.selectLatestQueryCountByKey(currentKey);
            if (latestQueryCount != null && latestQueryCount >= threshold) {
                wbTranslationsRecordMapper.disableKeyConfigByKey(currentKey, LocalDateTime.now());
                apiKeys.remove(currentKey);
                return "{\"success\":false,\"message\":\"key累计query_count超过阈值，已禁用\",\"threshold\":" + threshold + "}";
            }
            if (!apiKeys.contains(currentKey)) {
                return "{\"success\":false,\"message\":\"key不可用或已移除\"}";
            }

            String response = fetchItemReview(numIid.trim(), page);
            Map<String, Object> map = extractQueryCount(response);
            int count = (int) map.get("queryCount");
            String commentIds = (String) map.get("commentIds");
            persistRecords(currentKey, numIid.trim(), count, commentIds);
            return normalizeResponse(response);
        } catch (Exception exception) {
            return "{\"success\":false,\"message\":\"" + exception.getMessage().replace("\"", "'") + "\"}";
        }
    }

    @GetMapping("/key-config/list")
    public Object listKeyConfig() {
        try {
            ensureRecordTable();
            refreshApiKeysFromDb();
            List<Map<String, Object>> keyConfigs = wbTranslationsRecordMapper.selectAllKeyConfigs();
            return keyConfigs;
        } catch (Exception exception) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", exception.getMessage());
            return error;
        }
    }

    private String fetchItemReview(String numIid, int page) throws Exception {
        return client.itemReview(numIid, page);
    }

    private String normalizeResponse(String response) throws Exception {
        JsonNode rootNode = objectMapper.readTree(response);
        return objectMapper.writeValueAsString(rootNode);
    }

    private Map<String, Object> extractQueryCount(String response) throws Exception {
        JsonNode rootNode = objectMapper.readTree(response);
        JsonNode items = rootNode.path("data").path("items");
        if (items.isMissingNode() || items.isNull() || !items.isObject()) {
            items = rootNode.path("items");
        }
        JsonNode pageSizeNode = items.path("page_size");

        Map<String, Object> map = new HashMap<>();
        map.put("queryCount", pageSizeNode.asInt(0));
        map.put("commentIds", extractCommentIds(items));
        return map;
    }

    private String extractCommentIds(JsonNode itemsNode) throws Exception {
        JsonNode itemArrayNode = itemsNode.path("item");
        if (!itemArrayNode.isArray()) {
            return "";
        }

        StringBuilder commentIds = new StringBuilder();

        for (JsonNode itemNode : itemArrayNode) {
            JsonNode rateIdNode = itemNode.path("rate_id");
            if (!rateIdNode.isMissingNode() && !rateIdNode.isNull()) {
                String rateId = rateIdNode.asText();
                if (rateId != null && !rateId.isEmpty()) {
                    if (commentIds.length() > 0) {
                        commentIds.append(",");
                    }
                    commentIds.append(rateId);
                }
            }
        }
        return commentIds.toString();
    }

    private void persistRecords(String key, String numIid, int queryCount, String commentIds) {
        ensureRecordTable();
        LocalDateTime now = LocalDateTime.now();
        String storedCommentIds = (commentIds == null || commentIds.isEmpty()) ? null : commentIds;
        Long existingId = wbTranslationsRecordMapper.selectLatestIdByKey(key);
        if (existingId == null) {
            wbTranslationsRecordMapper.insertRecord(
                queryCount, key, numIid, storedCommentIds, now, now, "system", "system"
            );
            return;
        }

        wbTranslationsRecordMapper.updateRecordById(
            existingId, queryCount, numIid, storedCommentIds, now, "system"
        );
    }

    private void ensureRecordTable() {
        if (tableReady) {
            return;
        }
        synchronized (this) {
            if (tableReady) {
                return;
            }
            wbTranslationsRecordMapper.createTableIfNotExists();
            wbTranslationsRecordMapper.alterCommentIdToLongText();
            wbTranslationsRecordMapper.createKeyConfigTableIfNotExists();
            Integer markColumnCount = wbTranslationsRecordMapper.countKeyConfigMarkColumn();
            if (markColumnCount == null || markColumnCount == 0) {
                wbTranslationsRecordMapper.alterKeyConfigAddMarkColumn();
            }
            LocalDateTime now = LocalDateTime.now();
            if (configuredApiKey != null) {
                wbTranslationsRecordMapper.insertKeyConfigIfAbsent(configuredApiKey, now, now);
            }
            wbTranslationsRecordMapper.insertKeyConfigIfAbsent("biaoshi001", now, now);
            tableReady = true;
        }
    }

    private void refreshApiKeysFromDb() {
        List<String> dbKeys = wbTranslationsRecordMapper.selectEnabledApiKeys();
        apiKeys.clear();
        if (dbKeys == null || dbKeys.isEmpty()) {
            return;
        }
        for (String key : dbKeys) {
            if (key != null && !key.trim().isEmpty()) {
                apiKeys.add(key.trim());
            }
        }
    }
}
