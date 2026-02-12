package com.example.CRUD.service;

/**
 * 数据库执行服务接口
 * 提供在目标数据库中执行 SQL 的功能
 */
public interface DatabaseExecutionService {
    
    /**
     * 执行 SQL 语句
     * 
     * @param sql SQL 语句
     * @return 执行结果信息
     */
    String executeSql(String sql);
    
    /**
     * 测试数据库连接
     * 
     * @return 连接是否成功
     */
    boolean testConnection();
    
    /**
     * 检查表是否存在
     * 
     * @param tableName 表名
     * @return 表是否存在
     */
    boolean tableExists(String tableName);
}
