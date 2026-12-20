package ru.student.variant30.playverse.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "character_statuses")
public class CharacterStatus {
    @Id
    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "title", nullable = false, unique = true)
    private String title;

    @Column(name = "sort_order", nullable = false, unique = true)
    private Integer sortOrder;

    public CharacterStatus() {}

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
