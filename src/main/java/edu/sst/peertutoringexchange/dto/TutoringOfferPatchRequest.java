package edu.sst.peertutoringexchange.dto;


import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.Set;

public class TutoringOfferPatchRequest {
    private String title;
    @JsonSetter(value = "title", nulls = Nulls.FAIL)
    public void setTitle(String value) { this.title = value; }
    public String getTitle() { return title; }
    private String description;
    @JsonSetter(value = "description", nulls = Nulls.FAIL)
    public void setDescription(String value) { this.description = value; }
    public String getDescription() { return description; }
    private Set<String> tags;
    @JsonSetter(value = "tags", nulls = Nulls.FAIL)
    public void setTags(Set<String> value) { this.tags = value; }
    public Set<String> getTags() { return tags; }
    private Long ownerId;
    @JsonSetter(value = "ownerId", nulls = Nulls.FAIL)
    public void setOwnerId(Long value) { this.ownerId = value; }
    public Long getOwnerId() { return ownerId; }
}
