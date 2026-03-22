package com.wanbang.springbootdemo.controller;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import javax.net.ssl.SSLHandshakeException;

/**
 * 万邦淘宝API客户端
 * API文档: https://api-gw.onebound.cn/taobao/
 */
public class WanbangTaobaoClient {

    // API基础地址
    private static final String BASE_URL = "https://api-gw.onebound.cn/taobao/";
    
    // API密钥 (测试key: test_api_key)
    private String apiKey;
    private String secret;
    
    // 默认配置
    private String lang = "zh-CN";
    private String resultType = "json";
    private String cache = "yes";

    public WanbangTaobaoClient(String apiKey, String secret) {
        this.apiKey = apiKey;
        this.secret = secret;
    }

    public WanbangTaobaoClient(String apiKey) {
        this(apiKey, "");
    }

    // ==================== 商品相关API ====================

    /**
     * 按关键字搜索淘宝商品
     * @param keyword 搜索关键字
     * @param page 页码
     * @return JSON响应
     */
    public String itemSearch(String keyword, int page) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("q", keyword);
        params.put("page", String.valueOf(page));
        params.put("start_price", "0");
        params.put("end_price", "0");
        params.put("cat", "0");
        params.put("sort", "");
        params.put("page_size", "40");
        params.put("seller_info", "yes");
        return callApi("item_search", params);
    }

    /**
     * 按关键字搜索淘宝商品(高级版)
     * @param keyword 搜索关键字
     * @param page 页码
     * @param startPrice 开始价格
     * @param endPrice 结束价格
     * @param sort 排序方式 [bid,bid2,_bid2,_sale,_credit]
     * @param pageSize 每页数量
     * @return JSON响应
     */
    public String itemSearchAdvanced(String keyword, int page, double startPrice, 
            double endPrice, String sort, int pageSize) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("q", keyword);
        params.put("page", String.valueOf(page));
        params.put("start_price", String.valueOf(startPrice));
        params.put("end_price", String.valueOf(endPrice));
        params.put("sort", sort != null ? sort : "");
        params.put("page_size", String.valueOf(pageSize > 0 ? pageSize : 40));
        params.put("seller_info", "yes");
        return callApi("item_search", params);
    }

    /**
     * 获取淘宝商品详情
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemGet(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_get", params);
    }

    /**
     * 获取淘宝商品详情(高级版)
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemGetPro(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_get_pro", params);
    }

    /**
     * 获取淘宝商品评论
     * @param numIid 宝贝ID
     * @param page 页码
     * @return JSON响应
     */
    public String itemReview(String numIid, int page) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        params.put("page", String.valueOf(page));
        return callApi("item_review", params);
    }

    /**
     * 获取淘宝商品快递费用
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemFee(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_fee", params);
    }

    /**
     * 获取SKU详细信息
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemSku(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_sku", params);
    }

    /**
     * 获取推荐商品列表
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemRecommend(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_recommend", params);
    }

    /**
     * 按图搜索淘宝商品（拍立淘）
     * @param imgUrl 图片URL
     * @return JSON响应
     */
    public String itemSearchImg(String imgUrl) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("imgid", imgUrl);
        return callApi("item_search_img", params);
    }

    /**
     * 搜索同款商品
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemSearchSamestyle(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_search_samestyle", params);
    }

    /**
     * 搜索相似商品
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemSearchSimilar(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_search_similar", params);
    }

    /**
     * 获取商品历史价格信息
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemHistoryPrice(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_history_price", params);
    }

    // ==================== 店铺相关API ====================

    /**
     * 获取店铺的所有商品
     * @param sellerId 店铺ID
     * @param page 页码
     * @return JSON响应
     */
    public String itemSearchShop(String sellerId, int page) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("seller_id", sellerId);
        params.put("page", String.valueOf(page));
        return callApi("item_search_shop", params);
    }

    /**
     * 获取淘宝店铺详情
     * @param sellerId 店铺ID
     * @return JSON响应
     */
    public String sellerInfo(String sellerId) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("seller_id", sellerId);
        return callApi("seller_info", params);
    }

    /**
     * 搜索店铺列表
     * @param keyword 搜索关键字
     * @param page 页码
     * @return JSON响应
     */
    public String itemSearchSeller(String keyword, int page) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("q", keyword);
        params.put("page", String.valueOf(page));
        return callApi("item_search_seller", params);
    }

    // ==================== 分类相关API ====================

    /**
     * 获取淘宝分类详情
     * @param catId 分类ID
     * @return JSON响应
     */
    public String catGet(String catId) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("cat_id", catId);
        return callApi("cat_get", params);
    }

    /**
     * 获取淘宝商品类目
     * @param numIid 宝贝ID
     * @return JSON响应
     */
    public String itemCatGet(String numIid) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("num_iid", numIid);
        return callApi("item_cat_get", params);
    }

    // ==================== 搜索建议API ====================

    /**
     * 获取搜索词推荐
     * @param keyword 关键字
     * @return JSON响应
     */
    public String itemSearchSuggest(String keyword) throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("q", keyword);
        return callApi("item_search_suggest", params);
    }

    // ==================== 核心调用方法 ====================

    /**
     * 调用API
     * @param apiType API类型
     * @param params 请求参数
     * @return JSON响应
     */
    public String callApi(String apiType, Map<String, String> params) throws Exception {
        // 构建URL
        StringBuilder urlBuilder = new StringBuilder(BASE_URL);
        urlBuilder.append(apiType).append("/");
        
        // 添加通用参数
        StringJoiner queryParams = new StringJoiner("&");
        queryParams.add("key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8.toString()));
        queryParams.add("secret=" + URLEncoder.encode(secret, StandardCharsets.UTF_8.toString()));
        queryParams.add("lang=" + URLEncoder.encode(lang, StandardCharsets.UTF_8.toString()));
        queryParams.add("result_type=" + URLEncoder.encode(resultType, StandardCharsets.UTF_8.toString()));
        queryParams.add("cache=" + URLEncoder.encode(cache, StandardCharsets.UTF_8.toString()));
        
        // 添加业务参数
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                queryParams.add(entry.getKey() + "=" + 
                    URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.toString()));
            }
        }
        
        urlBuilder.append("?").append(queryParams.toString());
        
        // 发送HTTP请求
        return sendHttpGet(urlBuilder.toString());
    }

    /**
     * 发送HTTP GET请求
     */
    private String sendHttpGet(String urlString) throws Exception {
        try {
            return doSendHttpGet(urlString);
        } catch (SSLHandshakeException sslHandshakeException) {
            if (urlString.startsWith("https://")) {
                String fallbackUrl = "http://" + urlString.substring("https://".length());
                return doSendHttpGet(fallbackUrl);
            }
            throw sslHandshakeException;
        }
    }

    private String doSendHttpGet(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        try {
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);
            connection.setRequestProperty("User-Agent", 
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            connection.setRequestProperty("Accept", "application/json");
            
            int responseCode = connection.getResponseCode();

            InputStream responseStream = responseCode >= 200 && responseCode < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
            if (responseStream == null) {
                throw new RuntimeException("HTTP " + responseCode + " 响应为空");
            }
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(responseStream, StandardCharsets.UTF_8));
            
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            return response.toString();
        } finally {
            connection.disconnect();
        }
    }

    // ==================== Setter方法 ====================

    public void setLang(String lang) {
        this.lang = lang;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public void setResultType(String resultType) {
        this.resultType = resultType;
    }

    public void setCache(String cache) {
        this.cache = cache;
    }

    // ==================== 主方法示例 ====================

    public static void main(String[] args) {
        // 使用真实API Key
        WanbangTaobaoClient client = new WanbangTaobaoClient("t8121300612", "");
        
        try {
            System.out.println("========== 万邦淘宝API调用示例 ==========\n");
            
            // 示例1: 搜索商品
            System.out.println("1. 搜索商品 - 关键字: 女装");
            System.out.println(separatorLine(50));
            String searchResult = client.itemSearch("女装", 1);
            printJsonPretty(searchResult);
            System.out.println();
            
            // 示例2: 获取商品详情 (需要真实的商品ID)
            // System.out.println("2. 获取商品详情");
            // String itemResult = client.itemGet("商品ID");
            // System.out.println(itemResult);
            
            // 示例3: 高级搜索
            System.out.println("2. 高级搜索 - 关键字: 手机, 价格: 1000-5000, 按销量排序");
            System.out.println(separatorLine(50));
            String advancedResult = client.itemSearchAdvanced(
                "手机",      // 关键字
                1,          // 页码
                1000,       // 最低价
                5000,       // 最高价
                "_sale",    // 按销量从高到低
                20          // 每页20条
            );
            printJsonPretty(advancedResult);
            System.out.println();
            
            // 示例4: 搜索店铺
            System.out.println("3. 搜索店铺 - 关键字: 华为官方");
            System.out.println(separatorLine(50));
            String sellerResult = client.itemSearchSeller("华为官方", 1);
            printJsonPretty(sellerResult);
            System.out.println();
            
            // 示例5: 获取搜索建议
            System.out.println("4. 获取搜索建议 - 关键字: iPhone");
            System.out.println(separatorLine(50));
            String suggestResult = client.itemSearchSuggest("iPhone");
            printJsonPretty(suggestResult);
            
        } catch (Exception e) {
            System.err.println("API调用失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 简单格式化JSON输出(截断过长的响应)
     */
    private static void printJsonPretty(String json) {
        if (json.length() > 1000) {
            System.out.println(json.substring(0, 1000) + "...\n[响应已截断,共" + json.length() + "字符]");
        } else {
            System.out.println(json);
        }
    }

    private static String separatorLine(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append('-');
        }
        return builder.toString();
    }
}
