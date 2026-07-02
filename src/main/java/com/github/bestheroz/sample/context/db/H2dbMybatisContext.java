package com.github.bestheroz.sample.context.db;

import com.github.bestheroz.standard.context.db.DbMybatisContext;
import com.github.bestheroz.standard.override.SqlSessionTemplateOverride;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@MapperScan(basePackages = "com.github.bestheroz", annotationClass = Mapper.class)
public class H2dbMybatisContext {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Bean(name = "dataSource")
    public DataSource getDataSource() {
        this.logger.info("H2 dataSource :: init");
        return new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2).addScript("/removabledb/h2.sql").build();
    }

    @Bean(name = "sqlSession", destroyMethod = "clearCache")
    @Primary
    public SqlSessionTemplateOverride getMySqlSessionTemplate(final ApplicationContext applicationContext, final DataSource dataSource) throws Exception {
        return new SqlSessionTemplateOverride(DbMybatisContext.getSqlSessionFactoryBean(applicationContext, dataSource).getObject());
    }

    @Bean(name = "transactionManager")
    @Primary
    public PlatformTransactionManager getPlatformTransactionManager(final DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
