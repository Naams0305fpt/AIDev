package com.airline.api.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dept")
public class Dept {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dept_id")
    private Integer deptId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @OneToMany(mappedBy = "department")
    private List<Emplo> employees = new ArrayList<>();

    public Dept() {
    }

    public Dept(Integer deptId, String name) {
        this.deptId = deptId;
        this.name = name;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Emplo> getEmployees() {
        return employees;
    }

    public void setEmployees(List<Emplo> employees) {
        this.employees = employees;
    }
}