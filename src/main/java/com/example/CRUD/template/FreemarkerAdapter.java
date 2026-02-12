package com.example.CRUD.template;

import freemarker.cache.StringTemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

/**
 * Freemarker 模板引擎适配器实现
 */
@Component
public class FreemarkerAdapter implements TemplateEngineAdapter {
    
    private final Configuration configuration;
    private final StringTemplateLoader stringTemplateLoader;
    
    public FreemarkerAdapter() {
        this.configuration = new Configuration(Configuration.VERSION_2_3_32);
        this.stringTemplateLoader = new StringTemplateLoader();
        
        // 配置 Freemarker
        configuration.setDefaultEncoding("UTF-8");
        configuration.setTemplateLoader(stringTemplateLoader);
        
        // 设置模板异常处理器
        configuration.setTemplateExceptionHandler(freemarker.template.TemplateExceptionHandler.RETHROW_HANDLER);
        
        // 设置数字格式（避免数字被格式化为千分位）
        configuration.setNumberFormat("0.######");
        
        // 设置布尔值格式
        configuration.setBooleanFormat("true,false");
        
        // 设置日期格式
        configuration.setDateFormat("yyyy-MM-dd");
        configuration.setTimeFormat("HH:mm:ss");
        configuration.setDateTimeFormat("yyyy-MM-dd HH:mm:ss");
        
        // 设置为经典兼容模式，避免空值问题
        configuration.setClassicCompatible(true);
    }
    
    @Override
    public String processTemplate(String templateName, Map<String, Object> dataModel) throws TemplateProcessingException {
        try {
            Template template = configuration.getTemplate(templateName);
            StringWriter writer = new StringWriter();
            template.process(dataModel, writer);
            return writer.toString();
        } catch (IOException e) {
            throw new TemplateProcessingException("模板文件未找到: " + templateName, e);
        } catch (TemplateException e) {
            throw new TemplateProcessingException("模板处理失败: " + templateName, e);
        }
    }
    
    @Override
    public void loadTemplate(String templateName, String templateContent) throws TemplateProcessingException {
        try {
            stringTemplateLoader.putTemplate(templateName, templateContent);
        } catch (Exception e) {
            throw new TemplateProcessingException("模板加载失败: " + templateName, e);
        }
    }
}
