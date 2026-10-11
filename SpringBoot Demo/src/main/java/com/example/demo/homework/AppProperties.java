package com.example.demo.homework;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String name;
    private String version;
    private String format;

    public String getName(){
        return this.name;
    }

    public String getVersion(){
        return this.version;
    }

    public String getFormat(){
        return this.format;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setVersion(String version){
        this.version = version;
    }

    public void setFormat(String format){
        this.format = format;
    }

}
