package moe.mikser.bilibili_api;

import moe.mikser.bilibili_api.model.BangumiList;
import moe.mikser.bilibili_api.service.BilibiliApiService;
import moe.mikser.bilibili_api.util.JsonFileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * 哔哩哔哩追番列表获取应用主类
 * 从哔哩哔哩API获取用户的追番列表并保存为JSON文件
 * 
 * 使用方法：在主函数中直接配置参数并调用
 */
public class BilibiliBangumiApplication {
    private static final Logger logger = LoggerFactory.getLogger(BilibiliBangumiApplication.class);

    public static void main(String[] args) {
        logger.info("=== 哔哩哔哩追番列表获取工具 ===");

        // ========== 配置参数（根据实际情况修改）==========
        
        // 必填参数
        String vmid = "12345678";  // 用户ID，例如: "12345678"
        
        // 类型配置：bangumi=番剧, cinema=追剧
        String type = "bangumis";  // "bangumis" 或 "cinema"
        
        // 输出文件路径
        String outputPath = "bangumis.json";  // "bangumis.json"或 "cinemas.json"
        
        // 可选参数
        boolean useWebp = false;  // 是否使用WebP格式图片
        String coverMirror = "";  // 图片镜像地址前缀，例如: "https://images.weserv.nl/?url="
        String sessdata = "";  // SESSDATA（可选，用于获取观看进度）
        boolean showProgress = true;  // 是否显示进度日志
        // 额外数据配置：文件路径为 sourceDir/_data/extra_cinemas.json 或 extra_bangumis.json
        String sourceDir = ".";  // 源目录路径（用于读取额外数据文件，当前目录为 ".")
        boolean pagination = true;  // 是否启用分页优化（合并额外数据）
        Integer extraOrder = 1;  // 额外数据顺序（1=额外数据在前，其他=额外数据在后）
        
        // ================================================

        try {
            // 验证必填参数
            if (vmid == null || vmid.isEmpty() || "YOUR_VMID".equals(vmid)) {
                logger.error("请设置用户ID (vmid)！");
                logger.error("使用方法：修改 main 函数中的 vmid 变量");
                return;
            }

            // 显示配置信息
            logger.info("配置信息:");
            logger.info("  用户ID (vmid): {}", vmid);
            logger.info("  类型: {} ({})", type, "bangumi".equals(type) ? "番剧" : "追剧");
            logger.info("  使用WebP格式: {}", useWebp);
            logger.info("  输出文件: {}", outputPath);
            logger.info("  图片镜像: {}", coverMirror.isEmpty() ? "无" : coverMirror);
            logger.info("  会话数据: {}", sessdata.isEmpty() ? "无（将无法获取观看进度）" : "已设置");
            logger.info("  显示进度: {}", showProgress);
            if (pagination) {
                logger.info("  分页优化: 已启用");
                logger.info("  额外数据目录: {}", sourceDir.isEmpty() ? "未设置" : sourceDir);
                logger.info("  额外数据顺序: {}", extraOrder != null && extraOrder == 1 ? "优先显示" : "追加在后");
            }

            // 创建服务实例并获取数据
            BilibiliApiService service = new BilibiliApiService();
            BangumiList bangumiList = service.getBangumiList(
                    vmid,
                    type,
                    useWebp,
                    coverMirror != null ? coverMirror : "",
                    sessdata != null ? sessdata : "",
                    showProgress,
                    sourceDir != null ? sourceDir : "",
                    pagination,
                    extraOrder
            );

            // 保存为JSON文件
            File outputFile = new File(outputPath);
            JsonFileUtil.saveToJsonFile(bangumiList, outputPath);

            logger.info("=== 完成 ===");
            logger.info("追番列表已保存到: {}", outputFile.getAbsolutePath());
            logger.info("想看: {} 条", bangumiList.getWantWatch().size());
            logger.info("在看: {} 条", bangumiList.getWatching().size());
            logger.info("看过: {} 条", bangumiList.getWatched().size());

        } catch (Exception e) {
            logger.error("程序执行出错", e);
            System.exit(1);
        }
    }
}
