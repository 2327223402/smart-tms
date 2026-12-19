package com.zeroone.star.ai.rag.service;

import com.zeroone.star.ai.config.TmsAiProperties;
import com.zeroone.star.ai.rag.model.KnowledgeDoc;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 描述：知识库文档加载器，扫描配置位置下的文档并通过 Tika 解析为纯文本
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Slf4j
@Component
public class KnowledgeLoader {

    /**
     * 可解析的文档后缀
     */
    private static final Set<String> SUPPORTED_EXT = Set.of("md", "txt", "pdf", "doc", "docx", "html", "htm");

    /**
     * 文件名到展示标题的映射，未命中的文件直接使用文件名作为标题
     */
    private static final Map<String, String> TITLE_MAP = Map.of(
            "driver.md", "司机管理知识手册",
            "vehicle.md", "车辆管理知识手册",
            "fleet.md", "车队管理知识手册",
            "trailer.md", "挂车管理知识手册",
            "core-process.pdf", "智运运输管理系统核心业务流程",
            "driver-process.pdf", "司机管理业务流程"
    );

    private final TmsAiProperties properties;

    public KnowledgeLoader(TmsAiProperties properties) {
        this.properties = properties;
    }

    /**
     * 加载全部知识库文档（按文件名排序，保证每次重建顺序一致）
     */
    public List<KnowledgeDoc> loadAll() {
        String location = properties.getRag().getKnowledgeLocation();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        List<KnowledgeDoc> docs = new ArrayList<>();
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver().getResources(location + "**/*");
            List<Resource> files = Arrays.stream(resources)
                    .filter(Resource::isReadable)
                    .filter(r -> isSupported(filename(r)))
                    .sorted(Comparator.comparing(KnowledgeLoader::filename))
                    .toList();
            for (Resource resource : files) {
                String name = filename(resource);
                try {
                    String content = extractText(name, resource.getContentAsByteArray());
                    if (StringUtils.hasText(content)) {
                        docs.add(new KnowledgeDoc(name, TITLE_MAP.getOrDefault(name, name), content.trim()));
                        log.info("知识库文档解析成功：{}，字符数 {}", name, content.trim().length());
                    } else {
                        log.warn("知识库文档解析结果为空，已跳过：{}", name);
                    }
                } catch (Exception e) {
                    log.warn("知识库文档解析失败，已跳过：{}，原因：{}", name, e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("扫描知识库目录失败：" + location, e);
        }
        return docs;
    }

    private String extractText(String name, byte[] bytes) throws Exception {
        String lower = name.toLowerCase();
        if (lower.endsWith(".md") || lower.endsWith(".txt") || lower.endsWith(".html") || lower.endsWith(".htm")) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        // PDF / Word 等二进制文档交给 Tika 解析
        Tika tika = new Tika();
        tika.setMaxStringLength(2 * 1024 * 1024);
        return tika.parseToString(new ByteArrayInputStream(bytes));
    }

    private static boolean isSupported(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0) {
            return false;
        }
        return SUPPORTED_EXT.contains(filename.substring(idx + 1).toLowerCase());
    }

    private static String filename(Resource resource) {
        String name = resource.getFilename();
        if (name == null) {
            String url = resource.getDescription();
            int idx = url.lastIndexOf('/');
            name = idx >= 0 ? url.substring(idx + 1) : url;
        }
        return name;
    }
}