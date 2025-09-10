package com.halisaha.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.jdbc.DataSourceBuilder;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class DataSourceConfig {

    @Value("${tenants.halisaha_main.url}")
    private String mainUrl;

    @Value("${tenants.halisaha_main.username}")
    private String mainUsername;

    @Value("${tenants.halisaha_main.password}")
    private String mainPassword;

    @Value("${tenants.halisaha_1.url}")
    private String saha1Url;
    @Value("${tenants.halisaha_1.username}")
    private String saha1User;
    @Value("${tenants.halisaha_1.password}")
    private String saha1Pass;

    @Value("${tenants.halisaha_2.url}")
    private String saha2Url;
    @Value("${tenants.halisaha_2.username}")
    private String saha2User;
    @Value("${tenants.halisaha_2.password}")
    private String saha2Pass;

    @Value("${tenants.halisaha_3.url}")
    private String saha3Url;
    @Value("${tenants.halisaha_3.username}")
    private String saha3User;
    @Value("${tenants.halisaha_3.password}")
    private String saha3Pass;

    @Value("${tenants.halisaha_4.url}")
    private String saha4Url;
    @Value("${tenants.halisaha_4.username}")
    private String saha4User;
    @Value("${tenants.halisaha_4.password}")
    private String saha4Pass;

    @Value("${tenants.halisaha_5.url}")
    private String saha5Url;
    @Value("${tenants.halisaha_5.username}")
    private String saha5User;
    @Value("${tenants.halisaha_5.password}")
    private String saha5Pass;

    @Primary
    @Bean
    public DataSource dataSource() {
        RoutingDataSource routingDataSource = new RoutingDataSource();

        Map<Object, Object> dataSourceMap = new HashMap<>();
        dataSourceMap.put("halisaha_main", createDataSource(mainUrl, mainUsername, mainPassword));
        dataSourceMap.put("halisaha_1", createDataSource(saha1Url, saha1User, saha1Pass));
        dataSourceMap.put("halisaha_2", createDataSource(saha2Url, saha2User, saha2Pass));
        dataSourceMap.put("halisaha_3", createDataSource(saha3Url, saha3User, saha3Pass));
        dataSourceMap.put("halisaha_4", createDataSource(saha4Url, saha4User, saha4Pass));
        dataSourceMap.put("halisaha_5", createDataSource(saha5Url, saha5User, saha5Pass));

        routingDataSource.setTargetDataSources(dataSourceMap);
        routingDataSource.setDefaultTargetDataSource(dataSourceMap.get("halisaha_main"));

        return routingDataSource;
    }

    private DataSource createDataSource(String url, String username, String password) {
        return DataSourceBuilder.create()
                .url(url)
                .username(username)
                .password(password)
                .driverClassName("org.postgresql.Driver")
                .build();
    }
}
