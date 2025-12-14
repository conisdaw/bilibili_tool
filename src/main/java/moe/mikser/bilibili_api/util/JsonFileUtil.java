package moe.mikser.bilibili_api.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * JSON 文件工具类
 */
public class JsonFileUtil {
    private static final Logger logger = LoggerFactory.getLogger(JsonFileUtil.class);
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create();

    /**
     * 将对象保存为JSON文件
     *
     * @param object   要保存的对象
     * @param filePath 文件路径
     * @throws IOException 文件操作异常
     */
    public static void saveToJsonFile(Object object, String filePath) throws IOException {
        File file = new File(filePath);
        
        // 确保父目录存在
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
            logger.info("创建目录: {}", parentDir.getAbsolutePath());
        }

        try (FileWriter writer = new FileWriter(file, false)) {
            String json = gson.toJson(object);
            writer.write(json);
            logger.info("数据已保存到文件: {}", file.getAbsolutePath());
        } catch (IOException e) {
            logger.error("保存文件失败: {}", filePath, e);
            throw e;
        }
    }

    /**
     * 从JSON文件读取对象
     *
     * @param filePath 文件路径
     * @param clazz    对象类型
     * @param <T>      对象类型
     * @return 读取的对象
     * @throws IOException 文件操作异常
     */
    public static <T> T readFromJsonFile(String filePath, Class<T> clazz) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            logger.warn("文件不存在: {}", filePath);
            return null;
        }

        String json = new String(Files.readAllBytes(Paths.get(filePath)));
        return gson.fromJson(json, clazz);
    }
}

