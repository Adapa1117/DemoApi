package com.example.demoapi.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class APIActionInput {
    private List<String> Uuids;   // UUIDs of employees
    private Integer page;       // optional pagination page
    private Integer size;
    private  String name;// optional pagination size
    private  int status;


    public List<String> getUuids() {
        return Uuids;
    }

    public void setUuids(List<String> Uuids) {
        this.Uuids = Uuids;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public int getStatus() {
        return status;
    }
//
}
